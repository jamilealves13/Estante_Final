package com.jamilealves.estanteparcial.domain

import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Um livro sugerido, com a porcentagem de compatibilidade e o motivo em texto. */
data class Recomendacao(
    val livro: LivroCatalogo,
    val compatibilidade: Int,
    val motivo: String,
)

/**
 * "Gosto" do usuário em forma de vetor. As chaves são características do
 * livro ("g:Fantasia", "a:Tolkien", "e:2") e os valores são o peso de cada uma.
 */
data class Perfil(
    val vetor: Map<String, Double>,
    val generos: Set<Genero>,
    val autores: Set<String>,
    val generosFavoritos: List<Genero>,
    val livrosConsiderados: Int,
    val tituloBase: String? = null,
)

/**
 * Recomendação por similaridade de cosseno. Cada livro vira um vetor com
 * gênero (peso maior), autor e época. O perfil do usuário é a soma dos
 * vetores dos livros lidos que ele avaliou com 4 ou 5, e cada livro do
 * catálogo é comparado com esse perfil.
 */
object Recomendador {
    const val NOTA_MINIMA = 4
    const val COMPATIBILIDADE_MINIMA = 5

    private const val PESO_GENERO = 3.0
    private const val PESO_AUTOR = 1.5
    private const val PESO_EPOCA = 1.0
    private const val FATOR_EPOCA_VIZINHA = 0.4

    /** Época do livro, em faixas, pra que ano muito antigo (inclusive negativo) não quebre a conta. */
    fun faixaDeEpoca(ano: Int): Int = when {
        ano < 1500 -> 0
        ano < 1800 -> 1
        ano < 1900 -> 2
        ano < 1950 -> 3
        ano < 1990 -> 4
        else -> 5
    }

    fun vetorDe(genero: Genero, autor: String, ano: Int): Map<String, Double> {
        val faixa = faixaDeEpoca(ano)
        val vetor = mutableMapOf<String, Double>()
        vetor["g:" + genero.name] = PESO_GENERO
        vetor["a:" + normalizar(autor)] = PESO_AUTOR
        vetor["e:$faixa"] = PESO_EPOCA
        // 1899 e 1900 são quase a mesma época, então a faixa do lado também ganha um pouco de peso
        vetor["e:${faixa - 1}"] = PESO_EPOCA * FATOR_EPOCA_VIZINHA
        vetor["e:${faixa + 1}"] = PESO_EPOCA * FATOR_EPOCA_VIZINHA
        return vetor
    }

    /** Perfil geral: livros lidos com nota 4 ou 5. Devolve null se ainda não tem nenhum. */
    fun perfilDaEstante(estante: List<LivroEstante>): Perfil? {
        val gostados = estante.filter {
            it.status == StatusLeitura.LIDO && (it.nota ?: 0) >= NOTA_MINIMA
        }
        if (gostados.isEmpty()) return null

        val soma = mutableMapOf<String, Double>()
        val pesoPorGenero = mutableMapOf<Genero, Double>()
        for (livro in gostados) {
            val peso = (livro.nota ?: NOTA_MINIMA) / 5.0
            for ((chave, valor) in vetorDe(livro.genero, livro.autor, livro.ano)) {
                soma[chave] = (soma[chave] ?: 0.0) + valor * peso
            }
            pesoPorGenero[livro.genero] = (pesoPorGenero[livro.genero] ?: 0.0) + peso
        }
        return Perfil(
            vetor = soma,
            generos = gostados.map { it.genero }.toSet(),
            autores = gostados.map { it.autor }.toSet(),
            generosFavoritos = pesoPorGenero.entries.sortedByDescending { it.value }.take(3).map { it.key },
            livrosConsiderados = gostados.size,
        )
    }

    /** Perfil de um livro só, usado no "Buscar livros parecidos" do detalhe. */
    fun perfilDoLivro(livro: LivroEstante): Perfil = Perfil(
        vetor = vetorDe(livro.genero, livro.autor, livro.ano),
        generos = setOf(livro.genero),
        autores = setOf(livro.autor),
        generosFavoritos = listOf(livro.genero),
        livrosConsiderados = 1,
        tituloBase = livro.titulo,
    )

    fun recomendar(
        perfil: Perfil,
        catalogo: List<LivroCatalogo>,
        estante: List<LivroEstante>,
        limite: Int = 30,
    ): List<Recomendacao> {
        val jaTem = estante.map { chaveDe(it.titulo, it.autor) }.toSet()
        return catalogo
            .filter { chaveDe(it.titulo, it.autor) !in jaTem }
            .map { livro ->
                val cosseno = cosseno(perfil.vetor, vetorDe(livro.genero, livro.autor, livro.ano))
                Recomendacao(
                    livro = livro,
                    compatibilidade = (cosseno * 100).roundToInt().coerceIn(0, 100),
                    motivo = motivoDe(perfil, livro),
                )
            }
            .filter { it.compatibilidade >= COMPATIBILIDADE_MINIMA }
            .sortedWith(compareByDescending<Recomendacao> { it.compatibilidade }.thenBy { it.livro.titulo })
            .take(limite)
    }

    fun cosseno(a: Map<String, Double>, b: Map<String, Double>): Double {
        var produto = 0.0
        for ((chave, valor) in a) {
            produto += valor * (b[chave] ?: 0.0)
        }
        val normaA = norma(a)
        val normaB = norma(b)
        if (normaA == 0.0 || normaB == 0.0) return 0.0
        return produto / (normaA * normaB)
    }

    private fun norma(v: Map<String, Double>): Double = sqrt(v.values.sumOf { it * it })

    private fun motivoDe(perfil: Perfil, livro: LivroCatalogo): String {
        val mesmoAutor = perfil.autores.any { normalizar(it) == normalizar(livro.autor) }
        val mesmoGenero = livro.genero in perfil.generos
        val base = perfil.tituloBase
        return when {
            base != null && mesmoAutor -> "Do mesmo autor de $base"
            base != null && mesmoGenero -> "Mesmo gênero de $base: ${livro.genero.rotulo}"
            base != null -> "Da mesma época de $base"
            mesmoAutor -> "Você gostou de outros livros de ${livro.autor}"
            mesmoGenero -> "Porque você gostou de livros de ${livro.genero.rotulo}"
            else -> "Da mesma época dos livros que você gostou"
        }
    }

    private fun chaveDe(titulo: String, autor: String) = normalizar(titulo) + "|" + normalizar(autor)

    private fun normalizar(texto: String) = texto.trim().lowercase()
}
