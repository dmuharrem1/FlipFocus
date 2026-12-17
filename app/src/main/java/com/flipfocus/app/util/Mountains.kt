package com.flipfocus.app.util

data class Mountain(val name: String, val heightM: Int)

data class ClimbProgress(
    val mountain: Mountain,
    val climbedOnMountain: Int,
    val conqueredCount: Int,
    val allDone: Boolean
) {
    val progress: Float get() = (climbedOnMountain.toFloat() / mountain.heightM).coerceIn(0f, 1f)
}

object Mountains {
    const val METERS_PER_MINUTE = 5

    val ladder = listOf(
        Mountain("Uludağ", 2543),
        Mountain("Erciyes", 3917),
        Mountain("Mont Blanc", 4806),
        Mountain("Ağrı Dağı", 5137),
        Mountain("Kilimanjaro", 5895),
        Mountain("K2", 8611),
        Mountain("Everest", 8849)
    )

    fun metersFor(ms: Long): Int = (ms * METERS_PER_MINUTE / 60_000L).toInt()

    fun progressFor(totalMeters: Int): ClimbProgress {
        var remaining = totalMeters
        ladder.forEachIndexed { index, mountain ->
            if (remaining < mountain.heightM) {
                return ClimbProgress(mountain, remaining, index, false)
            }
            remaining -= mountain.heightM
        }
        val last = ladder.last()
        return ClimbProgress(last, last.heightM, ladder.size, true)
    }
}