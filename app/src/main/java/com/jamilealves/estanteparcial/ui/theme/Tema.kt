package com.jamilealves.estanteparcial.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// O design da Estante é claro (creme + vinho), então o app usa só o esquema claro.
private val EsquemaClaro = lightColorScheme(
    primary = Vinho,
    onPrimary = SobreVinho,
    secondary = Salvia,
    onSecondary = SobreSalvia,
    background = Creme,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieSuave,
    onSurfaceVariant = TextoSecundario,
    outline = TextoTerciario,
    outlineVariant = BordaSuave,
    error = Erro,
    onError = SobreVinho,
)

@Composable
fun EstanteTema(conteudo: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaClaro,
        typography = Tipografia,
        content = conteudo,
    )
}
