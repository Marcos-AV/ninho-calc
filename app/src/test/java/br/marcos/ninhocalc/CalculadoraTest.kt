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

    /** Relatório 3: o "0" do Brigão não foi lido pelo OCR -> deduzido pelo total -> 50 50 0 */
    @Test
    fun relatorio3ZeroNaoLido() {
        val tokens = listOf(
            tk("Tropa Total: 600,000", 65, 905, 470, 50),
            tk("Quantidade de Tropa", 62, 1220, 304, 35),
            tk("300.0k", 497, 1278, 131, 34),
            tk("300.0k", 798, 1278, 132, 34)
        )
        val t = Calculadora.extrair(tokens, 1080)
        assertEquals(0L, t.brigao)
        assertEquals(300_000L, t.patrulheiro)
        assertEquals(300_000L, t.atirador)
        assertEquals(listOf(0), t.inferidas)
        assertEquals("50 50 0", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /** Coluna do meio faltando com valor diferente de zero: deduz pelo total. */
    @Test
    fun deduzValorNaoZero() {
        val t = Calculadora.deduzirFaltantes(listOf(130 to 136_000L, 545 to 408_000L), 738, 680_000L)
        assertEquals(136_000L, t.patrulheiro)
        assertEquals("20 60 20", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /** Ninho com um tipo só: dois zeros não lidos. */
    @Test
    fun doisZerosNaoLidos() {
        val t = Calculadora.deduzirFaltantes(listOf(798 to 500_000L), 1080, 500_000L)
        assertEquals("0 100 0", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /**
     * Relatório 4 (bug da 1.0.7): ícone do Brigão lido como "O" e o "0" do Atirador não lido.
     * A fileira tinha 3 itens ("O", 150.0k, 350.0k) e saía 30 70 0. Correto: 70 0 30.
     */
    @Test
    fun relatorio4IconeLidoComoZeroEZeroNaoLido() {
        val tokens = listOf(
            tk("Tropa Total: 500,000", 90, 1190, 470, 50),
            tk("Quantidade de Tropa", 88, 1485, 305, 35),
            tk("O", 122, 1540, 46, 40), tk("150.0k", 193, 1543, 126, 34),
            tk("350.0k", 497, 1543, 130, 34)
        )
        val t = Calculadora.extrair(tokens, 1080)
        assertEquals(150_000L, t.brigao)
        assertEquals(350_000L, t.patrulheiro)
        assertEquals(0L, t.atirador)
        assertEquals(listOf(2), t.inferidas)
        assertEquals("70 0 30", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /** Os três números e os três ícones lidos (ícones como "O"/"D"/"0"): usa o número à direita de cada ícone. */
    @Test
    fun icones0EmTodasAsColunas() {
        val tokens = listOf(
            tk("Quantidade de Tropa", 60, 1130, 260, 35),
            tk("0", 85, 1170, 30), tk("136.0k", 130, 1170),
            tk("D", 290, 1170, 30), tk("136.0k", 330, 1170),
            tk("0", 500, 1170, 30), tk("408.0k", 545, 1170)
        )
        val t = Calculadora.extrair(tokens, 738)
        assertEquals("20 60 20", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /** Relatórios 1 e 2 também com a largura do print (caminho usado pelo app). */
    @Test
    fun relatorios1e2ComLargura() {
        val r1 = listOf(
            tk("Tropa Total: 680,000", 60, 820, 400),
            tk("Quantidade de Tropa", 60, 1130, 260),
            tk("O", 85, 1170, 30), tk("136.0k", 130, 1170),
            tk("136.0k", 330, 1170), tk("408.0k", 545, 1170)
        )
        assertEquals("20 60 20", Calculadora.formatar(Calculadora.proporcaoEnvio(Calculadora.extrair(r1, 738))))
        val r2 = listOf(
            tk("Tropa", 65, 905), tk("Total:", 190, 905), tk("500,000", 335, 905),
            tk("Quantidade de Tropa", 60, 1220, 300),
            tk("O", 125, 1275, 40), tk("150.0k", 195, 1275),
            tk("D", 425, 1275, 40), tk("350.0k", 497, 1275),
            tk("O", 728, 1275, 40), tk("O", 798, 1275, 30)
        )
        assertEquals("70 0 30", Calculadora.formatar(Calculadora.proporcaoEnvio(Calculadora.extrair(r2, 1080))))
    }

    /** OCR perdeu o ponto decimal: "4500k" é 450.0k. */
    @Test
    fun pontoDecimalPerdido() {
        assertEquals(450_000L, Calculadora.lerNumero("4500k"))
        assertEquals(136_000L, Calculadora.lerNumero("1360k"))
        assertEquals(450_000L, Calculadora.lerNumero("450k"))
    }

    /** Relatório 5 (erro da 1.0.8): Nv. 4, 900.000 = 450k Brigão, 0 Patrulheiro (não lido), 450k Atirador. */
    private fun relatorio5(total: String, brigao: String = "450.0k") = listOf(
        tk(total, 65, 905, 470, 50),
        tk("Quantidade de Tropa", 62, 1220, 304, 35),
        tk(brigao, 193, 1278, 132, 34),
        tk("450.0k", 798, 1278, 132, 34)
    )

    @Test
    fun relatorio5Normal() {
        val t = Calculadora.extrair(relatorio5("Tropa Total:900,000"), 1080)
        assertTrue(t.consistente)
        assertEquals("0 50 50", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    @Test
    fun relatorio5TotalComLetraO() {
        val t = Calculadora.extrair(relatorio5("Tropa Total:9O0,000"), 1080)
        assertEquals(900_000L, t.totalInformado)
        assertTrue(t.consistente)
        assertEquals("0 50 50", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    @Test
    fun relatorio5PontoPerdido() {
        val t = Calculadora.extrair(relatorio5("Tropa Total:900,000", brigao = "4500k"), 1080)
        assertEquals(450_000L, t.brigao)
        assertEquals("0 50 50", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }

    /** Número com zero a mais (45000k): reparado dividindo por 10 porque passa sozinho do total. */
    @Test
    fun reparaExcessoPeloTotal() {
        assertEquals(listOf(450_000L, 450_000L), Calculadora.repararExcesso(listOf(4_500_000L, 450_000L), 900_000L))
    }

    /** Total lido errado (90.000): não trava mais; o resultado sai e o app pede conferência. */
    @Test
    fun totalErradoNaoTrava() {
        val t = Calculadora.extrair(relorio5Total90k(), 1080)
        assertTrue(!t.consistente)
        assertEquals("0 50 50", Calculadora.formatar(Calculadora.proporcaoEnvio(t)))
    }
    private fun relorio5Total90k() = relatorio5("Tropa Total:90,000")

    @Test
    fun detectaLeituraErrada() {
        val t = TropasNinho(150_000, 35_000, 0, 500_000)
        assertTrue(!t.consistente)
    }
}
