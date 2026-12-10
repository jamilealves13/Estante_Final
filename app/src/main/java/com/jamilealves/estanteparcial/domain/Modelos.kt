package com.jamilealves.estanteparcial.domain

enum class StatusLeitura { LIDO, QUERO_LER }

enum class Genero(val rotulo: String) {
    ROMANCE("Romance"),
    FICCAO("Ficção"),
    FICCAO_CIENTIFICA("Ficção Científica"),
    FANTASIA("Fantasia"),
    AVENTURA("Aventura"),
    TERROR("Terror"),
    SUSPENSE("Suspense"),
    POLICIAL("Policial"),
    DISTOPIA("Distopia"),
    DRAMA("Drama"),
    CONTOS("Contos"),
    POESIA("Poesia"),
    FILOSOFIA("Filosofia"),
    NAO_FICCAO("Não-ficção"),
    MEMORIAS("Memórias"),
    INFANTOJUVENIL("Infantojuvenil"),
    ;

    companion object {
        fun doRotulo(rotulo: String): Genero? =
            entries.firstOrNull { it.rotulo.equals(rotulo.trim(), ignoreCase = true) }
    }
}

/**
 * Livro do catálogo (o arquivo livros_seed.json). Serve só de referência
 * pra recomendação: não tem status nem nota, isso é coisa do usuário.
 */
data class LivroCatalogo(
    val id: Int,
    val titulo: String,
    val autor: String,
    val genero: Genero,
    val ano: Int,
    val paginas: Int?,
)

/**
 * Livro que o usuário colocou na própria estante. A nota só existe
 * quando o livro foi lido.
 */
data class LivroEstante(
    val id: Int,
    val titulo: String,
    val autor: String,
    val genero: Genero,
    val ano: Int,
    val paginas: Int?,
    val status: StatusLeitura,
    val nota: Int?,
)
