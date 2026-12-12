package com.aleyleo.app.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleyleo.app.data.remote.RetrofitClient
import com.aleyleo.app.data.remote.dto.AuditoriaDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuditoriaViewModel : ViewModel () {

    private val _logs = MutableStateFlow<List<AuditoriaDto>>(emptyList())
    val logs: StateFlow<List<AuditoriaDto>> = _logs.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun cargar(limit: Int=30){
        viewModelScope.launch {
            _cargando.value=true
            try {
                _logs.value= RetrofitClient.auditoria.ultimos(limit)
                _error.value=null
            }catch (e: Exception){
                _error.value=e.message ?: "No se puede cargar la actividad"
            }finally {
                _cargando.value=false
            }
        }
    }
}