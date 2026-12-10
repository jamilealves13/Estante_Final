package com.jamilealves.estanteparcial.ui.estante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jamilealves.estanteparcial.R
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.StatusLeitura
import com.jamilealves.estanteparcial.ui.components.BotaoIcone
import com.jamilealves.estanteparcial.ui.components.CapaLivro
import com.jamilealves.estanteparcial.ui.components.ChipSelecionavel
import com.jamilealves.estanteparcial.ui.components.EstadoCarregando
import com.jamilealves.estanteparcial.ui.components.EstadoErro
import com.jamilealves.estanteparcial.ui.components.EstadoVazio
import com.jamilealves.estanteparcial.ui.components.NotaEmEstrelas
import com.jamilealves.estanteparcial.ui.components.TagGenero
import com.jamilealves.estanteparcial.ui.theme.BordaSuave

@Composable
fun EstanteTela(
    viewModel: EstanteViewModel,
    aoAbrirLivro: (Int) -> Unit,
    aoCadastrarLivro: () -> Unit,
    aoVerRecomendacoes: () -> Unit,
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    EstanteConteudo(
        estado = estado,
        aoSelecionarAba = viewModel::selecionarAba,
        aoTentarDeNovo = viewModel::carregar,
        aoAbrirLivro = aoAbrirLivro,
        aoCadastrarLivro = aoCadastrarLivro,
        aoVerRecomendacoes = aoVerRecomendacoes,
    )
}

@Composable
private fun EstanteConteudo(
    estado: EstadoEstante,
    aoSelecionarAba: (StatusLeitura) -> Unit,
    aoTentarDeNovo: () -> Unit,
    aoAbrirLivro: (Int) -> Unit,
    aoCadastrarLivro: () -> Unit,
    aoVerRecomendacoes: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (estado is EstadoEstante.Conteudo || estado is EstadoEstante.Vazio) {
                ExtendedFloatingActionButton(
                    onClick = aoCadastrarLivro,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    icon = { Icon(painter = painterResource(R.drawable.ic_mais), contentDescription = null) },
                    text = { Text("Novo livro", style = MaterialTheme.typography.labelLarge) },
                )
            }
        },
    ) { margens ->
        Column(modifier = Modifier.padding(margens)) {
            Cabecalho(aoVerRecomendacoes = aoVerRecomendacoes)
            when (estado) {
                EstadoEstante.Carregando -> EstadoCarregando(mensagem = "Abrindo a sua estante…")
                is EstadoEstante.Erro -> EstadoErro(mensagem = estado.mensagem, aoTentarDeNovo = aoTentarDeNovo)
                EstadoEstante.Vazio -> EstadoVazio(
                    titulo = "Sua estante está vazia",
                    texto = "Cadastre os livros que você já leu (com nota) e os que quer ler. " +
                        "A partir das suas notas o app sugere o próximo livro.",
                    rotuloDoBotao = "Cadastrar o primeiro livro",
                    aoClicarNoBotao = aoCadastrarLivro,
                )
                is EstadoEstante.Conteudo -> ListaDeLivros(
                    estado = estado,
                    aoSelecionarAba = aoSelecionarAba,
                    aoAbrirLivro = aoAbrirLivro,
                )
            }
        }
    }
}

@Composable
private fun Cabecalho(aoVerRecomendacoes: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Minha Estante",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f),
        )
        BotaoIcone(
            icone = R.drawable.ic_busca,
            descricao = "Ver livros recomendados",
            aoClicar = aoVerRecomendacoes,
        )
    }
}

@Composable
private fun ListaDeLivros(
    estado: EstadoEstante.Conteudo,
    aoSelecionarAba: (StatusLeitura) -> Unit,
    aoAbrirLivro: (Int) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            ChipSelecionavel(
                texto = "Lidos (${estado.totalLidos})",
                selecionado = estado.abaSelecionada == StatusLeitura.LIDO,
                aoClicar = { aoSelecionarAba(StatusLeitura.LIDO) },
            )
        }
        item {
            ChipSelecionavel(
                texto = "Quero Ler (${estado.totalQueroLer})",
                selecionado = estado.abaSelecionada == StatusLeitura.QUERO_LER,
                aoClicar = { aoSelecionarAba(StatusLeitura.QUERO_LER) },
            )
        }
    }

    if (estado.livros.isEmpty()) {
        val nomeDaAba = if (estado.abaSelecionada == StatusLeitura.LIDO) "lido" else "na fila"
        EstadoVazio(
            titulo = "Nenhum livro aqui",
            texto = "Você ainda não tem livros $nomeDaAba. Toque em \"Novo livro\" ou mude o status de um livro que já está na estante.",
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = estado.livros, key = { it.id }) { livro ->
                CartaoDoLivro(livro = livro, aoClicar = { aoAbrirLivro(livro.id) })
            }
        }
    }
}

@Composable
private fun CartaoDoLivro(livro: LivroEstante, aoClicar: () -> Unit) {
    Surface(
        onClick = aoClicar,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, BordaSuave),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CapaLivro(titulo = livro.titulo, id = livro.id)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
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
                if (livro.status == StatusLeitura.LIDO) {
                    NotaEmEstrelas(nota = livro.nota)
                }
            }
        }
    }
}
