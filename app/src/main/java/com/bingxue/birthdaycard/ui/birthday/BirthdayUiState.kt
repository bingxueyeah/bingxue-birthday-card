package com.bingxue.birthdaycard.ui.birthday

import com.bingxue.birthdaycard.domain.model.Celebration

data class BirthdayUiState(
    val celebration: Celebration = Celebration(),
    val greetingMs: Double = 0.0,
    val foreground: Boolean = true,
    val held: Boolean = false,
    val speed: Double = 1.0,
)

sealed interface Event {
    data object Celebrate : Event
    data class Foreground(val active: Boolean) : Event
}
