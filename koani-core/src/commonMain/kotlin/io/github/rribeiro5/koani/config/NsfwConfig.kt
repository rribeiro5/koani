package io.github.rribeiro5.koani.config

import kotlinx.coroutines.flow.MutableStateFlow

internal class NsfwConfig(initialValue: Boolean?) {
    private val enabledState = MutableStateFlow(initialValue)

    var nsfwEnabled: Boolean?
        get() = enabledState.value
        set(value) {
            enabledState.value = value
        }
}
