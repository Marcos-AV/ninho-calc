package br.marcos.ninhocalc

import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.floor

/** Pedaço de texto reconhecido pelo OCR, com a caixa onde ele está na imagem. */
data class Token(val text: String, val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val centerY: Int get() = (top + bottom) / 2
    val height: Int get() = bottom - top
}

/** Tropas do ninho na ordem Brigão, Patrulheiro, Atirador. */
data class TropasNinho(
    val brigao: Long,
    val patrulheiro: Long,
    val atirador: Long,
    val totalInformado: Long?,
    /** Colunas (0 = Brigão, 1 = Patrulheiro, 2 = Atirador) que o OCR não leu e foram deduzidas. */
    val inferidas: List<Int> = emptyList()
) {
    val soma: Long get() = brigao + patrulheiro + atirador

    /** true se a soma lida bate com o "Tropa Total" (tolerância pelo arredondamento do "k"/"M"). */
    val consistente: Boolean
        get() {
            val total = totalInformado ?: return true
            val tolerancia = maxOf(300L, total / 200) // 0,5%
            return abs(total - soma) <= tolerancia
        }
}

object Calculadora {

    /**
     * Regra: Brigão vence Patrulheiro, Patrulheiro vence Atirador, Atirador vence Brigão.
     * Para cada tropa do ninho, envia-se a mesma % da tropa que a vence.
     * Retorna [Brigão, Patrulheiro, Atirador] em % inteiros que somam 100.
     */
    fun proporcaoEnvio(t: TropasNinho): IntArray {
        val total = t.soma
        require(total > 0) { "Ninho sem tropas" }
        val envio = doubleArrayOf(
            t.patrulheiro * 100.0 / total, // Brigão enviado contra Patrulheiro do ninho
            t.atirador * 100.0 / total,    // Patrulheiro enviado contra Atirador do ninho
            t.brigao * 100.0 / total       // Atirador enviado contra Brigão do ninho
        )
        return arredondarPara100(envio)
    }

    fun formatar(p: IntArray): String = "${p[0]} ${p[1]} ${p[2]}"

    /** Método do maior resto: arredonda para baixo e distribui o que falta para os maiores restos. */
    fun arredondarPara100(v: DoubleArray): IntArray {
        val base = IntArray(v.size) { floor(v[it]).toInt() }
        var falta = 100 - base.sum()
        val ordem = v.indices.sortedByDescending { v[it] - floor(v[it]) }
        var i = 0
        while (falta > 0) {
            base[ordem[i % ordem.size]]++
            falta--; i++
        }
        return base
    }

    // ---------------- Leitura do texto do OCR ----------------

