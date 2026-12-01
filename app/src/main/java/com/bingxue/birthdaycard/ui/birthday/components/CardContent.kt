package com.bingxue.birthdaycard.ui.birthday.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.layout.layout3D
import com.bingxue.birthdaycard.platform.BirthdayTrace
import com.bingxue.birthdaycard.BuildConfig
import kotlin.math.PI
import kotlin.math.sin

/** The back plane is 50dp in front of the Volume back (-150dp from center). */
fun Modifier.cardPlane() = layout3D { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height, placeable.depth) {
        placeable.place3D(0, 0, 50.dp.roundToPx())
    }
}

@Composable
fun CardContent(greetingMs: Double, feedback: String, onCelebrate: () -> Unit) {
    // design-node: greeting-card, n9; one background owns all transparent child regions.
    Box(Modifier.offset(48.dp, 40.dp).size(864.dp, 720.dp).cardPlane()
        .clip(RoundedCornerShape(32.dp)).background(AppColors.paper)) {
        for (position in listOf(32 to 56, 824 to 56, 32 to 668, 824 to 668)) {
            Box(Modifier.offset(position.first.dp, position.second.dp).size(8.dp)
                .background(AppColors.decoration, CircleShape))
        }
        // design-node: animated-greeting, n15. Same phase for all three lines.
        Column(Modifier.offset(56.dp, 46.dp).width(752.dp).graphicsLayer {
            translationY = (-5.0 * sin(greetingMs / 4000.0 * 2.0 * PI)).dp.toPx()
        }.then(if (BuildConfig.DEBUG) Modifier.drawWithContent {
            drawContent()
            BirthdayTrace.greeting(greetingMs, -5.0 * sin(greetingMs / 4000.0 * 2.0 * PI))
        } else Modifier), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Happy Birthday!", style = PicoTheme.typography.displayLarge,
                fontSize = 52.sp, lineHeight = 64.sp, fontWeight = FontWeight.Bold,
                color = AppColors.berry, textAlign = TextAlign.Center)
            Text("bingxue，加油哦", style = PicoTheme.typography.headlineLarge,
                fontSize = 28.sp, lineHeight = 36.sp, color = AppColors.ink, textAlign = TextAlign.Center)
            Text("You’ve got this!", style = PicoTheme.typography.bodyLarge,
                fontSize = 20.sp, lineHeight = 28.sp, color = AppColors.muted, textAlign = TextAlign.Center)
        }
        // design-node: celebration-actions, n24. Native Button owns all input feedback.
        Column(Modifier.offset(212.dp, 580.dp).width(440.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = onCelebrate, size = ButtonDefaults.Max,
                modifier = Modifier.widthIn(min = 210.dp).semantics {
                    contentDescription = "Celebrate birthday for bingxue"
                }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.berry,
                    contentColor = AppColors.onBerry)) { Text("Celebrate") }
            Text(feedback, style = PicoTheme.typography.bodyLarge,
                color = AppColors.muted, modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                })
        }
    }
}
