package br.com.revisaciclo.domain.backup

/**
 * Exportação em CSV para planilhas. É somente saída: não substitui o backup
 * `.revisaciclo` e não inclui preferências, cores nem datas de criação.
 *
 * Uma linha por revisão, com o projeto, a disciplina e o assunto repetidos.
 * Projetos, disciplinas e assuntos sem itens filhos também geram uma linha.
 * Separador `;`, UTF-8 com BOM (para o Excel reconhecer os acentos) e
 * cabeçalhos estáveis em inglês, iguais em qualquer idioma do aplicativo.
 */
object ExportadorCsv {

    const val MIME = "text/csv"

    private const val SEPARADOR = ";"
    private const val FIM_DE_LINHA = "\r\n"
    private const val BOM = "\uFEFF"

    val COLUNAS = listOf(
        "project", "project_archived", "discipline", "topic", "description", "study_date",
        "topic_status", "topic_cycle", "next_review", "review_scheduled_for",
        "review_completed_on", "review_status", "review_interval_days", "review_cycle",
        "review_rating",
    )

    fun exportar(dados: BackupDados): String {
        val disciplinas = dados.disciplinas.groupBy { it.projetoId }
        val assuntos = dados.assuntos.groupBy { it.disciplinaId }
        val revisoes = dados.revisoes.groupBy { it.assuntoId }
        val saida = StringBuilder(BOM)

        fun linha(valores: List<Any?>) {
            val completa = valores + List(COLUNAS.size - valores.size) { null }
            completa.joinTo(saida, SEPARADOR) { celula(it) }
            saida.append(FIM_DE_LINHA)
        }

        linha(COLUNAS)
        for (projeto in dados.projetos) {
            val doProjeto = listOf<Any?>(projeto.nome, projeto.arquivado)
            val filhas = disciplinas[projeto.id].orEmpty()
            if (filhas.isEmpty()) linha(doProjeto)
            for (disciplina in filhas) {
                val daDisciplina = doProjeto + disciplina.nome
                val topicos = assuntos[disciplina.id].orEmpty()
                if (topicos.isEmpty()) linha(daDisciplina)
                for (assunto in topicos) {
                    val doAssunto = daDisciplina + listOf(
                        assunto.titulo, assunto.descricao, assunto.dataEstudo,
                        assunto.estadoRevisao.name, assunto.indiceCiclo, assunto.proximaRevisao,
                    )
                    val historico = revisoes[assunto.id].orEmpty()
                    if (historico.isEmpty()) linha(doAssunto)
                    for (revisao in historico.sortedBy { it.agendadaPara }) {
                        linha(
                            doAssunto + listOf(
                                revisao.agendadaPara, revisao.concluidaEm, revisao.status.name,
                                revisao.intervaloDias, revisao.indiceCiclo, revisao.avaliacao?.name,
                            ),
                        )
                    }
                }
            }
        }
        return saida.toString()
    }

    fun exportarBytes(dados: BackupDados): ByteArray = exportar(dados).toByteArray(Charsets.UTF_8)

    private fun celula(valor: Any?): String {
        var texto = valor?.toString().orEmpty()
        // Impede que a planilha interprete um texto digitado como fórmula.
        if (valor is String && texto.isNotEmpty() && texto[0] in "=+-@\t\r") texto = "'$texto"
        val precisaDeAspas = texto.any { it == ';' || it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (precisaDeAspas) "\"" + texto.replace("\"", "\"\"") + "\"" else texto
    }
}
