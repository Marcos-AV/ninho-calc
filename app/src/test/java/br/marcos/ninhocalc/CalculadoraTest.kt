package br.marcos.ninhocalc

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraTest {

    private fun tk(t: String, x: Int, y: Int, w: Int = 120, h: Int = 40) = Token(t, x, y, x + w, y + h)

    @Test
    fun numeros() {
        assertEquals(150_000L, Calculadora.lerNumero("150.0k"))
        assertEquals(136_000L, Calculadora.lerNumero("136.0k"))
        assertEquals(1_250_000L, Calculadora.lerNumero("1.25M"))
        assertEquals(680_000L, Calculadora.lerNumero("680,000"))
        assertEquals(0L, Calculadora.lerNumero("0"))
        assertEquals(0L, Calculadora.lerNumero("O"))
        assertEquals(null, Calculadora.lerNumero("Brigão"))
    }

    @Test
    fun arredondamentoSoma100() {
        val p = Calculadora.arredondarPara100(doubleArrayOf(33.33, 33.33, 33.34))
        assertEquals(100, p.sum())
    }

    /** Relatório 1: Nv. 3, 680.000 tropas (136k / 136k / 408k) -> 20 60 20 */
    @Test
    fun relatorio1() {
        val tokens = listOf(
            tk("Tropa Total: 680,000", 60, 820, 400),
            tk("Quantidade de Tropa", 60, 1130, 260),
            tk("O", 85, 1170, 30), tk("136.0k", 130, 1170),
            tk("136.0k", 330, 1170), tk("408.0k", 545, 1170)
        )
        val t = Calculadora.extrair(tokens)
        assertEquals(680_000L, t.totalInformado)
        assertTrue(t.consistente)
        assertEquals("20 60 20", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /** Relatório 2: Nv. 3, 500.000 tropas (150k / 350k / 0) -> 70 0 30 */
    @Test
    fun relatorio2ComIconesLidosComoLetra() {
        val tokens = listOf(
            tk("Tropa", 65, 905), tk("Total:", 190, 905), tk("500,000", 335, 905),
            tk("Quantidade de Tropa", 60, 1220, 300),
            tk("O", 125, 1275, 40), tk("150.0k", 195, 1275),
            tk("D", 425, 1275, 40), tk("350.0k", 497, 1275),
            tk("O", 728, 1275, 40), tk("O", 798, 1275, 30)
        )
        val t = Calculadora.extrair(tokens)
        assertEquals(150_000L, t.brigao)
        assertEquals(350_000L, t.patrulheiro)
        assertEquals(0L, t.atirador)
        assertEquals(500_000L, t.totalInformado)
        assertArrayEquals(intArrayOf(70, 0, 30), Calculadora.proporcaoEnvio(t))
    }

    @Test
    fun detectaLeituraErrada() {
        val t = TropasNinho(150_000, 35_000, 0, 500_000)
        assertTrue(!t.consistente)
    }
}
