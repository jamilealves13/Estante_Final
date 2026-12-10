package com.jamilealves.estanteparcial.ui.detalhe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jamilealves.estanteparcial.data.EstanteRepository
import com.jamilealves.estanteparcial.domain.LivroEstante
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EstadoDetalhe {
    data object Carregando : EstadoDetalhe
    data class Erro(val mensagem: String) : EstadoDetalhe
    data class Conteudo(val livro: LivroEstante) : EstadoDetalhe
}

class DetalheViewModel(
    private val livroId: Int,
    private val repositorio: EstanteRepository,
) : ViewModel() {

    private val carregou = MutableStateFlow<Boolean?>(null) // null = carregando, false = falhou
    private val mensagensCanal = Channel<String>(Channel.BUFFERED)

    /** Avisos rápidos (snackbar). Cada mensagem é entregue uma vez só. */
    val mensagens = mensagensCanal.receiveAsFlow()

    val estado: StateFlow<EstadoDetalhe> =
        combine(carregou, repositorio.livros) { ok, livros ->
            when (ok) {
                null -> EstadoDetalhe.Carregando
                false -> EstadoDetalhe.Erro("Não consegui abrir a sua estante.")
                true -> {
                    val livro = livros.firstOrNull { it.id == livroId }
                    if (livro == null) {
                        EstadoDetalhe.Erro("Esse livro não está mais na sua estante.")
                    } else {
                        EstadoDetalhe.Conteudo(livro)
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoDetalhe.Carregando,
        )

    init {
        carregar()
    }

    fun carregar() {
        carregou.value = null
        viewModelScope.launch {
            carregou.value = try {
                repositorio.garantirCarregado()
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
        }
    }

    fun remover(aoRemover: () -> Unit) {
        viewModelScope.launch {
            try {
                repositorio.remover(livroId)
                aoRemover()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagensCanal.trySend("Não foi possível remover o livro. Tente de novo.")
            }
        }
    }
}
