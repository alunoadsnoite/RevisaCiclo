package br.com.revisaciclo

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import br.com.revisaciclo.ui.common.IdiomaApp
import br.com.revisaciclo.ui.common.formatarData
import br.com.revisaciclo.ui.common.localizarMensagem
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = android.app.Application::class)
class LocalizationTest {
    private fun resources(tag: String): android.content.res.Resources {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        return context.createConfigurationContext(config).resources
    }

    @Test fun englishLabelsAndDefaultProjectAreAvailable() {
        val texts = resources("en-US")
        assertEquals("Subjects", texts.getString(R.string.subjects))
        assertEquals("Home", texts.getString(R.string.home))
        assertEquals("My studies", texts.getString(R.string.default_project_name))
    }

    @Test fun spanishLabelsAndDefaultProjectAreAvailable() {
        for (tag in listOf("es-ES", "es-MX")) {
            val texts = resources(tag)
            assertEquals("Asignaturas", texts.getString(R.string.subjects))
            assertEquals("Inicio", texts.getString(R.string.home))
            assertEquals("Mis estudios", texts.getString(R.string.default_project_name))
            assertEquals("Próximo repaso: 22/10/2026 (ciclo 2)", texts.getString(R.string.next_review_cycle_format, "22/10/2026", 2))
        }
    }

    @Test fun spanishBackupMessagesAndReminderCountsAreLocalized() {
        val texts = resources("es-ES")
        assertEquals("Datos restaurados. Temas: 2; repasos: 3.", texts.localizarMensagem("Dados restaurados: 2 assuntos, 3 revisões."))
        assertEquals("No se pudo validar la copia de seguridad: Un tema no tiene título.", texts.localizarMensagem("O backup não pôde ser validado: Assunto sem título."))
        assertEquals("Tienes 1 repaso para hoy.", texts.getQuantityString(R.plurals.reviews_due_notification, 1, 1))
        assertEquals("Tienes 2 repasos para hoy.", texts.getQuantityString(R.plurals.reviews_due_notification, 2, 2))
    }

    @Test fun frenchLabelsMessagesAndReminderCountsAreLocalized() {
        for (tag in listOf("fr-FR", "fr-CA")) {
            val texts = resources(tag)
            assertEquals("Matières", texts.getString(R.string.subjects))
            assertEquals("Accueil", texts.getString(R.string.home))
            assertEquals("Mes études", texts.getString(R.string.default_project_name))
            assertEquals("Données restaurées. Sujets : 2 ; révisions : 3.", texts.localizarMensagem("Dados restaurados: 2 assuntos, 3 revisões."))
            assertEquals("Fichier CSV exporté.", texts.localizarMensagem("Arquivo CSV exportado."))
            assertEquals("Vous avez 2 révisions à faire aujourd’hui.", texts.getQuantityString(R.plurals.reviews_due_notification, 2, 2))
        }
    }

    @Config(sdk = [30])
    @Test fun chosenLanguageIsAppliedBeforeAndroid13() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val original = Locale.getDefault()
        try {
            assertEquals(IdiomaApp.SISTEMA, IdiomaApp.atual(context))
            IdiomaApp.definir(context, IdiomaApp.FRANCES)
            assertEquals(IdiomaApp.FRANCES, IdiomaApp.atual(context))
            assertEquals("Accueil", IdiomaApp.aplicar(context).getString(R.string.home))
            IdiomaApp.definir(context, IdiomaApp.SISTEMA)
            assertEquals(IdiomaApp.SISTEMA, IdiomaApp.atual(context))
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test fun portugueseAndUnsupportedLocaleKeepPortugueseFallback() {
        for (tag in listOf("pt-BR", "de-DE")) {
            val texts = resources(tag)
            assertEquals("Disciplinas", texts.getString(R.string.subjects))
            assertEquals("Início", texts.getString(R.string.home))
        }
    }

    @Test fun messagesPreserveCountsAndTranslateValidationDetails() {
        val texts = resources("en-US")
        assertEquals("Data restored. Topics: 2; reviews: 3.", texts.localizarMensagem("Dados restaurados: 2 assuntos, 3 revisões."))
        assertEquals("Backup validation failed: A topic has no title.", texts.localizarMensagem("O backup não pôde ser validado: Assunto sem título."))
        assertEquals("Intervals must be greater than zero.", texts.localizarMensagem("Os intervalos precisam ser maiores que zero."))
        assertEquals("Minhas anotações", texts.localizarMensagem("Minhas anotações"))
    }

    @Test fun notificationUsesSingularAndPlural() {
        val texts = resources("en-US")
        assertEquals("You have 1 review due today.", texts.getQuantityString(R.plurals.reviews_due_notification, 1, 1))
        assertEquals("You have 2 reviews due today.", texts.getQuantityString(R.plurals.reviews_due_notification, 2, 2))
    }

    @Test fun dateFormatFollowsTheSelectedLocale() {
        val day = LocalDate.of(2026, 10, 22)
        assertEquals("10/22/2026", formatarData(day, Locale.US))
        assertEquals("22/10/2026", formatarData(day, Locale.forLanguageTag("es-ES")))
        assertEquals("22/10/2026", formatarData(day, Locale.forLanguageTag("pt-BR")))
    }
    @Test fun spanishIncludesCurrentReviewFilterAndDonationMessages() {
        for (tag in listOf("es-ES", "es-MX")) {
            val texts = resources(tag)
            assertEquals("Solo pendientes de hoy", texts.getString(R.string.reviews_due_today_filter))
            assertEquals("No hay revisiones pendientes para hoy.", texts.getString(R.string.no_reviews_due_today))
            assertEquals("Apoya al desarrollador", texts.getString(R.string.support_developer))
            assertEquals("Copiar clave Pix", texts.getString(R.string.copy_pix))
        }
    }
}
