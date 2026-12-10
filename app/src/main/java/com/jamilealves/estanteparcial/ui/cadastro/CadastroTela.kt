package com.jamilealves.estanteparcial.ui.cadastro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jamilealves.estanteparcial.R
import com.jamilealves.estanteparcial.domain.Genero
import com.jamilealves.estanteparcial.domain.StatusLeitura
import com.jamilealves.estanteparcial.ui.components.BotaoIcone
import com.jamilealves.estanteparcial.ui.components.BotaoPrincipal
import com.jamilealves.estanteparcial.ui.components.ChipSelecionavel
import com.jamilealves.estanteparcial.ui.components.EstadoCarregando
import com.jamilealves.estanteparcial.ui.components.EstadoErro
import com.jamilealves.estanteparcial.ui.components.SeletorDeNota

@Composable
fun CadastroTela(
    viewModel: CadastroViewModel,
    livroId: Int?,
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BotaoIcone(icone = R.drawable.ic_voltar, descricao = "Voltar", aoClicar = aoVoltar)
                Text(
                    text = if (estado.editando) "Editar livro" else "Novo livro",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            val erroDeCarga = estado.erroCarga
            when {
                estado.carregando -> EstadoCarregando(mensagem = "Abrindo o livro…")
                erroDeCarga != null -> EstadoErro(
                    mensagem = erroDeCarga,
                    aoTentarDeNovo = { livroId?.let(viewModel::carregarLivro) },
                )
                else -> Formulario(
                    estado = estado,
                    viewModel = viewModel,
                    aoSalvar = aoVoltar,
                )
            }
        }
    }
}

@Composable
private fun Formulario(
    estado: EstadoCadastro,
    viewModel: CadastroViewModel,
    aoSalvar: () -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CampoDeTexto(
            rotulo = "Título",
            valor = estado.titulo,
            aoMudar = viewModel::aoMudarTitulo,
            erro = estado.erros.titulo,
        )
        CampoDeTexto(
            rotulo = "Autor",
            valor = estado.autor,
            aoMudar = viewModel::aoMudarAutor,
            erro = estado.erros.autor,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Gênero", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = Genero.entries, key = { it.name }) { genero ->
                    ChipSelecionavel(
                        texto = genero.rotulo,
                        selecionado = estado.genero == genero,
                        aoClicar = { viewModel.aoMudarGenero(genero) },
                    )
                }
            }
            MensagemDeErro(estado.erros.genero)
        }

        CampoDeTexto(
            rotulo = "Ano de publicação",
            valor = estado.ano,
            aoMudar = viewModel::aoMudarAno,
            erro = estado.erros.ano,
            ajuda = "Livros antigos podem ter ano negativo (ex.: -375)",
            tipoDeTeclado = KeyboardType.Number,
        )
        CampoDeTexto(
            rotulo = "Páginas (opcional)",
            valor = estado.paginas,
            aoMudar = viewModel::aoMudarPaginas,
            erro = estado.erros.paginas,
            tipoDeTeclado = KeyboardType.Number,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ChipSelecionavel(
                    texto = "Quero Ler",
                    selecionado = estado.status == StatusLeitura.QUERO_LER,
                    aoClicar = { viewModel.aoMudarStatus(StatusLeitura.QUERO_LER) },
                )
                ChipSelecionavel(
                    texto = "Lido",
                    selecionado = estado.status == StatusLeitura.LIDO,
                    aoClicar = { viewModel.aoMudarStatus(StatusLeitura.LIDO) },
                )
            }
        }

        if (estado.status == StatusLeitura.LIDO) {
            Column {
                Text("Sua nota", style = MaterialTheme.typography.labelLarge)
                SeletorDeNota(nota = estado.nota, aoMudarNota = viewModel::aoMudarNota)
                MensagemDeErro(estado.erros.nota)
            }
        }

        Spacer(Modifier.height(4.dp))
        if (estado.salvando) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
            }
        } else {
            BotaoPrincipal(
                texto = "Salvar na estante",
                aoClicar = { viewModel.salvar(aoSalvar = aoSalvar) },
            )
        }
    }
}

@Composable
private fun CampoDeTexto(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    erro: String?,
    modifier: Modifier = Modifier,
    ajuda: String? = null,
    tipoDeTeclado: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        isError = erro != null,
        supportingText = {
            val mensagem = erro ?: ajuda
            if (mensagem != null) Text(mensagem)
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(keyboardType = tipoDeTeclado, imeAction = ImeAction.Next),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun MensagemDeErro(mensagem: String?) {
    if (mensagem != null) {
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp),
        )
    }
}
