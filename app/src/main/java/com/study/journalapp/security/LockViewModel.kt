package com.study.journalapp.security

import androidx.lifecycle.ViewModel
import com.study.journalapp.R
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class LockViewModel(private val pinManager: PinManager) : ViewModel() {
    enum class Mode { ENTER, SET, CONFIRM }

    companion object { const val MIN_LENGTH = 4 }

    private val _mode = MutableStateFlow(if (pinManager.isPinSet()) Mode.ENTER else Mode.SET)
    val mode: StateFlow<Mode> = _mode

    private val _error = MutableStateFlow<Int?>(null)
    val error: StateFlow<Int?> = _error

    private val _unlocked = Channel<Unit>(Channel.BUFFERED)
    val unlocked = _unlocked.receiveAsFlow()

    private var firstPin: String? = null

    fun onSubmit(pin: String) {
        _error.value = null
        when (_mode.value) {
            Mode.ENTER -> {
                if (pinManager.verify(pin)) _unlocked.trySend(Unit)
                else _error.value = R.string.pin_wrong
            }

            Mode.SET -> {
                if (pin.length < MIN_LENGTH) {
                    _error.value = R.string.pin_too_short
                } else {
                    firstPin = pin
                    _mode.value = Mode.CONFIRM
                }
            }
            Mode.CONFIRM -> {
                if (pin == firstPin) {
                    pinManager.setPin(pin)
                    _unlocked.trySend(Unit)
                } else {
                    firstPin = null
                    _mode.value = Mode.SET
                    _error.value = R.string.pin_mismatch
                }
            }
        }
    }
}