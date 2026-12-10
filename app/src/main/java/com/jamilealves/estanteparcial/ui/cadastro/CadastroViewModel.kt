package com.jamilealves.estanteparcial.ui.cadastro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jamilealves.estanteparcial.data.EstanteRepository
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.StatusLeitura
import com.jamilealves.estanteparcial.domain.ErrosCadastro
import com.jamilealves.estanteparcial.domain.Genero
import com.jamilealves.estanteparcial.domain.ValidadorLivro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoCadastro(
    val editando: Boolean = false,
    val carregando: Boolean = false,
    val erroCarga: String? = null,
    val titulo: String = "",
    val autor: String = "",
    val genero: Genero? = null,
    val ano: String = "",
    val paginas: String = "",
    val status: StatusLeitura = StatusLeitura.QUERO_LER,
    val nota: Int? = null,
    val erros: ErrosCadastro = ErrosCadastro(),
    val salvando: Boolean = false,
)

/**
 * Formulário de cadastro/edição. Com [livroId] nulo cadastra um livro novo;
 * com id, carrega o livro da estante e edita.
 */
class CadastroViewModel(
    private val livroId: Int?,
    private val repositorio: EstanteRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoCadastro(editando = livroId != null, carregando = livroId != null))
    val estado: StateFlow<EstadoCadastro> = _estado.asStateFlow()

    private val mensagensCanal = Channel<String>(Channel.BUFFERED)
    val mensagens = mensagensCanal.receiveAsFlow()

    init {
        if (livroId != null) carregarLivro(livroId)
    }

    fun carregarLivro(id: Int) {
        _estado.update { it.copy(carregando = true, erroCarga = null) }
        viewModelScope.launch {
            try {
                val livro = repositorio.buscar(id)
                if (livro == null) {
                    _estado.update { it.copy(carregando = false, erroCarga = "Esse livro não está mais na sua estante.") }
                } else {
                    _estado.update {
                        it.copy(
                            carregando = false,
                            titulo = livro.titulo,
                            autor = livro.autor,
                            genero = livro.genero,
                            ano = livro.ano.toString(),
                            paginas = livro.paginas?.toString() ?: "",
                            status = livro.status,
                            nota = livro.nota,
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(carregando = false, erroCarga = "Não consegui abrir o livro.") }
            }
        }
    }

    // Cada alteração limpa o erro do próprio campo, pra mensagem sumir assim que a pessoa corrige.
    fun aoMudarTitulo(valor: String) = _estado.update { it.copy(titulo = valor, erros = it.erros.copy(titulo = null)) }
    fun aoMudarAutor(valor: String) = _estado.update { it.copy(autor = valor, erros = it.erros.copy(autor = null)) }
    fun aoMudarGenero(valor: Genero) = _estado.update { it.copy(genero = valor, erros = it.erros.copy(genero = null)) }
    fun aoMudarAno(valor: String) = _estado.update { it.copy(ano = valor, erros = it.erros.copy(ano = null)) }
    fun aoMudarPaginas(valor: String) = _estado.update { it.copy(paginas = valor, erros = it.erros.copy(paginas = null)) }
    fun aoMudarNota(valor: Int) = _estado.update { it.copy(nota = valor, erros = it.erros.copy(nota = null)) }

    fun aoMudarStatus(valor: StatusLeitura) = _estado.update {
        it.copy(status = valor, erros = it.erros.copy(nota = null))
    }

    fun salvar(aoSalvar: () -> Unit) {
        val atual = _estado.value
        if (atual.salvando || atual.carregando) return

        val erros = ValidadorLivro.validar(
            titulo = atual.titulo,
            autor = atual.autor,
            genero = atual.genero,
            ano = atual.ano,
            paginas = atual.paginas,
            status = atual.status,
            nota = atual.nota,
        )
        val genero = atual.genero
        val ano = atual.ano.trim().toIntOrNull()
        if (erros.temErro || genero == null || ano == null) {
            _estado.update { it.copy(erros = erros) }
            mensagensCanal.trySend("Revise os campos destacados.")
            return
        }

        _estado.update { it.copy(salvando = true, erros = ErrosCadastro()) }
        viewModelScope.launch {
            try {
                repositorio.salvar(
                    LivroEstante(
                        id = livroId ?: 0,
                        titulo = atual.titulo.trim(),
                        autor = atual.autor.trim(),
                        genero = genero,
                        ano = ano,
                        paginas = atual.paginas.trim().toIntOrNull(),
                        status = atual.status,
                        nota = if (atual.status == StatusLeitura.LIDO) atual.nota else null,
                    ),
                )
                aoSalvar()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(salvando = false) }
                mensagensCanal.trySend("Não foi possível salvar. Tente de novo.")
            }
        }
    }
}
