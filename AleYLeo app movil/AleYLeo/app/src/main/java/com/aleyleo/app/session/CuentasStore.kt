package com.aleyleo.app.session

import android.content.Context
import android.content.SharedPreferences
import com.aleyleo.app.model.CuentaRecordada
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Cuentas recordadas en el dispositivo.
 * Guarda solo nombre, correo, username y rol. Nunca la contraseña.
 */
object CuentasStore {

    private const val PREFS = "aleyleo_cuentas"
    private const val KEY = "cuentas"

    private val gson = Gson()
    private val tipoLista = object : TypeToken<List<CuentaRecordada>>() {}.type

    private var prefs: SharedPreferences? = null

    private val _cuentas = MutableStateFlow<List<CuentaRecordada>>(emptyList())
    val cuentas: StateFlow<List<CuentaRecordada>> = _cuentas.asStateFlow()

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _cuentas.value = leer()
    }

    fun guardar(cuenta: CuentaRecordada) {
        if (cuenta.mail.isBlank()) return

        val actuales = _cuentas.value
            .filterNot { it.mail.equals(cuenta.mail, ignoreCase = true) }
            .plus(cuenta)

        _cuentas.value = actuales
        persistir(actuales)
    }

    fun eliminar(mail: String) {
        val actuales = _cuentas.value
            .filterNot { it.mail.equals(mail, ignoreCase = true) }

        _cuentas.value = actuales
        persistir(actuales)
    }

    private fun leer(): List<CuentaRecordada> {
        val json = prefs?.getString(KEY, null) ?: return emptyList()
        return runCatching {
            gson.fromJson<List<CuentaRecordada>>(json, tipoLista)
        }.getOrDefault(emptyList())
    }

    private fun persistir(cuentas: List<CuentaRecordada>) {
        prefs?.edit()
            ?.putString(KEY, gson.toJson(cuentas))
            ?.apply()
    }
}
