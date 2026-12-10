package com.jamilealves.estanteparcial.ui.recomendacoes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jamilealves.estanteparcial.R
import com.jamilealves.estanteparcial.domain.Recomendacao
import com.jamilealves.estanteparcial.ui.components.BotaoIcone
import com.jamilealves.estanteparcial.ui.components.CapaLivro
import com.jamilealves.estanteparcial.ui.components.EstadoCarregando
import com.jamilealves.estanteparcial.ui.components.EstadoErro
import com.jamilealves.estanteparcial.ui.components.EstadoVazio
import com.jamilealves.estanteparcial.ui.components.TagGenero
import com.jamilealves.estanteparcial.ui.theme.BordaSuave
import com.jamilealves.estanteparcial.ui.theme.TagVerdeFundo
import com.jamilealves.estanteparcial.ui.theme.TagVerdeTexto

@Composable
fun RecomendacoesTela(
    viewModel: RecomendacoesViewModel,
    aoVoltar: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.mensagens.collect { avisos.showSnackbar(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(avisos) },
    ) { margens ->
        Column(modifier = Modifier.padding(margens)) {
            val titulo = (estado as? EstadoRecomendacoes.Conteudo)?.titulo ?: "Recomendações"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BotaoIcone(icone = R.drawable.ic_voltar, descricao = "Voltar", aoClicar = aoVoltar)
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 4.dp, end = 12.dp),
                )
            }

            when (val atual = estado) {
                EstadoRecomendacoes.Carregando -> EstadoCarregando(mensagem = "Procurando livros parecidos…")
                is EstadoRecomendacoes.Erro -> EstadoErro(
                    mensagem = atual.mensagem,
                    aoTentarDeNovo = viewModel::carregar,
                )
                is EstadoRecomendacoes.SemPerfil -> EstadoVazio(
                    titulo = "Ainda não dá pra recomendar",
                    texto = atual.explicacao,
                    rotuloDoBotao = "Voltar para a estante",
                    aoClicarNoBotao = aoVoltar,
                )
                is EstadoRecomendacoes.Conteudo -> ListaDeRecomendacoes(
                    estado = atual,
                    aoQuererLer = { viewModel.queroLer(it.livro) },
                )
            }
        }
    }
}

@Composable
private fun ListaDeRecomendacoes(
    estado: EstadoRecomendacoes.Conteudo,
    aoQuererLer: (Recomendacao) -> Unit,
) {
    if (estado.itens.isEmpty()) {
        EstadoVazio(
            titulo = "Nada novo por aqui",
            texto = "Todos os livros parecidos do catálogo já estão na sua estante.",
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "perfil") {
            Text(
                text = estado.descricaoDoPerfil,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                    .padding(14.dp),
            )
        }
        items(items = estado.itens, key = { it.livro.id }) { recomendacao ->
            CartaoDeRecomendacao(recomendacao = recomendacao, aoQuererLer = { aoQuererLer(recomendacao) })
        }
    }
}

@Composable
private fun CartaoDeRecomendacao(
    recomendacao: Recomendacao,
    aoQuererLer: () -> Unit,
) {
    val livro = recomendacao.livro
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BordaSuave),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CapaLivro(titulo = livro.titulo, id = livro.id)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${recomendacao.compatibilidade}% compatível",
                    style = MaterialTheme.typography.labelSmall,
                    color = TagVerdeTexto,
                    modifier = Modifier
                        .background(TagVerdeFundo, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Text(
                    text = livro.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = livro.autor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TagGenero(genero = livro.genero)
                Text(
                    text = recomendacao.motivo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = aoQuererLer,
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Quero ler", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
