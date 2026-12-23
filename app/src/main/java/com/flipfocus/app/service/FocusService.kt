package com.flipfocus.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.flipfocus.app.FlipFocusApp
import com.flipfocus.app.MainActivity
import com.flipfocus.app.R
import com.flipfocus.app.data.StudySession
import com.flipfocus.app.sensor.FlipDetector
import com.flipfocus.app.util.Mountains
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private var soundPlayer: MediaPlayer? = null

class FocusService : Service() {

    companion object {
        private const val ACTION_START = "com.flipfocus.app.START"
        private const val ACTION_CANCEL = "com.flipfocus.app.CANCEL"
        private const val EXTRA_SUBJECT_ID = "subject_id"
        private const val EXTRA_SUBJECT_NAME = "subject_name"
        private const val EXTRA_SUBJECT_COLOR = "subject_color"
        private const val EXTRA_TARGET_MS = "target_ms"
        private const val CHANNEL_ID = "focus_live"
        private const val ONGOING_ID = 1
        private const val RESULT_ID = 2
        private const val ARM_DELAY_MS = 1_500L
        private const val LIFT_GRACE_MS = 3_000L
        private const val TICK_MS = 200L
        private const val NIGHT = 0xFF1B2733.toInt()

        private val _state = MutableStateFlow<FocusState>(FocusState.Idle)
        val state: StateFlow<FocusState> = _state.asStateFlow()

        fun start(context: Context, subjectId: Long, subjectName: String, subjectColor: Int, targetMs: Long) {
            val intent = Intent(context, FocusService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_SUBJECT_ID, subjectId)
                putExtra(EXTRA_SUBJECT_NAME, subjectName)
                putExtra(EXTRA_SUBJECT_COLOR, subjectColor)
                putExtra(EXTRA_TARGET_MS, targetMs)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun cancel(context: Context) {
            context.startService(Intent(context, FocusService::class.java).setAction(ACTION_CANCEL))
        }

        fun dismissResult() {
            if (_state.value is FocusState.Finished) _state.value = FocusState.Idle
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var loopJob: Job? = null
    private lateinit var detector: FlipDetector
    private var wakeLock: PowerManager.WakeLock? = null
    private var startedAt = 0L
    private var startedAtWall = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        detector = FlipDetector(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart(intent)
            ACTION_CANCEL -> cancelSession()
        }
        return START_NOT_STICKY
    }

    private fun handleStart(intent: Intent) {
        val current = _state.value
        if (current is FocusState.Waiting || current is FocusState.Running) return

        val subjectId = intent.getLongExtra(EXTRA_SUBJECT_ID, -1)
        val subjectName = intent.getStringExtra(EXTRA_SUBJECT_NAME) ?: ""
        val subjectColor = intent.getIntExtra(EXTRA_SUBJECT_COLOR, 0)
        val targetMs = intent.getLongExtra(EXTRA_TARGET_MS, 25 * 60_000L)

        _state.value = FocusState.Waiting(subjectName, targetMs)
        startInForeground(waitingNotification(subjectName, targetMs))
        acquireWakeLock()
        detector.start()
        loopJob?.cancel()
        loopJob = scope.launch { runLoop(subjectId, subjectName, subjectColor, targetMs) }
    }

    private suspend fun runLoop(subjectId: Long, subjectName: String, subjectColor: Int, targetMs: Long) {
        var downSince: Long? = null
        var liftedSince: Long? = null
        var lastAltitude = -1
        var lastWarning = false

        while (true) {
            val now = SystemClock.elapsedRealtime()
            val faceDown = detector.faceDown.value

            when (val s = _state.value) {
                is FocusState.Waiting -> {
                    if (faceDown) {
                        val since = downSince ?: now.also { downSince = it }
                        if (now - since >= ARM_DELAY_MS) {
                            startedAt = now
                            startedAtWall = System.currentTimeMillis()
                            val running = FocusState.Running(
                                subjectId, subjectName, subjectColor, 0, targetMs, false
                            )
                            _state.value = running
                            showOngoing(runningNotification(running))
                            vibrate(longArrayOf(0, 120))
                        }
                    } else {
                        downSince = null
                    }
                }

                is FocusState.Running -> {
                    val elapsed = now - startedAt
                    liftedSince = if (faceDown) null else (liftedSince ?: now)
                    val lifted = liftedSince

                    when {
                        elapsed >= targetMs -> {
                            finish(s, true, targetMs)
                            return
                        }
                        lifted != null && now - lifted >= LIFT_GRACE_MS -> {
                            finish(s, false, lifted - startedAt)
                            return
                        }
                        else -> {
                            val updated = s.copy(elapsedMs = elapsed, liftWarning = lifted != null)
                            _state.value = updated
                            if (updated.altitudeM != lastAltitude || updated.liftWarning != lastWarning) {
                                lastAltitude = updated.altitudeM
                                lastWarning = updated.liftWarning
                                showOngoing(runningNotification(updated))
                            }
                        }
                    }
                }

                else -> return
            }
            delay(TICK_MS)
        }
    }

    private fun finish(s: FocusState.Running, success: Boolean, durationMs: Long) {
        val duration = durationMs.coerceAtLeast(0)
        val session = StudySession(
            subjectId = s.subjectId,
            startTime = startedAtWall,
            endTime = startedAtWall + duration,
            durationMs = duration,
            targetMs = s.targetMs,
            success = success
        )
        val repository = (application as FlipFocusApp).repository
        CoroutineScope(Dispatchers.IO).launch { repository.saveSession(session) }

        _state.value = FocusState.Finished(success, s.subjectName, duration, s.targetMs)
        vibrate(if (success) longArrayOf(0, 200, 150, 200, 150, 400) else longArrayOf(0, 700))
        playSound(success)

        stopSession()
        getSystemService(NotificationManager::class.java)
            .notify(RESULT_ID, resultNotification(s.subjectName, success, duration))
    }

    private fun cancelSession() {
        val s = _state.value
        loopJob?.cancel()
        if (s is FocusState.Running) {
            finish(s, false, SystemClock.elapsedRealtime() - startedAt)
        } else {
            _state.value = FocusState.Idle
            stopSession()
        }
    }

    private fun stopSession() {
        detector.stop()
        releaseWakeLock()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        detector.stop()
        releaseWakeLock()
        super.onDestroy()
    }

    private fun startInForeground(notification: Notification) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, ONGOING_ID, notification, type)
    }

