package com.aleyleo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.aleyleo.app.navigation.AppNavigation
import com.aleyleo.app.model.CuentaRecordada
import com.aleyleo.app.session.CuentasStore
import com.aleyleo.app.session.SesionActual
import com.aleyleo.app.session.TokenStore
import com.aleyleo.app.ui.theme.AleYLeoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        TokenStore.init(applicationContext)
        CuentasStore.init(applicationContext)
        TokenStore.usuario()?.let { usuario ->
            SesionActual.iniciar(usuario)
            CuentasStore.guardar(
                CuentaRecordada(
                    nombre = usuario.nombre,
                    mail = usuario.mail,
                    username = usuario.username,
                    rol = usuario.rol
                )
            )
        }
        enableEdgeToEdge()
        setContent {
            AleYLeoTheme {
                val navController = rememberNavController()
                AppNavigation(
                    navController = navController,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
