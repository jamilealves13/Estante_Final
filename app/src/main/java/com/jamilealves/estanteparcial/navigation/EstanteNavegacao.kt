package com.jamilealves.estanteparcial.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.jamilealves.estanteparcial.data.Dependencias
import com.jamilealves.estanteparcial.ui.cadastro.CadastroTela
import com.jamilealves.estanteparcial.ui.cadastro.CadastroViewModel
import com.jamilealves.estanteparcial.ui.detalhe.DetalheTela
import com.jamilealves.estanteparcial.ui.detalhe.DetalheViewModel
import com.jamilealves.estanteparcial.ui.estante.EstanteTela
import com.jamilealves.estanteparcial.ui.estante.EstanteViewModel
import com.jamilealves.estanteparcial.ui.recomendacoes.RecomendacoesTela
import com.jamilealves.estanteparcial.ui.recomendacoes.RecomendacoesViewModel

@Composable
fun EstanteNavegacao(dependencias: Dependencias) {
    val pilha = rememberNavBackStack(RotaEstante)

    NavDisplay(
        backStack = pilha,
        onBack = { pilha.removeLastOrNull() },
        // o decorator de ViewModel faz cada tela da pilha ter o seu próprio ViewModel
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<RotaEstante> {
                val viewModel = viewModel<EstanteViewModel>(
                    factory = viewModelFactory {
                        initializer { EstanteViewModel(dependencias.estanteRepository) }
                    },
                )
                EstanteTela(
                    viewModel = viewModel,
                    aoAbrirLivro = { pilha.add(RotaDetalhe(it)) },
                    aoCadastrarLivro = { pilha.add(RotaCadastro()) },
                    aoVerRecomendacoes = { pilha.add(RotaRecomendacoes()) },
                )
            }
            entry<RotaDetalhe> { rota ->
                val viewModel = viewModel<DetalheViewModel>(
                    factory = viewModelFactory {
                        initializer { DetalheViewModel(rota.livroId, dependencias.estanteRepository) }
                    },
                )
                DetalheTela(
                    viewModel = viewModel,
                    aoVoltar = { pilha.removeLastOrNull() },
                    aoEditar = { pilha.add(RotaCadastro(it)) },
                    aoBuscarParecidos = { pilha.add(RotaRecomendacoes(it)) },
                )
            }
            entry<RotaCadastro> { rota ->
                val viewModel = viewModel<CadastroViewModel>(
                    factory = viewModelFactory {
                        initializer { CadastroViewModel(rota.livroId, dependencias.estanteRepository) }
                    },
                )
                CadastroTela(
                    viewModel = viewModel,
                    livroId = rota.livroId,
                    aoVoltar = { pilha.removeLastOrNull() },
                )
            }
            entry<RotaRecomendacoes> { rota ->
                val viewModel = viewModel<RecomendacoesViewModel>(
                    factory = viewModelFactory {
                        initializer {
                            RecomendacoesViewModel(
                                rota.livroBaseId,
                                dependencias.estanteRepository,
                                dependencias.catalogoRepository,
                            )
                        }
                    },
                )
                RecomendacoesTela(
                    viewModel = viewModel,
                    aoVoltar = { pilha.removeLastOrNull() },
                )
            }
        },
    )
}
