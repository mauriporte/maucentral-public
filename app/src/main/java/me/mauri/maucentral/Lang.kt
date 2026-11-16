package me.mauri.maucentral

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** English / Spanish, like the launchers: pref "lang" = auto | en | es; auto follows the device language. */
object Lang {
    var choice by mutableStateOf("auto") // Compose state, so a change re-translates the screen at once
        private set

    val es get() = when (choice) { "es" -> true; "en" -> false; else -> Locale.getDefault().language == "es" }

    fun load(c: Context) { choice = c.getSharedPreferences("lang", 0).getString("lang", "auto") ?: "auto" }
    fun set(c: Context, v: String) { c.getSharedPreferences("lang", 0).edit().putString("lang", v).apply(); choice = v }
}

fun tr(en: String, es: String) = if (Lang.es) es else en

/** The built-in tiles' texts in Spanish; anything the user typed is shown as typed. */
private val DEFAULT_ES = mapOf(
    "Read books" to "Leer libros",
    "Find documents" to "Buscar documentos",
    "Check my pictures" to "Ver mis fotos",
    "App: Paperless Books. Books are the documents tagged \"Libros\". Set your Paperless addresses in ⓘ → Edit."
        to "App: Paperless Books. Los libros son los documentos con la etiqueta \"Libros\". Pon tus direcciones de Paperless en ⓘ → Editar.",
    "App: Paperless Mobile. Same Paperless server as the books." to "App: Paperless Mobile. El mismo servidor Paperless que los libros.",
    "App: Immich." to "App: Immich.",
)

fun tx(s: String) = if (Lang.es) DEFAULT_ES[s] ?: SEED_ES[s] ?: s else s
