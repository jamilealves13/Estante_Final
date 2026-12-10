package com.jamilealves.estanteparcial.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Cada tela do app é uma rota. Só ids viajam entre as telas; quem abre
// a tela busca o livro no repositório.

@Serializable
data object RotaEstante : NavKey

@Serializable
data class RotaDetalhe(val livroId: Int) : NavKey

/** Com [livroId] nulo, cadastra um livro novo; com id, edita aquele livro. */
@Serializable
data class RotaCadastro(val livroId: Int? = null) : NavKey

/** Com [livroBaseId] nulo, recomenda pelo gosto geral; com id, livros parecidos com aquele. */
@Serializable
data class RotaRecomendacoes(val livroBaseId: Int? = null) : NavKey
