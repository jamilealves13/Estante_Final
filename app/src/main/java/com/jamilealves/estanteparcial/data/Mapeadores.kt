package com.jamilealves.estanteparcial.data

import com.jamilealves.estanteparcial.domain.Genero
import com.jamilealves.estanteparcial.domain.LivroCatalogo
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.StatusLeitura

// Converte o formato dos arquivos (DTO) para os modelos do app (domain) e vice-versa.
// Se um registro vier com gênero ou status que o app não conhece, devolve null e o registro é ignorado.

fun LivroCatalogoDto.paraDominio(): LivroCatalogo? {
    val generoDominio = Genero.doRotulo(genero) ?: return null
    return LivroCatalogo(
        id = id,
        titulo = titulo,
        autor = autor,
        genero = generoDominio,
        ano = ano,
        paginas = paginas,
    )
}

fun LivroEstanteDto.paraDominio(): LivroEstante? {
    val generoDominio = Genero.doRotulo(genero) ?: return null
    val statusDominio = StatusLeitura.entries.firstOrNull { it.name == status } ?: return null
    return LivroEstante(
        id = id,
        titulo = titulo,
        autor = autor,
        genero = generoDominio,
        ano = ano,
        paginas = paginas,
        status = statusDominio,
        nota = nota,
    )
}

fun LivroEstante.paraDto(): LivroEstanteDto = LivroEstanteDto(
    id = id,
    titulo = titulo,
    autor = autor,
    genero = genero.rotulo,
    ano = ano,
    paginas = paginas,
    status = status.name,
    nota = nota,
)
