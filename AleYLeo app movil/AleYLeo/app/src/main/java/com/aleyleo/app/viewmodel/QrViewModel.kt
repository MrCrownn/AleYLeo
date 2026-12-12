package com.aleyleo.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class QrViewModel : ViewModel() {
    private val _contenidoQR = MutableStateFlow("")
    val contenidoQR: StateFlow<String> = _contenidoQR.asStateFlow()

    fun guardarQR(contenido: String) {
        _contenidoQR.value = contenido
    }

    fun limpiarQR() {
        _contenidoQR.value = ""
    }
}
