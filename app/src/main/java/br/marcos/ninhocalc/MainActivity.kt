package br.marcos.ninhocalc

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * Sem tela própria: recebe o print (Compartilhar ou seletor de imagem),
 * roda o OCR, calcula a proporção, copia "X Y Z" e fecha.
 */
class MainActivity : Activity() {

    private val pedidoImagem = 42
    private var textoOcr = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return

        val uri = imagemRecebida(intent)
        if (uri != null) {
            processar(uri)
        } else {
            // Aberto pelo ícone: pede para escolher o print
            val escolher = Intent(Intent.ACTION_GET_CONTENT).setType("image/*")
            startActivityForResult(Intent.createChooser(escolher, "Escolha o relatório de espionagem"), pedidoImagem)
        }
    }

    @Deprecated("API simples é suficiente aqui")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (requestCode == pedidoImagem && resultCode == RESULT_OK && uri != null) processar(uri) else finish()
    }

    private fun imagemRecebida(i: Intent): Uri? {
        if (i.action != Intent.ACTION_SEND) return null
        return if (Build.VERSION.SDK_INT >= 33) {
            i.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            i.getParcelableExtra(Intent.EXTRA_STREAM)
        }
    }

    private fun processar(uri: Uri) {
        val imagem = try {
            InputImage.fromFilePath(this, uri)
        } catch (e: Exception) {
            erro("Não consegui abrir a imagem: ${e.message}")
            return
        }

        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .process(imagem)
            .addOnSuccessListener { texto ->
                textoOcr = texto.text
                val tokens = texto.textBlocks.flatMap { b -> b.lines }.flatMap { linha ->
                    // Linha inteira (para achar os rótulos) + palavras (para os números)
                    val l = linha.boundingBox
                    val daLinha = if (l != null && linha.elements.size > 1) listOf(Token(linha.text, l.left, l.top, l.right, l.bottom)) else emptyList()
                    daLinha + linha.elements.mapNotNull { e ->
                        e.boundingBox?.let { r -> Token(e.text, r.left, r.top, r.right, r.bottom) }
                    }
                }
                calcular(tokens, imagem.width)
            }
            .addOnFailureListener { e -> erro("Falha no OCR: ${e.message}") }
    }

    private fun calcular(todos: List<Token>, largura: Int) {
        try {
            // Rótulos: procurar nas linhas inteiras e nas palavras; números: só palavras.
            val tropas = Calculadora.extrair(semDuplicatas(todos), largura)
            val resultado = Calculadora.formatar(Calculadora.proporcaoEnvio(tropas))
            val lido = "Ninho: Brigão ${fmt(tropas.brigao)}, Patrulheiro ${fmt(tropas.patrulheiro)}, " +
                    "Atirador ${fmt(tropas.atirador)}"

            val nomes = listOf("Brigão", "Patrulheiro", "Atirador")
            val nota = if (tropas.inferidas.isEmpty()) "" else
                "\n(${tropas.inferidas.joinToString { nomes[it] }} deduzido pelo total)"

            if (tropas.inferidas.isNotEmpty() && tropas.totalInformado == null) {
                AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Confira a leitura")
                    .setMessage("$lido\n\nNão consegui ler ${tropas.inferidas.joinToString { nomes[it] }} " +
                            "nem o Tropa Total; considerei 0. Resultado: $resultado")
                    .setPositiveButton("Copiar") { _, _ -> copiar(resultado); finish() }
                    .setNeutralButton("Copiar diagnóstico") { _, _ -> copiarDiagnostico(); finish() }
                    .setNegativeButton("Cancelar") { _, _ -> finish() }
                    .setOnCancelListener { finish() }
                    .show()
            } else if (tropas.consistente) {
                copiar(resultado)
                Toast.makeText(applicationContext, "Copiado: $resultado\n$lido$nota", Toast.LENGTH_LONG).show()
                finish()
            } else {
                AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Confira a leitura")
                    .setMessage("$lido\nSoma: ${fmt(tropas.soma)}\nTropa Total: ${fmt(tropas.totalInformado ?: 0)}\n\n" +
                            "A soma não bate com o total. Resultado: $resultado")
                    .setPositiveButton("Copiar mesmo assim") { _, _ -> copiar(resultado); finish() }
                    .setNeutralButton("Copiar diagnóstico") { _, _ -> copiarDiagnostico(); finish() }
                    .setNegativeButton("Cancelar") { _, _ -> finish() }
                    .setOnCancelListener { finish() }
                    .show()
            }
        } catch (e: Exception) {
            erro(e.message ?: "Erro desconhecido")
        }
    }

    /**
     * Linhas com várias palavras atrapalham a fileira de números (ex.: "150.0k 350.0k 0"
     * viria duplicado). Mantém a linha só se ela não tiver palavras separadas na lista.
     */
    private fun semDuplicatas(tokens: List<Token>): List<Token> {
        val palavras = tokens.filter { !it.text.trim().contains(' ') }
        val linhas = tokens.filter { it.text.trim().contains(' ') }
        return linhas.filter { Calculadora.lerNumero(it.text.split(' ').first()) == null } + palavras
    }

    private fun fmt(n: Long) = "%,d".format(n).replace(',', '.')

    private fun copiar(texto: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Proporção de tropas", texto))
    }

    /** Copia o texto lido pelo OCR, para enviar junto com o print quando algo der errado. */
    private fun copiarDiagnostico() {
        val versao = try { packageManager.getPackageInfo(packageName, 0).versionName } catch (e: Exception) { "?" }
        copiar("Ninho Calc $versao\n--- texto lido ---\n$textoOcr")
        Toast.makeText(applicationContext, "Diagnóstico copiado. Cole no chat junto com o print.", Toast.LENGTH_LONG).show()
    }

    private fun erro(msg: String) {
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Não deu para calcular")
            .setMessage(msg + "\n\nUse um print do relatório de espionagem do Ninho do Demônio, " +
                    "com a linha \"Quantidade de Tropa\" visível.")
            .setPositiveButton("OK") { _, _ -> finish() }
            .setNeutralButton("Copiar diagnóstico") { _, _ -> copiarDiagnostico(); finish() }
            .setOnCancelListener { finish() }
            .show()
    }
}
