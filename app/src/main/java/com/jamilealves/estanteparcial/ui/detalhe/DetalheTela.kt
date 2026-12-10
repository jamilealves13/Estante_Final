package com.jamilealves.estanteparcial.ui.detalhe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jamilealves.estanteparcial.R
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.StatusLeitura
import com.jamilealves.estanteparcial.domain.formatarAno
import com.jamilealves.estanteparcial.ui.components.BotaoIcone
import com.jamilealves.estanteparcial.ui.components.BotaoPrincipal
import com.jamilealves.estanteparcial.ui.components.CapaLivro
import com.jamilealves.estanteparcial.ui.components.EstadoCarregando
import com.jamilealves.estanteparcial.ui.components.EstadoErro
import com.jamilealves.estanteparcial.ui.components.NotaEmEstrelas
import com.jamilealves.estanteparcial.ui.components.TagGenero
import com.jamilealves.estanteparcial.ui.theme.BordaSuave

@Composable
fun DetalheTela(
    viewModel: DetalheViewModel,
    aoVoltar: () -> Unit,
    aoEditar: (Int) -> Unit,
    aoBuscarParecidos: (Int) -> Unit,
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
            when (val atual = estado) {
                EstadoDetalhe.Carregando -> {
                    BarraSuperior(aoVoltar = aoVoltar)
                    EstadoCarregando(mensagem = "Abrindo o livro…")
                }
                is EstadoDetalhe.Erro -> {
                    BarraSuperior(aoVoltar = aoVoltar)
                    EstadoErro(mensagem = atual.mensagem, aoTentarDeNovo = viewModel::carregar)
                }
                is EstadoDetalhe.Conteudo -> DetalheDoLivro(
                    livro = atual.livro,
                    aoVoltar = aoVoltar,
                    aoEditar = { aoEditar(atual.livro.id) },
                    aoBuscarParecidos = { aoBuscarParecidos(atual.livro.id) },
                    aoRemover = { viewModel.remover(aoRemover = aoVoltar) },
                )
            }
        }
    }
}

@Composable
private fun BarraSuperior(aoVoltar: () -> Unit, aoEditar: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BotaoIcone(icone = R.drawable.ic_voltar, descricao = "Voltar", aoClicar = aoVoltar)
        Spacer(Modifier.weight(1f))
        if (aoEditar != null) {
            TextButton(onClick = aoEditar, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Editar", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun DetalheDoLivro(
    livro: LivroEstante,
    aoVoltar: () -> Unit,
    aoEditar: () -> Unit,
    aoBuscarParecidos: () -> Unit,
    aoRemover: () -> Unit,
) {
    var confirmandoRemocao by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BarraSuperior(aoVoltar = aoVoltar, aoEditar = aoEditar)

        CapaLivro(titulo = livro.titulo, id = livro.id, grande = true)
        Spacer(Modifier.height(20.dp))
        Text(
            text = livro.titulo,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = livro.autor,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        TagGenero(genero = livro.genero)
        Spacer(Modifier.height(16.dp))
        NotaEmEstrelas(nota = livro.nota)
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CartaoDeInformacao(rotulo = "Ano", valor = formatarAno(livro.ano), modifier = Modifier.weight(1f))
            CartaoDeInformacao(
                rotulo = "Páginas",
                valor = livro.paginas?.toString() ?: "—",
                modifier = Modifier.weight(1f),
            )
            CartaoDeInformacao(
                rotulo = "Status",
                valor = if (livro.status == StatusLeitura.LIDO) "Lido" else "Quero Ler",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(24.dp))
        BotaoPrincipal(
            texto = "Buscar livros parecidos",
            aoClicar = aoBuscarParecidos,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { confirmandoRemocao = true },
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(min = 52.dp),
        ) {
            Text(
                text = "Remover da estante",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    if (confirmandoRemocao) {
        AlertDialog(
            onDismissRequest = { confirmandoRemocao = false },
            title = { Text("Remover da estante?") },
            text = { Text("\"${livro.titulo}\" sai da sua estante. Você pode cadastrar o livro de novo depois.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmandoRemocao = false
                        aoRemover()
                    },
                ) {
                    Text("Remover")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoRemocao = false }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun CartaoDeInformacao(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, BordaSuave),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = rotulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}
