package br.com.revisaciclo.domain.backup

import br.com.revisaciclo.domain.model.Assunto
import br.com.revisaciclo.domain.model.Disciplina
import br.com.revisaciclo.domain.model.EstadoRevisao
import br.com.revisaciclo.domain.model.Preferencias
import br.com.revisaciclo.domain.model.ProjetoEstudo
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ExportadorCsvTest {

    private val dados = BackupDados(
        projetos = listOf(ProjetoEstudo(id = 1L, nome = "Concurso; 2027", cor = 1, criadoEm = 1L, arquivado = false)),
        disciplinas = listOf(Disciplina(id = 2L, projetoId = 1L, nome = "Português", cor = 2, criadaEm = 2L)),
        assuntos = listOf(
            Assunto(
                id = 3L,
                disciplinaId = 2L,
                titulo = "=1+1",
                descricao = "diz \"oi\"",
                dataEstudo = LocalDate.of(2026, 1, 1),
                estadoRevisao = EstadoRevisao.EM_DIA,
                indiceCiclo = 1,
                proximaRevisao = LocalDate.of(2026, 1, 3),
            ),
        ),
        revisoes = emptyList(),
        preferencias = Preferencias(),
    )

    @Test
    fun `csv tem bom cabecalho e escapa texto`() {
        val linhas = ExportadorCsv.exportar(dados).removePrefix("\uFEFF").split("\r\n")
        assertEquals(ExportadorCsv.COLUNAS.joinToString(";"), linhas[0])
        assertEquals(
            "\"Concurso; 2027\";false;Português;'=1+1;\"diz \"\"oi\"\"\";2026-01-01;EM_DIA;1;2026-01-03;;;;;;",
            linhas[1],
        )
        assertEquals(3, linhas.size)
    }

    @Test
    fun `base vazia gera so o cabecalho`() {
        val vazio = BackupDados(emptyList(), emptyList(), emptyList(), emptyList(), Preferencias())
        assertEquals(2, ExportadorCsv.exportar(vazio).split("\r\n").size)
    }
}
