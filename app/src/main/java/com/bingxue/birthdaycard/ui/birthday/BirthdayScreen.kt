package com.bingxue.birthdaycard.ui.birthday

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bingxue.birthdaycard.platform.DebugObservation
import com.bingxue.birthdaycard.BuildConfig
import com.bingxue.birthdaycard.ui.birthday.components.CardContent
import com.bingxue.birthdaycard.ui.birthday.components.BirthdayScene
import com.bingxue.birthdaycard.ui.birthday.components.SceneObservation
import com.pico.spatial.ui.foundation.layout.depth

@Composable
fun BirthdayScreen() {
    val model: BirthdayViewModel = viewModel()
    val state by model.state.collectAsStateWithLifecycle(minActiveState = Lifecycle.State.CREATED)
    val lifecycleOwner = LocalLifecycleOwner.current
    var foreground by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(model, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            foreground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            model.dispatch(Event.Foreground(foreground))
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        model.dispatch(Event.Foreground(foreground))
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(model, foreground) {
        var previous = 0L
        while (foreground) {
            withFrameNanos { now ->
                if (previous != 0L) model.frame((now - previous) / 1_000_000.0)
                previous = now
            }
        }
    }
    DisposableEffect(model) { onDispose { model.dispatch(Event.Foreground(false)) } }
    val sceneObservation = remember { SceneObservation() }
    DebugObservation(model, sceneObservation)
    Box(Modifier.size(960.dp, 800.dp).depth(400.dp)) {
        BirthdayScene(state.celebration, state.foreground, sceneObservation,
            if (BuildConfig.DEBUG) state else null)
        // The transparent full-size scene must not occlude the native controls' accessibility tree.
        // Their spatial placement still comes from cardPlane and the scene's entity transforms.
        CardContent(state.greetingMs, state.celebration.feedback) { model.dispatch(Event.Celebrate) }
    }
}
