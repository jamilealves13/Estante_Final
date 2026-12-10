package com.jamilealves.estanteparcial.data

import android.content.Context
import com.jamilealves.estanteparcial.domain.LivroCatalogo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Lê o catálogo de livros que vem embutido no app (assets/livros_seed.json).
 * O arquivo só é lido e desserializado uma vez; depois fica em memória.
 */
class CatalogoRepository(
    context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val contextoDoApp = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }
    private var cache: List<LivroCatalogo>? = null

    suspend fun listar(): List<LivroCatalogo> {
        cache?.let { return it }
        val lidos = withContext(dispatcher) {
            val texto = contextoDoApp.assets.open(ARQUIVO).bufferedReader().use { it.readText() }
            json.decodeFromString<List<LivroCatalogoDto>>(texto).mapNotNull { it.paraDominio() }
        }
        cache = lidos
        return lidos
    }

    companion object {
        const val ARQUIVO = "livros_seed.json"
    }
}
