package com.jamilealves.estanteparcial

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jamilealves.estanteparcial.navigation.EstanteNavegacao
import com.jamilealves.estanteparcial.ui.theme.EstanteTema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // O app só tem tema claro; sem isso, com o celular no modo escuro os ícones
        // da barra de status ficariam claros em cima do fundo creme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        val dependencias = (application as EstanteAplicativo).dependencias
        setContent {
            EstanteTema {
                EstanteNavegacao(dependencias)
            }
        }
    }
}
