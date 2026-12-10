package com.jamilealves.estanteparcial.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jamilealves.estanteparcial.domain.Genero
import com.jamilealves.estanteparcial.ui.theme.BordaCampo
import com.jamilealves.estanteparcial.ui.theme.Dourado
import com.jamilealves.estanteparcial.ui.theme.LombadaAzul
import com.jamilealves.estanteparcial.ui.theme.LombadaMarrom
import com.jamilealves.estanteparcial.ui.theme.LombadaOliva
import com.jamilealves.estanteparcial.ui.theme.LombadaRoxo
import com.jamilealves.estanteparcial.ui.theme.LombadaTijolo
import com.jamilealves.estanteparcial.ui.theme.LombadaVinho
import com.jamilealves.estanteparcial.ui.theme.Salvia
import com.jamilealves.estanteparcial.ui.theme.SobreSalvia
import com.jamilealves.estanteparcial.ui.theme.SobreVinho
import com.jamilealves.estanteparcial.ui.theme.TagAreiaFundo
import com.jamilealves.estanteparcial.ui.theme.TagAreiaTexto
import com.jamilealves.estanteparcial.ui.theme.TagCinzaFundo
import com.jamilealves.estanteparcial.ui.theme.TagCinzaTexto
import com.jamilealves.estanteparcial.ui.theme.TagVerdeFundo
import com.jamilealves.estanteparcial.ui.theme.TagVerdeTexto

enum class CorLombada(val cor: Color) {
    MARROM(LombadaMarrom),
    VINHO(LombadaVinho),
    AZUL(LombadaAzul),
    TIJOLO(LombadaTijolo),
    OLIVA(LombadaOliva),
    ROXO(LombadaRoxo),
    ;

    companion object {
        /** A cor sai do id do livro, então o mesmo livro sempre tem a mesma lombada. */
        fun doLivro(id: Int): CorLombada = entries[Math.floorMod(id, entries.size)]
    }
}

enum class EstiloTag(val fundo: Color, val texto: Color) {
    VERDE(TagVerdeFundo, TagVerdeTexto),
    AREIA(TagAreiaFundo, TagAreiaTexto),
    CINZA(TagCinzaFundo, TagCinzaTexto),
    ;

    companion object {
        fun doGenero(genero: Genero): EstiloTag = when (genero) {
            Genero.FICCAO_CIENTIFICA, Genero.FANTASIA, Genero.DISTOPIA, Genero.AVENTURA -> VERDE
            Genero.ROMANCE, Genero.DRAMA, Genero.POESIA, Genero.CONTOS, Genero.INFANTOJUVENIL -> AREIA
            Genero.FICCAO, Genero.TERROR, Genero.SUSPENSE, Genero.POLICIAL,
            Genero.FILOSOFIA, Genero.NAO_FICCAO, Genero.MEMORIAS -> CINZA
        }
    }
}

/** Primeiras letras das duas primeiras palavras do título (ex.: "Cem Anos de Solidão" → "CA"). */
fun iniciaisDoTitulo(titulo: String): String =
    titulo.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

/** "Capa" do livro: como não tem imagem, é uma lombada colorida com as iniciais do título. */
@Composable
fun CapaLivro(
    titulo: String,
    id: Int,
    modifier: Modifier = Modifier,
    grande: Boolean = false,
) {
    val raioMenor = if (grande) 10.dp else 6.dp
    val raioMaior = if (grande) 22.dp else 14.dp
    val forma = RoundedCornerShape(
        topStart = raioMenor,
        topEnd = raioMaior,
        bottomEnd = raioMaior,
        bottomStart = raioMenor,
    )
    Box(
        modifier = modifier
            .size(
                width = if (grande) 176.dp else 56.dp,
                height = if (grande) 256.dp else 84.dp,
            )
            .clip(forma)
            .background(CorLombada.doLivro(id).cor)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = iniciaisDoTitulo(titulo),
            color = SobreVinho,
            style = if (grande) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
fun TagGenero(genero: Genero, modifier: Modifier = Modifier) {
    val estilo = EstiloTag.doGenero(genero)
    Text(
        text = genero.rotulo,
        color = estilo.texto,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .background(estilo.fundo, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** Nota em estrelas (só leitura). Sem nota, mostra um texto. */
@Composable
fun NotaEmEstrelas(nota: Int?, modifier: Modifier = Modifier) {
    if (nota == null) {
        Text(
            text = "Ainda não avaliado",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
    } else {
        val estrelas = nota.coerceIn(0, 5)
        Text(
            text = "★".repeat(estrelas) + "☆".repeat(5 - estrelas),
            color = Dourado,
            style = MaterialTheme.typography.titleMedium,
            modifier = modifier.clearAndSetSemantics { contentDescription = "Nota $estrelas de 5" },
        )
    }
}

/** Escolha da nota (1 a 5 estrelas) no formulário. Cada estrela tem 48dp de área de toque. */
@Composable
fun SeletorDeNota(
    nota: Int?,
    aoMudarNota: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.selectableGroup()) {
        for (estrela in 1..5) {
            val preenchida = nota != null && estrela <= nota
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .selectable(
                        selected = nota == estrela,
                        onClick = { aoMudarNota(estrela) },
                        role = Role.RadioButton,
                    )
                    .semantics {
                        contentDescription = if (estrela == 1) "1 estrela" else "$estrela estrelas"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (preenchida) "★" else "☆",
                    color = Dourado,
                    fontSize = 30.sp,
                )
            }
        }
    }
}

/** Chip em formato de pílula. Selecionado fica sálvia. */
@Composable
fun ChipSelecionavel(
    texto: String,
    selecionado: Boolean,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = aoClicar,
        shape = CircleShape,
        color = if (selecionado) Salvia else MaterialTheme.colorScheme.surface,
        contentColor = if (selecionado) SobreSalvia else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, if (selecionado) Salvia else BordaCampo),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.RadioButton
                this.selected = selecionado
            },
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = texto, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
fun BotaoIcone(
    @DrawableRes icone: Int,
    descricao: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = aoClicar, modifier = modifier.size(48.dp)) {
        Icon(painter = painterResource(icone), contentDescription = descricao)
    }
}

@Composable
fun BotaoPrincipal(
    texto: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
) {
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        shape = CircleShape,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

// ---- Estados de tela: carregando, erro e vazio ----

@Composable
fun EstadoCarregando(mensagem: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun EstadoErro(
    mensagem: String,
    aoTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Algo deu errado",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = aoTentarDeNovo,
            shape = CircleShape,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text("Tentar de novo")
        }
    }
}

@Composable
fun EstadoVazio(
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    rotuloDoBotao: String? = null,
    aoClicarNoBotao: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (rotuloDoBotao != null && aoClicarNoBotao != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = aoClicarNoBotao,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(rotuloDoBotao)
            }
        }
    }
}
