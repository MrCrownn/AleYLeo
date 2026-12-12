package com.aleyleo.app.session

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
object SessionEvents {

    private val _expirada = MutableSharedFlow<Unit>(extraBufferCapacity=1)
    val expirada: SharedFlow<Unit> =_expirada.asSharedFlow()

    fun notificarExpirada(){
        _expirada.tryEmit(Unit)
    }
}