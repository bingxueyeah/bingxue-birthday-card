package com.bingxue.birthdaycard.platform

import android.os.SystemClock
import com.bingxue.birthdaycard.BuildConfig
import com.bingxue.birthdaycard.ui.birthday.BirthdayUiState
import org.json.JSONArray
import org.json.JSONObject

/** Bounded Debug observation of real input, model updates and renderer work. */
object BirthdayTrace {
    private val samples = ArrayDeque<JSONObject>()
    private var active = false
    private var session = 0L
    private var dropped = 0
    private var lastSceneNs = 0L
    private var lastGreetingNs = 0L
    private var lastGeneration = -1
    private var lastRunning = false

    @Synchronized
    fun begin(state: BirthdayUiState): Boolean {
        if (!BuildConfig.DEBUG || !state.foreground || state.held || state.speed != 1.0) return false
        samples.clear()
        dropped = 0
        session = SystemClock.elapsedRealtimeNanos()
        lastSceneNs = 0L
        lastGreetingNs = 0L
        lastGeneration = -1
        lastRunning = false
        active = true
        event("trace-start", state)
        return true
    }

    @Synchronized
    fun stop(state: BirthdayUiState) {
        event("trace-stop", state)
        active = false
    }

    private fun stateSample(kind: String, state: BirthdayUiState) = JSONObject()
        .put("kind", kind).put("monotonicNs", SystemClock.elapsedRealtimeNanos())
        .put("foreground", state.foreground).put("held", state.held).put("speed", state.speed)
        .put("generation", state.celebration.generation).put("running", state.celebration.running)
        .put("elapsedMs", state.celebration.elapsedMs).put("greetingMs", state.greetingMs)
        .put("feedback", state.celebration.feedback)

    private fun append(sample: JSONObject) {
        if (samples.size == 2048) {
            samples.removeFirst()
            dropped++
        }
        samples.addLast(sample)
    }

    @Synchronized
    fun event(kind: String, state: BirthdayUiState) {
        if (BuildConfig.DEBUG && active) append(stateSample(kind, state))
    }

    @Synchronized
    fun scene(state: BirthdayUiState, visiblePaper: Int, opacity: Float) {
        if (!BuildConfig.DEBUG || !active) return
        val now = SystemClock.elapsedRealtimeNanos()
        if (now - lastSceneNs < 100_000_000L && lastGeneration == state.celebration.generation &&
            lastRunning == state.celebration.running) return
        lastSceneNs = now
        lastGeneration = state.celebration.generation
        lastRunning = state.celebration.running
        append(stateSample("scene-applied", state).put("visiblePaper", visiblePaper).put("paperOpacity", opacity))
    }

    @Synchronized
    fun greeting(greetingMs: Double, offsetDp: Double) {
        if (!BuildConfig.DEBUG || !active) return
        val now = SystemClock.elapsedRealtimeNanos()
        if (now - lastGreetingNs < 100_000_000L) return
        lastGreetingNs = now
        append(JSONObject().put("kind", "greeting-drawn").put("monotonicNs", now)
            .put("greetingMs", greetingMs).put("offsetDp", offsetDp))
    }

    @Synchronized
    fun json() = JSONObject().put("sessionMonotonicNs", session).put("active", active)
        .put("dropped", dropped).put("capacity", 2048).put("samples", JSONArray(samples.toList()))
}
