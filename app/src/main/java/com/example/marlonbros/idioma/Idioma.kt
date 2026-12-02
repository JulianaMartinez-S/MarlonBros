package com.example.marlonbros.idioma

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object Idioma {

    const val ESPANOL = "es"
    const val INGLES = "en"

    fun actual(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        val code = if (locales.isEmpty) null else locales[0]?.language
        return if (code == INGLES) INGLES else ESPANOL
    }

    fun aplicar(codigo: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(codigo))
    }

    fun alternar() {
        aplicar(if (actual() == ESPANOL) INGLES else ESPANOL)
    }
}
