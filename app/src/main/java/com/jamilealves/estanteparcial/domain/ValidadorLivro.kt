package com.jamilealves.estanteparcial.domain

/** Mensagem de erro de cada campo do formulário (null = campo ok). */
data class ErrosCadastro(
    val titulo: String? = null,
    val autor: String? = null,
    val genero: String? = null,
    val ano: String? = null,
    val paginas: String? = null,
    val nota: String? = null,
) {
    val temErro: Boolean
        get() = titulo != null || autor != null || genero != null ||
            ano != null || paginas != null || nota != null
}

/** Valida o que o usuário digitou no cadastro. É puro Kotlin, então dá pra testar sem emulador. */
object ValidadorLivro {
    const val ANO_MINIMO = -800
    const val ANO_MAXIMO = 2100
    const val PAGINAS_MAXIMAS = 10_000

    fun validar(
        titulo: String,
        autor: String,
        genero: Genero?,
        ano: String,
        paginas: String,
        status: StatusLeitura,
        nota: Int?,
    ): ErrosCadastro {
        val anoNumero = ano.trim().toIntOrNull()
        val paginasTexto = paginas.trim()
        val paginasNumero = paginasTexto.toIntOrNull()

        return ErrosCadastro(
            titulo = if (titulo.isBlank()) "Informe o título do livro" else null,
            autor = if (autor.isBlank()) "Informe o autor" else null,
            genero = if (genero == null) "Escolha um gênero" else null,
            ano = when {
                ano.isBlank() -> "Informe o ano de publicação"
                anoNumero == null -> "Use só números (ex.: 1899)"
                anoNumero < ANO_MINIMO || anoNumero > ANO_MAXIMO -> "Informe um ano entre $ANO_MINIMO e $ANO_MAXIMO"
                else -> null
            },
            paginas = when {
                paginasTexto.isEmpty() -> null // páginas é opcional
                paginasNumero == null -> "Use só números"
                paginasNumero < 1 || paginasNumero > PAGINAS_MAXIMAS -> "Informe entre 1 e $PAGINAS_MAXIMAS páginas"
                else -> null
            },
            nota = if (status == StatusLeitura.LIDO && (nota == null || nota !in 1..5)) {
                "Dê uma nota de 1 a 5 estrelas"
            } else {
                null
            },
        )
    }
}

/** Ano negativo vira "a.C." (ex.: -375 → "375 a.C."). */
fun formatarAno(ano: Int): String = if (ano < 0) "${-ano} a.C." else ano.toString()
