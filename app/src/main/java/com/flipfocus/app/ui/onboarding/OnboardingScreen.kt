package com.flipfocus.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipfocus.app.ui.components.MountainScene
import com.flipfocus.app.ui.theme.Glass
import com.flipfocus.app.ui.theme.GlassBorder
import com.flipfocus.app.ui.theme.Ground
import com.flipfocus.app.ui.theme.Mist
import com.flipfocus.app.ui.theme.Sand
import com.flipfocus.app.ui.theme.SnowCap

private data class Page(val number: String, val title: String, val body: String)

private val pages = listOf(
    Page(
        "01",
        "Telefonu ters çevir",
        "Dersini ve süreni seç, sonra telefonu ekranı masaya gelecek şekilde ters koy. Tırmanış kendiliğinden başlar."
    ),
    Page(
        "02",
        "Kaldırırsan sis bastırır",
        "Telefonu kaldırınca 3 saniyen var. Geri koymazsan oturum yarıda kalır ve başarısız sayılır."
    ),
    Page(
        "03",
        "Her dakika 5 metre",
        "Başarılı her dakika seni 5 m yukarı taşır. Uludağ'dan başla, Everest'e kadar tırman."
    )
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val last = index == pages.lastIndex

    Box(Modifier.fillMaxSize()) {
        MountainScene(modifier = Modifier.fillMaxSize(), dim = 0.35f)

        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (!last) {
                    Text(
                        "Atla",
                        color = Mist,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onFinish)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            AnimatedContent(
                targetState = index,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding"
            ) { i ->
                val page = pages[i]
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Glass)
                        .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                        .padding(24.dp)
                ) {
                    Text(page.number, color = Sand, fontSize = 44.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    Text(page.title, color = SnowCap, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Text(page.body, color = Mist, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                pages.indices.forEach { i ->
                    Box(
                        Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (i == index) 22.dp else 8.dp, height = 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (i == index) Sand else GlassBorder)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { if (last) onFinish() else index++ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Sand, contentColor = Ground)
            ) {
                Text(
                    if (last) "Tırmanışa hazırım" else "İleri",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}