    private fun normalizar(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
            .lowercase()

    /** Corrige confusões comuns do OCR em números (O→0, l/I→1, S→5...). */
    fun limparNumero(s: String): String {
        val t = s.trim().trimEnd(':', ';', '|')
        if (t.isEmpty()) return t
        val sufixo = t.last().takeIf { it in "kKmMbB" }
        val corpo = if (sufixo != null) t.dropLast(1) else t
        val corrigido = corpo.map {
            when (it) {
                'O', 'o', 'D', 'Q' -> '0'
                'l', 'I', '|', 'i' -> '1'
                'S', 's' -> '5'
                'B' -> '8'
                else -> it
            }
        }.joinToString("")
        return corrigido + (sufixo?.toString() ?: "")
    }

    private val regexNumero = Regex("^[0-9][0-9.,]*[kKmMbB]?$")

    /** Converte "150.0k", "1.2M", "680,000", "0" em número. Retorna null se não for número. */
    fun lerNumero(bruto: String): Long? {
        val s = limparNumero(bruto)
        if (!regexNumero.matches(s)) return null
        val mult = when (s.last()) {
            'k', 'K' -> 1_000L
            'm', 'M' -> 1_000_000L
            'b', 'B' -> 1_000_000_000L
            else -> 1L
        }
        return if (mult == 1L) {
            // Sem sufixo: vírgula/ponto são separadores de milhar
            s.replace(",", "").replace(".", "").toLongOrNull()
        } else {
            var corpo = s.dropLast(1).replace(",", ".")
            // O jogo sempre mostra uma casa decimal ("450.0k"). Se o OCR perdeu o ponto
            // ("4500k"), 4 ou mais dígitos antes do sufixo não fazem sentido: recoloca o ponto.
            if (!corpo.contains('.') && corpo.length >= 4) corpo = corpo.dropLast(1) + "." + corpo.last()
            val d = corpo.toDoubleOrNull() ?: return null
            Math.round(d * mult)
        }
    }

    /**
     * Encontra a linha "Quantidade de Tropa" e lê os três números logo abaixo,
     * da esquerda para a direita (Brigão, Patrulheiro, Atirador).
     * [tokens] devem ser palavras (elementos) do OCR; linhas inteiras também são aceitas.
     */
    fun extrair(tokens: List<Token>, larguraImagem: Int? = null): TropasNinho {
        val ancora = tokens.firstOrNull { normalizar(it.text).contains("quantidade") }
            ?: throw IllegalStateException("Não achei \"Quantidade de Tropa\" no print")
        val alturaRef = maxOf(ancora.height, 10)

        // Quebra tokens com espaços (caso venham linhas inteiras) em pedaços
        val candidatos = tokens
            .filter { it.top >= ancora.centerY && it.top <= ancora.bottom + alturaRef * 6 }
            .flatMap { tk ->
                val partes = tk.text.trim().split(Regex("\\s+"))
                if (partes.size == 1) listOf(tk) else {
                    val larg = (tk.right - tk.left) / partes.size
                    partes.mapIndexed { i, p ->
                        Token(p, tk.left + i * larg, tk.top, tk.left + (i + 1) * larg, tk.bottom)
                    }
                }
            }
            .mapNotNull { tk -> lerNumero(tk.text)?.let { tk to it } }

        if (candidatos.isEmpty())
            throw IllegalStateException("Não achei números abaixo de \"Quantidade de Tropa\"")

        // Primeira fileira de números abaixo da âncora
        val primeiro = candidatos.minBy { it.first.top }.first
        val tol = maxOf(primeiro.height, alturaRef)
        val fileira = candidatos
            .filter { abs(it.first.centerY - primeiro.centerY) <= tol * 0.8 }
            .sortedBy { it.first.left }

        // Os ícones das tropas às vezes viram "O"/"D" no OCR e parecem números.
        val comDigito = fileira.filter { (tk, _) -> tk.text.any { it.isDigit() } }
        val total = extrairTotal(tokens)

        // Com a largura do print, a coluna de cada número é decidida pela posição
        // (a linha de resumo é dividida em terços). Só valem tokens com dígitos:
        // ícones lidos como "O"/"D" são ignorados e colunas vazias são deduzidas pelo total.
        if (larguraImagem != null && comDigito.isNotEmpty()) {
            val porColuna = comDigito
                .groupBy { (tk, _) -> (tk.left * 3 / larguraImagem).coerceIn(0, 2) }
                .mapValues { (_, lista) -> lista.maxBy { it.first.left } } // número fica à direita do ícone
            return deduzirFaltantes(porColuna.values.map { it.first.left to it.second }, larguraImagem, total)
        }

        // Sem largura (testes antigos): heurística pela quantidade de itens na fileira.
        val escolhidos = when {
            comDigito.size == 3 -> comDigito
            fileira.size == 6 -> listOf(fileira[1], fileira[3], fileira[5]) // ícone, número, ícone, número...
            fileira.size == 3 -> fileira
            else -> null
        }
        if (escolhidos != null) {
            val v = repararExcesso(escolhidos.map { it.second }, total)
            return TropasNinho(v[0], v[1], v[2], total)
        }

        throw IllegalStateException("Esperava 3 números na fileira, achei ${comDigito.size}: " +
                fileira.joinToString { it.first.text })
    }

    /**
     * A linha de resumo tem 3 colunas que dividem a largura do relatório em terços.
     * Os números lidos são encaixados na coluna pela posição; as colunas vazias recebem
     * o que falta para chegar ao "Tropa Total" (ou 0, se não houver total).
     */
    fun deduzirFaltantes(lidos: List<Pair<Int, Long>>, largura: Int, total: Long?): TropasNinho {
        val valores = arrayOfNulls<Long>(3)
        for ((x, v) in lidos) {
            val col = (x * 3 / largura).coerceIn(0, 2)
            if (valores[col] != null) throw IllegalStateException("Dois números na mesma coluna")
            valores[col] = v
        }
        // Repara números que perderam o ponto decimal antes de deduzir
        val presentes = (0..2).filter { valores[it] != null }
        val reparados = repararExcesso(presentes.map { valores[it]!! }, total)
        presentes.forEachIndexed { i, col -> valores[col] = reparados[i] }

        val faltam = (0..2).filter { valores[it] == null }
        val resto = if (total != null) total - reparados.sum() else 0L
        val tolerancia = if (total != null) maxOf(300L, total / 200) else 0L
        when {
            faltam.isEmpty() -> {}
            faltam.size == 1 -> {
                // Se ainda passar do total (total lido errado?), considera 0 e a soma
                // inconsistente faz o app pedir conferência em vez de travar.
                valores[faltam[0]] = maxOf(0L, resto)
            }
            kotlin.math.abs(resto) <= tolerancia -> faltam.forEach { valores[it] = 0L }
            resto < 0 -> faltam.forEach { valores[it] = 0L } // inconsistente: vai para conferência
            else -> throw IllegalStateException("Faltam ${faltam.size} números e não dá para deduzir")
        }
        return TropasNinho(valores[0]!!, valores[1]!!, valores[2]!!, total, faltam)
    }

    /** Lê o número de "Tropa Total: 680,000" (pode estar no mesmo token ou no seguinte). */
    fun extrairTotal(tokens: List<Token>): Long? {
        val idx = tokens.indexOfFirst { normalizar(it.text).contains("total") }
        if (idx < 0) return null
        val rotulo = tokens[idx]
        // Número no próprio token (ex.: "Total:680,000" ou "Total:9O0,000" com letra O no lugar do zero)
        val posTotal = normalizar(rotulo.text).indexOf("total")
        numeroDoTotal(rotulo.text.substring(posTotal + 5))?.let { return it }
        // Número à direita, na mesma altura
        return tokens
            .filter { it.left > rotulo.left && abs(it.centerY - rotulo.centerY) <= maxOf(rotulo.height, 10) }
            .sortedBy { it.left }
            .firstNotNullOfOrNull { numeroDoTotal(it.text) }
    }

    /** Extrai o número do total, corrigindo letras confundidas (O→0, l→1...). Ignora valores pequenos demais. */
    private fun numeroDoTotal(texto: String): Long? {
        val limpo = texto.trim().trimStart(':', ' ').replace(" ", "")
        val m = Regex("^[0-9OoDQlI|Ss][0-9OoDQlI|Ss.,]*").find(limpo) ?: return null
        val v = lerNumero(m.value) ?: return null
        return v.takeIf { it >= 1000 }
    }

    /**
     * Conserta um número que passa sozinho do Tropa Total por ter perdido o separador decimal
     * (ex.: 4.500.000 em vez de 450.000). Só divide por 10 quando isso faz a soma bater.
     */
    fun repararExcesso(valores: List<Long>, total: Long?): List<Long> {
        if (total == null || total <= 0) return valores
        val tol = maxOf(300L, total / 200)
        val atual = valores.sum()
        if (atual <= total + tol) return valores
        for (i in valores.indices) {
            if (valores[i] > total) {
                val tentativa = valores.toMutableList().also { it[i] = it[i] / 10 }
                if (tentativa.sum() <= total + tol) return tentativa
            }
        }
        return valores
    }
}
