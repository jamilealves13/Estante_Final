package com.jamilealves.estanteparcial.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Formato do livros_seed.json. É só o formato do arquivo; o app usa LivroCatalogo (domain). */
@Serializable
data class LivroCatalogoDto(
    val id: Int,
    val titulo: String,
    val autor: String,
    val genero: String,
    @SerialName("decada") val ano: Int,
    val paginas: Int? = null,
)

/** Formato de cada livro dentro do estante.json (o arquivo salvo no aparelho). */
@Serializable
data class LivroEstanteDto(
    val id: Int,
    val titulo: String,
    val autor: String,
    val genero: String,
    val ano: Int,
    val paginas: Int? = null,
    val status: String,
    val nota: Int? = null,
)
