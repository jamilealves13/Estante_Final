package com.jamilealves.estanteparcial.ui.recomendacoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jamilealves.estanteparcial.data.CatalogoRepository
import com.jamilealves.estanteparcial.data.EstanteRepository
import com.jamilealves.estanteparcial.domain.LivroCatalogo
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.StatusLeitura
import com.jamilealves.estanteparcial.domain.Recomendacao
import com.jamilealves.estanteparcial.domain.Recomendador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EstadoRecomendacoes {
    data object Carregando : EstadoRecomendacoes
    data class Erro(val mensagem: String) : EstadoRecomendacoes

    /** Ainda não dá pra recomendar (nenhum livro bem avaliado, ou o livro-base sumiu). */
    data class SemPerfil(val explicacao: String) : EstadoRecomendacoes

    data class Conteudo(
        val titulo: String,
        val descricaoDoPerfil: String,
        val itens: List<Recomendacao>,
    ) : EstadoRecomendacoes
}

/**
 * Com [livroBaseId] nulo, recomenda a partir do gosto geral do usuário
 * (livros lidos com 4 ou 5 estrelas). Com id, recomenda livros parecidos
 * com aquele livro específico.
 */
class RecomendacoesViewModel(
    private val livroBaseId: Int?,
    private val estanteRepositorio: EstanteRepository,
    private val catalogoRepositorio: CatalogoRepository,
) : ViewModel() {

    private sealed interface CargaCatalogo {
        data object Carregando : CargaCatalogo
        data class Pronta(val livros: List<LivroCatalogo>) : CargaCatalogo
        data object Falhou : CargaCatalogo
    }

    private val catalogo = MutableStateFlow<CargaCatalogo>(CargaCatalogo.Carregando)
    private val mensagensCanal = Channel<String>(Channel.BUFFERED)
    val mensagens = mensagensCanal.receiveAsFlow()

    val estado: StateFlow<EstadoRecomendacoes> =
        combine(catalogo, estanteRepositorio.livros) { cargaCatalogo, estante ->
            when (cargaCatalogo) {
                CargaCatalogo.Carregando -> EstadoRecomendacoes.Carregando
                CargaCatalogo.Falhou -> EstadoRecomendacoes.Erro("Não consegui abrir o catálogo de livros.")
                is CargaCatalogo.Pronta -> montarEstado(cargaCatalogo.livros, estante)
            }
        }
            .flowOn(Dispatchers.Default) // a conta de similaridade roda fora da thread da tela
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = EstadoRecomendacoes.Carregando,
            )

    init {
        carregar()
    }

    fun carregar() {
        catalogo.value = CargaCatalogo.Carregando
        viewModelScope.launch {
            catalogo.value = try {
                estanteRepositorio.garantirCarregado()
                CargaCatalogo.Pronta(catalogoRepositorio.listar())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CargaCatalogo.Falhou
            }
        }
    }

    fun queroLer(livro: LivroCatalogo) {
        viewModelScope.launch {
            try {
                estanteRepositorio.salvar(
                    LivroEstante(
                        id = 0,
                        titulo = livro.titulo,
                        autor = livro.autor,
                        genero = livro.genero,
                        ano = livro.ano,
                        paginas = livro.paginas,
                        status = StatusLeitura.QUERO_LER,
                        nota = null,
                    ),
                )
                mensagensCanal.trySend("\"${livro.titulo}\" foi para Quero Ler.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagensCanal.trySend("Não foi possível adicionar o livro. Tente de novo.")
            }
        }
    }

    private fun montarEstado(
        livrosDoCatalogo: List<LivroCatalogo>,
        estante: List<LivroEstante>,
    ): EstadoRecomendacoes {
        if (livroBaseId != null) {
            val base = estante.firstOrNull { it.id == livroBaseId }
                ?: return EstadoRecomendacoes.SemPerfil("Esse livro não está mais na sua estante.")
            val perfil = Recomendador.perfilDoLivro(base)
            return EstadoRecomendacoes.Conteudo(
                titulo = "Parecidos com ${base.titulo}",
                descricaoDoPerfil = "Livros do catálogo com gênero, autor e época próximos de ${base.titulo}.",
                itens = Recomendador.recomendar(perfil, livrosDoCatalogo, estante),
            )
        }

        val perfil = Recomendador.perfilDaEstante(estante)
            ?: return EstadoRecomendacoes.SemPerfil(
                "Marque livros como lidos e dê 4 ou 5 estrelas. É a partir deles que a Estante descobre o que você gosta.",
            )
        val quantidade = perfil.livrosConsiderados
        val livrosTexto = if (quantidade == 1) "1 livro que você avaliou" else "$quantidade livros que você avaliou"
        return EstadoRecomendacoes.Conteudo(
            titulo = "Parecidos com você",
            descricaoDoPerfil = "Baseado em $livrosTexto com 4 ou 5 estrelas. " +
                "Seus gêneros favoritos: ${perfil.generosFavoritos.joinToString(", ") { it.rotulo }}.",
            itens = Recomendador.recomendar(perfil, livrosDoCatalogo, estante),
        )
    }
}
