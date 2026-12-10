package com.jamilealves.estanteparcial

import com.jamilealves.estanteparcial.domain.Genero
import com.jamilealves.estanteparcial.domain.StatusLeitura
import com.jamilealves.estanteparcial.domain.ValidadorLivro
import com.jamilealves.estanteparcial.domain.formatarAno
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorLivroTest {

    @Test
    fun cadastroValidoSemPaginasESemNota() {
        val erros = ValidadorLivro.validar("Duna", "Frank Herbert", Genero.FICCAO_CIENTIFICA, "1965", "", StatusLeitura.QUERO_LER, null)
        assertFalse(erros.temErro)
    }

    @Test
    fun camposVaziosGeramErro() {
        val erros = ValidadorLivro.validar("  ", "", null, "abc", "0", StatusLeitura.LIDO, null)
        assertNotNull(erros.titulo)
        assertNotNull(erros.autor)
        assertNotNull(erros.genero)
        assertNotNull(erros.ano)
        assertNotNull(erros.paginas)
        assertNotNull(erros.nota)
    }

    @Test
    fun anoNegativoEAceitoMasAnoMuitoGrandeNao() {
        assertFalse(ValidadorLivro.validar("A", "B", Genero.POESIA, "-500", "100", StatusLeitura.LIDO, 5).temErro)
        assertNotNull(ValidadorLivro.validar("A", "B", Genero.POESIA, "3000", "", StatusLeitura.QUERO_LER, null).ano)
    }

    @Test
    fun queroLerNaoExigeNota() {
        assertNull(ValidadorLivro.validar("A", "B", Genero.POESIA, "2000", "", StatusLeitura.QUERO_LER, 3).nota)
    }

    @Test
    fun formataAnoAntesDeCristo() {
        assertEquals("375 a.C.", formatarAno(-375))
        assertTrue(formatarAno(1899) == "1899")
    }
}
