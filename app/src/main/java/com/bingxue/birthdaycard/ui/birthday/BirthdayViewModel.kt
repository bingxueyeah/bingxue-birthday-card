package com.bingxue.birthdaycard.ui.birthday

import android.util.Log
import androidx.lifecycle.ViewModel
import com.bingxue.birthdaycard.platform.BirthdayTrace
import com.bingxue.birthdaycard.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class BirthdayViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(BirthdayUiState())
    val state = mutableState.asStateFlow()

    fun dispatch(event: Event) {
        val current = mutableState.value
        when (event) {
            Event.Celebrate -> if (current.foreground) {
                val next = current.celebration.restart()
                mutableState.value = current.copy(celebration = next)
                if (BuildConfig.DEBUG) BirthdayTrace.event("celebrate", mutableState.value)
                Log.i("BirthdayCard", "celebrate generation=${next.generation} greetingMs=${current.greetingMs}")
            }
            is Event.Foreground -> if (current.foreground != event.active) {
                mutableState.value = BirthdayUiState(foreground = event.active)
                if (BuildConfig.DEBUG) BirthdayTrace.event("foreground", mutableState.value)
                Log.i("BirthdayCard", "foreground=${event.active} transientCleared=true")
            }
        }
    }

    fun frame(deltaMs: Double) {
        val current = mutableState.value
        if (!current.foreground || !deltaMs.isFinite() || deltaMs < 0.0) return
        val next = current.celebration.advance(if (current.held) 0.0 else deltaMs * current.speed)
        mutableState.value = current.copy(greetingMs = (current.greetingMs + deltaMs) % 4000.0, celebration = next)
        if (current.celebration.running && !next.running) {
            if (BuildConfig.DEBUG) BirthdayTrace.event("complete", mutableState.value)
            Log.i("BirthdayCard", "complete generation=${next.generation} elapsedMs=${next.elapsedMs}")
        }
    }

    // Called exclusively from the debug-build receiver installed by BirthdayScreen.
    fun observeClock(held: Boolean? = null, seekMs: Double? = null, speed: Double? = null) {
        val current = mutableState.value
        val validSpeed = speed?.takeIf { it.isFinite() && it in 0.1..1.0 } ?: current.speed
        val next = if (seekMs != null && seekMs.isFinite() && current.celebration.running) {
            current.celebration.copy(elapsedMs = seekMs.coerceIn(0.0, 2999.0))
        } else current.celebration
        mutableState.value = current.copy(held = held ?: current.held, speed = validSpeed, celebration = next)
    }
}
