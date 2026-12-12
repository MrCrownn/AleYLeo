package com.aleyleo.app.session

import android.content.Context
import android.content.SharedPreferences
import com.aleyleo.app.model.Usuario
import com.google.gson.Gson

object TokenStore {
    private const val PREFS="aleyleo_session"
    private const val KEY_TOKEN="token"
    private const val KEY_USUARIO= "usuario"
    private val gson = Gson()
    private var prefs: SharedPreferences? =null

    fun init(context: Context){
        prefs=context.applicationContext
            .getSharedPreferences(PREFS,Context.MODE_PRIVATE)
    }
    fun guardar(token: String?,usuario: Usuario){
        prefs?.edit()
            ?.putString(KEY_TOKEN,token.orEmpty())
            ?.putString(KEY_USUARIO,gson.toJson(usuario))
            ?.apply()
    }
    fun token(): String?=
        prefs?.getString(KEY_TOKEN,null)?.takeIf { it.isNotBlank() }
    fun usuario(): Usuario?{
        val json = prefs?.getString(KEY_USUARIO,null)?: return null
        return runCatching { gson.fromJson(json,Usuario::class.java) }.getOrNull()
    }
    fun limpiar(){
        prefs?.edit()?.clear()?.apply()
    }

}