package com.jamilealves.estanteparcial

import android.app.Application
import com.jamilealves.estanteparcial.data.Dependencias

class EstanteAplicativo : Application() {
    val dependencias: Dependencias by lazy { Dependencias(this) }
}
