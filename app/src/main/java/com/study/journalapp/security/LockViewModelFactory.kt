package com.study.journalapp.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class LockViewModelFactory(private val pinManager: PinManager)
    : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LockViewModel::class.java)) {
            return LockViewModel(pinManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}