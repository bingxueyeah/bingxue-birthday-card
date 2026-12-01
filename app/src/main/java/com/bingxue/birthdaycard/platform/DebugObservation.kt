package com.bingxue.birthdaycard.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.bingxue.birthdaycard.BuildConfig
import com.bingxue.birthdaycard.ui.birthday.BirthdayViewModel
import com.bingxue.birthdaycard.ui.birthday.components.SceneObservation
import org.json.JSONObject
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

/** Debug-only observation; no parallel celebration action, persistence or product UI. */
@Composable
fun DebugObservation(model: BirthdayViewModel, scene: SceneObservation) {
    val context = LocalContext.current
    DisposableEffect(model, context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (!BuildConfig.DEBUG) return
                when (intent.getStringExtra("event")) {
                    "trace-start" -> if (!BirthdayTrace.begin(model.state.value)) {
                        resultCode = 1
                        resultData = "trace requires foreground=true, held=false and speed=1"
                        return
                    }
                    "trace-stop" -> BirthdayTrace.stop(model.state.value)
                    "hold" -> model.observeClock(held = true)
                    "seek" -> model.observeClock(seekMs = intent.getFloatExtra("ms", 750f).toDouble())
                    "slow" -> model.observeClock(speed = 0.2)
                    "normal" -> model.observeClock(held = false, speed = 1.0)
                }
                val state = model.state.value
                val value = JSONObject().put("generation", state.celebration.generation)
                    .put("running", state.celebration.running).put("elapsedMs", state.celebration.elapsedMs)
                    .put("greetingMs", state.greetingMs)
                    .put("greetingOffsetDp", -5.0 * sin(state.greetingMs / 4000.0 * 2.0 * PI))
                    .put("feedback", state.celebration.feedback).put("foreground", state.foreground)
                    .put("held", state.held).put("speed", state.speed).put("scene", scene.json())
                    .put("monotonicNs", android.os.SystemClock.elapsedRealtimeNanos())
                File(context.filesDir, "birthday-observation.json").writeText(value.toString())
                if (intent.getStringExtra("event") in listOf("trace-start", "trace-stop", "trace-read")) {
                    File(context.filesDir, "birthday-trace.json").writeText(BirthdayTrace.json().toString())
                }
                Log.i("BirthdayObservation", value.toString())
                resultCode = 0
                resultData = value.toString()
            }
        }
        if (BuildConfig.DEBUG) context.registerReceiver(receiver,
            IntentFilter("com.bingxue.birthdaycard.DEBUG_OBSERVE"), Context.RECEIVER_EXPORTED)
        onDispose { if (BuildConfig.DEBUG) context.unregisterReceiver(receiver) }
    }
}