    private fun showOngoing(notification: Notification) {
        getSystemService(NotificationManager::class.java).notify(ONGOING_ID, notification)
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Canlı tırmanış",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Oturum sırasında kalan süreyi ve rakımı gösterir"
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun baseBuilder(): NotificationCompat.Builder {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_mountain)
            .setColor(NIGHT)
            .setColorized(true)
            .setContentIntent(openApp)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setSilent(true)
    }

    private fun waitingNotification(subjectName: String, targetMs: Long): Notification =
        baseBuilder()
            .setContentTitle(subjectName)
            .setContentText("Telefonu ters çevirip masaya koy · ${targetMs / 60_000} dk")
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setOngoing(true)
            .setProgress(0, 0, true)
            .build()

    private fun runningNotification(s: FocusState.Running): Notification {
        val art = ClimbArt.render(s.progress)
        return baseBuilder()
            .setContentTitle(s.subjectName)
            .setContentText("Rakım ${s.altitudeM} / ${s.targetM} m")
            .setSubText(if (s.liftWarning) "Sis yaklaşıyor!" else "Tırmanış sürüyor")
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setOngoing(true)
            .setShowWhen(false)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(climbViews(R.layout.notification_climb_small, s, null))
            .setCustomBigContentView(climbViews(R.layout.notification_climb_big, s, art))
            .build()
    }

    private fun climbViews(layout: Int, s: FocusState.Running, art: Bitmap?): RemoteViews =
        RemoteViews(packageName, layout).apply {
            setTextViewText(R.id.climb_subject, s.subjectName)
            if (s.subjectColor != 0) setTextColor(R.id.climb_dot, s.subjectColor)
            setTextViewText(
                R.id.climb_info,
                if (s.liftWarning) "Sis yaklaşıyor! Geri koy"
                else "kaldı · Rakım ${s.altitudeM} / ${s.targetM} m"
            )
            setChronometer(R.id.climb_timer, SystemClock.elapsedRealtime() + s.remainingMs, null, true)
            setChronometerCountDown(R.id.climb_timer, true)
            if (art != null) setImageViewBitmap(R.id.climb_art, art)
        }

    private fun resultNotification(subjectName: String, success: Boolean, durationMs: Long): Notification =
        baseBuilder()
            .setContentTitle(if (success) "Zirvedesin!" else "Sis bastırdı")
            .setContentText(
                if (success) "$subjectName · +${Mountains.metersFor(durationMs)} m tırmandın"
                else "$subjectName oturumu yarıda kaldı"
            )
            .setAutoCancel(true)
            .build()

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "FlipFocus:session")
            .apply { acquire(4 * 60 * 60 * 1000L) }
    }

    private fun releaseWakeLock() {
        if (wakeLock?.isHeld == true) wakeLock?.release()
        wakeLock = null
    }

    private fun vibrate(pattern: LongArray) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Vibrator::class.java)
        }
        if (vibrator?.hasVibrator() == true) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun playSound(success: Boolean) {
        val audioManager = getSystemService(AudioManager::class.java) ?: return
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        soundPlayer?.release()
        soundPlayer = null

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sound = if (success) R.raw.summit else R.raw.fog
        val player = MediaPlayer.create(
            applicationContext,
            sound,
            attributes,
            audioManager.generateAudioSessionId()
        ) ?: return

        player.setOnCompletionListener {
            it.release()
            if (soundPlayer === it) soundPlayer = null
        }
        soundPlayer = player
        player.start()
    }
}