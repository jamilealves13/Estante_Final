package com.jamilealves.estanteparcial.ui.estante

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jamilealves.estanteparcial.data.EstanteRepository
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.StatusLeitura
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EstadoEstante {
    data object Carregando : EstadoEstante
    data class Erro(val mensagem: String) : EstadoEstante

    /** A estante inteira está vazia (nenhum livro, nem lido nem quero ler). */
    data object Vazio : EstadoEstante

    data class Conteudo(
        val abaSelecionada: StatusLeitura,
        val livros: List<LivroEstante>,
        val totalLidos: Int,
        val totalQueroLer: Int,
    ) : EstadoEstante
}

class EstanteViewModel(
    private val repositorio: EstanteRepository,
) : ViewModel() {

    private sealed interface Carga {
        data object Carregando : Carga
        data object Pronta : Carga
        data class Falhou(val mensagem: String) : Carga
    }

    private val abaSelecionada = MutableStateFlow(StatusLeitura.LIDO)
    private val carga = MutableStateFlow<Carga>(Carga.Carregando)

    val estado: StateFlow<EstadoEstante> =
        combine(carga, repositorio.livros, abaSelecionada) { estadoCarga, livros, aba ->
            when (estadoCarga) {
                Carga.Carregando -> EstadoEstante.Carregando
                is Carga.Falhou -> EstadoEstante.Erro(estadoCarga.mensagem)
                Carga.Pronta -> if (livros.isEmpty()) {
                    EstadoEstante.Vazio
                } else {
                    EstadoEstante.Conteudo(
                        abaSelecionada = aba,
                        livros = livros
                            .filter { it.status == aba }
                            .sortedBy { it.titulo.lowercase() },
                        totalLidos = livros.count { it.status == StatusLeitura.LIDO },
                        totalQueroLer = livros.count { it.status == StatusLeitura.QUERO_LER },
                    )
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoEstante.Carregando,
        )

    init {
        carregar()
    }

    fun carregar() {
        carga.value = Carga.Carregando
        viewModelScope.launch {
            carga.value = try {
                repositorio.carregar()
                Carga.Pronta
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Carga.Falhou("Não consegui abrir a sua estante. Confira o armazenamento do aparelho e tente de novo.")
            }
        }
    }

    fun selecionarAba(aba: StatusLeitura) {
        abaSelecionada.value = aba
    }
}
