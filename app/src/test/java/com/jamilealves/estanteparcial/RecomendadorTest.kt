package com.jamilealves.estanteparcial

import com.jamilealves.estanteparcial.domain.Genero
import com.jamilealves.estanteparcial.domain.LivroCatalogo
import com.jamilealves.estanteparcial.domain.LivroEstante
import com.jamilealves.estanteparcial.domain.Recomendador
import com.jamilealves.estanteparcial.domain.StatusLeitura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecomendadorTest {

    private val catalogo = listOf(
        LivroCatalogo(1, "Duna", "Frank Herbert", Genero.FICCAO_CIENTIFICA, 1965, 680),
        LivroCatalogo(2, "Fundação", "Isaac Asimov", Genero.FICCAO_CIENTIFICA, 1951, 256),
        LivroCatalogo(3, "Eu, Robô", "Isaac Asimov", Genero.FICCAO_CIENTIFICA, 1950, 320),
        LivroCatalogo(4, "Orgulho e Preconceito", "Jane Austen", Genero.ROMANCE, 1813, 424),
        LivroCatalogo(5, "A República", "Platão", Genero.FILOSOFIA, -375, 400),
        LivroCatalogo(6, "Ética a Nicômaco", "Aristóteles", Genero.FILOSOFIA, -340, 320),
    )

    private val estante = listOf(
        LivroEstante(1, "Fundação", "Isaac Asimov", Genero.FICCAO_CIENTIFICA, 1951, 256, StatusLeitura.LIDO, 5),
        LivroEstante(2, "Solaris", "Stanisław Lem", Genero.FICCAO_CIENTIFICA, 1961, null, StatusLeitura.LIDO, 4),
        LivroEstante(3, "Orgulho", "Jane Austen", Genero.ROMANCE, 1813, null, StatusLeitura.LIDO, 2),
        LivroEstante(4, "Drácula", "Bram Stoker", Genero.TERROR, 1897, null, StatusLeitura.QUERO_LER, null),
    )

    @Test
    fun perfilUsaSomenteLivrosLidosComNota4Ou5() {
        val perfil = Recomendador.perfilDaEstante(estante)
        assertNotNull(perfil)
        assertEquals(2, perfil!!.livrosConsiderados)
        assertEquals(Genero.FICCAO_CIENTIFICA, perfil.generosFavoritos.first())
    }

    @Test
    fun semLivroBemAvaliadoNaoHaPerfil() {
        assertNull(Recomendador.perfilDaEstante(listOf(estante[2], estante[3])))
    }

    @Test
    fun naoRecomendaLivroQueJaEstaNaEstante() {
        val perfil = Recomendador.perfilDaEstante(estante)!!
        val titulos = Recomendador.recomendar(perfil, catalogo, estante).map { it.livro.titulo }
        assertTrue("Fundação" !in titulos)
    }

    @Test
    fun mesmoAutorEMesmoGeneroFicamNaFrente() {
        val perfil = Recomendador.perfilDaEstante(estante)!!
        val resultado = Recomendador.recomendar(perfil, catalogo, estante)
        assertEquals("Eu, Robô", resultado.first().livro.titulo)
        assertTrue(resultado.first().motivo.contains("Isaac Asimov"))
        assertTrue(resultado.all { it.compatibilidade in 0..100 })
    }

    @Test
    fun anoNegativoNaoQuebraOCalculo() {
        assertEquals(0, Recomendador.faixaDeEpoca(-375))
        assertEquals(2, Recomendador.faixaDeEpoca(1899))
        assertEquals(3, Recomendador.faixaDeEpoca(1900))

        val meditacoes = LivroEstante(9, "Meditações", "Marco Aurélio", Genero.FILOSOFIA, 180, null, StatusLeitura.QUERO_LER, null)
        val resultado = Recomendador.recomendar(Recomendador.perfilDoLivro(meditacoes), catalogo, emptyList())
        assertTrue(resultado.take(2).all { it.livro.genero == Genero.FILOSOFIA })
    }

    @Test
    fun cossenoComVetorVazioEZero() {
        assertEquals(0.0, Recomendador.cosseno(emptyMap(), mapOf("a" to 1.0)), 0.0)
    }
}
