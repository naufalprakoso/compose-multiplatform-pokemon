package com.example.cmppokemon.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

open class BaseViewModel {
    private val job = SupervisorJob()
    protected val viewModelScope = CoroutineScope(job + Dispatchers.Main.immediate)

    open fun clear() {
        viewModelScope.cancel()
    }
}
