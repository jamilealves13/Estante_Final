package com.jamilealves.estanteparcial.data

import android.content.Context
import java.io.File

/**
 * Injeção de dependência manual: um lugar só que cria os repositórios e
 * entrega pros ViewModels.
 */
class Dependencias(context: Context) {
    val catalogoRepository = CatalogoRepository(context)
    val estanteRepository = EstanteRepository(
        arquivo = File(context.filesDir, "estante.json"),
        lerInicial = { context.assets.open("estante_inicial.json").bufferedReader().use { it.readText() } },
    )
}
