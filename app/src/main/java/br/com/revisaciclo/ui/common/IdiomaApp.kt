package br.com.revisaciclo.ui.common

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.annotation.StringRes
import br.com.revisaciclo.R
import java.util.Locale

/**
 * Idioma escolhido nas configurações do aplicativo. [SISTEMA] segue o aparelho
 * (com português como reserva) e é o padrão.
 *
 * No Android 13+ a escolha é guardada pelo próprio sistema ([LocaleManager]),
 * a mesma das configurações de idioma do app. Nas versões anteriores fica em
 * SharedPreferences e é aplicada ao contexto.
 */
enum class IdiomaApp(val tag: String, @param:StringRes val rotulo: Int) {
    SISTEMA("", R.string.language_system),
    PORTUGUES("pt-BR", R.string.language_portuguese),
    INGLES("en", R.string.language_english),
    ESPANHOL("es", R.string.language_spanish),
    FRANCES("fr", R.string.language_french),
    ;

    companion object {
        private const val ARQUIVO = "idioma"
        private const val CHAVE = "tag"

        private fun deTag(tag: String?): IdiomaApp {
            if (tag.isNullOrEmpty()) return SISTEMA
            val lingua = Locale.forLanguageTag(tag).language
            return entries.firstOrNull { it != SISTEMA && Locale.forLanguageTag(it.tag).language == lingua }
                ?: SISTEMA
        }

        fun atual(context: Context): IdiomaApp =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
                deTag(if (locales.isEmpty) null else locales[0].toLanguageTag())
            } else {
                deTag(context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE).getString(CHAVE, null))
            }

        fun definir(context: Context, idioma: IdiomaApp) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // O sistema recria a Activity sozinho.
                context.getSystemService(LocaleManager::class.java).applicationLocales =
                    LocaleList.forLanguageTags(idioma.tag)
            } else {
                context.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)
                    .edit().putString(CHAVE, idioma.tag).apply()
                context.activity()?.recreate()
            }
        }

        /** Contexto com o idioma escolhido; no Android 13+ o sistema já faz isso. */
        fun aplicar(base: Context): Context {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
            val idioma = atual(base)
            if (idioma == SISTEMA) {
                Locale.setDefault(Resources.getSystem().configuration.locales[0])
                return base
            }
            val locale = Locale.forLanguageTag(idioma.tag)
            Locale.setDefault(locale)
            val configuracao = Configuration(base.resources.configuration)
            configuracao.setLocales(LocaleList(locale))
            return base.createConfigurationContext(configuracao)
        }

        private tailrec fun Context.activity(): Activity? = when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.activity()
            else -> null
        }
    }
}
