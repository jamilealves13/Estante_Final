package com.jamilealves.estanteparcial.data

import com.jamilealves.estanteparcial.domain.LivroEstante
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Estante do usuário. Os livros ficam salvos num arquivo JSON dentro do
 * armazenamento interno do app (estante.json), então continuam lá depois
 * de fechar e abrir o app de novo. Na primeira abertura (quando o arquivo
 * ainda não existe), a estante é preenchida com os livros de exemplo de
 * estante_inicial.json.
 *
 * [livros] é um fluxo: qualquer tela que observa ele é atualizada sozinha
 * quando um livro entra, muda ou sai.
 */
class EstanteRepository(
    private val arquivo: File,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    // devolve o texto do JSON inicial, ou null se não houver (assim os testes não precisam de Context)
    private val lerInicial: () -> String? = { null },
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var carregado = false

    private val livrosAtuais = MutableStateFlow<List<LivroEstante>>(emptyList())
    val livros: StateFlow<List<LivroEstante>> = livrosAtuais.asStateFlow()

    /** Lê o arquivo do disco, mesmo que já tenha lido antes (usado no "tentar de novo"). */
    suspend fun carregar() {
        mutex.withLock { lerDoDisco() }
    }

    /** Só lê o arquivo se ainda não tiver lido. */
    suspend fun garantirCarregado() {
        mutex.withLock {
            if (!carregado) lerDoDisco()
        }
    }

    suspend fun buscar(id: Int): LivroEstante? {
        garantirCarregado()
        return livrosAtuais.value.firstOrNull { it.id == id }
    }

    /** Se o livro ainda não tem id (id = 0), cria um novo; senão, atualiza o que já existe. */
    suspend fun salvar(livro: LivroEstante): LivroEstante {
        return mutex.withLock {
            if (!carregado) lerDoDisco()
            val antigos = livrosAtuais.value
            val salvo = if (livro.id == 0) {
                livro.copy(id = (antigos.maxOfOrNull { it.id } ?: 0) + 1)
            } else {
                livro
            }
            val novos = if (antigos.any { it.id == salvo.id }) {
                antigos.map { if (it.id == salvo.id) salvo else it }
            } else {
                antigos + salvo
            }
            gravar(novos)
            salvo
        }
    }

    suspend fun remover(id: Int) {
        mutex.withLock {
            if (!carregado) lerDoDisco()
            gravar(livrosAtuais.value.filter { it.id != id })
        }
    }

    private suspend fun lerDoDisco() {
        val lidos = withContext(dispatcher) {
            if (arquivo.exists()) {
                decodificar(arquivo.readText())
            } else {
                val inicial = lerInicial()
                if (inicial == null) {
                    emptyList()
                } else {
                    // grava logo os exemplos: daqui pra frente só vale o estante.json,
                    // então a estante não é repopulada nem se o usuário apagar tudo
                    decodificar(inicial).also { escreverNoArquivo(it) }
                }
            }
        }
        livrosAtuais.value = lidos
        carregado = true
    }

    private fun decodificar(texto: String): List<LivroEstante> =
        json.decodeFromString<List<LivroEstanteDto>>(texto).mapNotNull { it.paraDominio() }

    private suspend fun gravar(novos: List<LivroEstante>) {
        withContext(dispatcher) { escreverNoArquivo(novos) }
        livrosAtuais.value = novos
    }

    /** Só mexe no disco; quem chama deve estar no [dispatcher]. */
    private fun escreverNoArquivo(livros: List<LivroEstante>) {
        val texto = json.encodeToString(livros.map { it.paraDto() })
        // escreve num arquivo temporário e troca no final, pra não corromper o arquivo se der erro no meio
        val temporario = File(arquivo.parentFile, arquivo.name + ".tmp")
        temporario.writeText(texto)
        if (!temporario.renameTo(arquivo)) {
            arquivo.writeText(texto)
            temporario.delete()
        }
    }
}
