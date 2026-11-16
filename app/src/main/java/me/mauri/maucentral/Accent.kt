package me.mauri.maucentral

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** The A.R.T. accent, adapted from joint-launcher Accent.kt (0b9fff5), without its com.mau.remote broadcast. */
const val ORANGE = 0xFFE8650A.toInt() // the A.R.T. accent until someone picks another

/** What every screen paints with: this device's override, else the shared "accent" in the A.R.T. master overlay, else [ORANGE]. */
val Accent: Color get() = Color(AccentStore.current)

object AccentStore {
    /** Compose state, so a change repaints at once. */
    var current by mutableIntStateOf(ORANGE)
        private set

    private fun prefs(c: Context) = c.getSharedPreferences("accent", Context.MODE_PRIVATE)

    /** "#RRGGBB" → colour, anything else → null. */
    fun parse(hex: String?): Int? = hex?.trim()?.takeIf { Regex("#[0-9A-Fa-f]{6}").matches(it) }
        ?.let { (0xFF000000 or it.substring(1).toLong(16)).toInt() }

    fun hex(c: Int) = String.format("#%06X", c and 0xFFFFFF)

    fun override(c: Context) = parse(prefs(c).getString("override", null))
    fun shared(c: Context) = parse(prefs(c).getString("shared", null))

    fun load(c: Context) { current = override(c) ?: shared(c) ?: ORANGE }

    /** null = "Follow shared". */
    fun setOverride(c: Context, color: Int?) { prefs(c).edit().putString("override", color?.let(::hex)).apply(); load(c) }

    private fun sharedFromMaster(c: Context, master: JSONObject) {
        prefs(c).edit().putString("shared", parse(master.optString("accent"))?.let(::hex)).apply()
        load(c)
    }

    /** True when this build has the master address and an HA token (both from local.properties, never in git). */
    val canReachMaster get() = BuildConfig.OVERLAY_MASTER.isNotEmpty() && BuildConfig.OVERLAY_TOKEN.isNotEmpty()

    /** Reads the shared accent; blocking, call off the main thread. Keeps the last known value when the master can't be reached. */
    fun refresh(c: Context) { if (canReachMaster) runCatching { sharedFromMaster(c, JSONObject(http("GET"))) } }

    /** "All devices": PUT replaces the whole master, so read it, change only "accent", and send the rest back as it was. Blocking. */
    fun writeShared(c: Context, color: Int) {
        check(canReachMaster) { "this build has no master address or token" }
        val m = JSONObject(http("GET")).put("accent", hex(color))
        http("PUT", m.toString())
        sharedFromMaster(c, m)
    }

    private fun http(method: String, body: String? = null): String {
        val con = URL(BuildConfig.OVERLAY_MASTER).openConnection() as HttpURLConnection
        try {
            con.requestMethod = method
            con.connectTimeout = 3000; con.readTimeout = 5000
            con.setRequestProperty("Authorization", "Bearer ${BuildConfig.OVERLAY_TOKEN}")
            if (body != null) {
                val bytes = body.toByteArray()
                con.doOutput = true
                con.setRequestProperty("Content-Type", "application/json")
                con.setFixedLengthStreamingMode(bytes.size)
                con.outputStream.use { it.write(bytes) }
            }
            if (con.responseCode !in 200..299) error("master answered ${con.responseCode}")
            return con.inputStream.bufferedReader().use { it.readText() }
        } finally { con.disconnect() }
    }

    /** Swatches for the picker; the first is the default (same list as Joint Launcher). */
    val SWATCHES = listOf(0xFFE8650A, 0xFFE53935, 0xFFD81B60, 0xFF8E24AA, 0xFF5E35B1, 0xFF1E88E5, 0xFF039BE5, 0xFF00ACC1,
        0xFF00897B, 0xFF43A047, 0xFF7CB342, 0xFFFDD835, 0xFFFFB300, 0xFF6D4C41, 0xFF757575).map { it.toInt() }
}
