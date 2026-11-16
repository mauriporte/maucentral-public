package me.mauri.maucentral

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject

/** One task on the home screen. Everything except [label] may be blank. */
data class Tile(
    val label: String,
    val icon: String = "app",   // a key of Icons in MainActivity.kt
    val apps: List<String> = emptyList(), // actions: app packages or http(s) addresses; one = opens it, several = a chooser
    val url: String = "",       // opened when the (single) app is missing
    val tech: String = "",
    val server: String = "",    // host name + IP:port
    val web: String = "",       // address at home
    val remote: String = "",    // address away from home
    val notes: String = "",
    val color: String = "",     // icon colour, "#RRGGBB"; blank = A.R.T. orange
)

private val FIELDS = listOf("label", "icon", "url", "tech", "server", "web", "remote", "notes", "color")

private fun Tile.values() = listOf(label, icon, url, tech, server, web, remote, notes, color)

fun toJson(tiles: List<Tile>): String = JSONArray(tiles.map { t ->
    JSONObject().apply { FIELDS.zip(t.values()).forEach { (k, v) -> put(k, v) }; put("apps", JSONArray(t.apps)) }
}).toString(2)

fun fromJson(json: String): List<Tile> {
    val a = JSONArray(json)
    return (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        val v = FIELDS.map { o.optString(it, "") }
        // "apps" array; tiles saved by older versions have a single "pkg"
        val apps = o.optJSONArray("apps")?.let { a -> (0 until a.length()).map { a.getString(it) } }
            ?: listOfNotNull(o.optString("pkg", "").ifBlank { null })
        Tile(v[0], v[1].ifBlank { "app" }, apps, v[2], v[3], v[4], v[5], v[6], v[7], v[8])
    }
}

// Example addresses: replace them in ⓘ → Edit with your own servers.
private const val PAPERLESS_TECH = "Paperless-ngx"
private const val PAPERLESS_SERVER = "paperless.local:8000"
private const val PAPERLESS_WEB = "http://paperless.local:8000"
private const val PAPERLESS_REMOTE = "https://paperless.example.com"

val DEFAULT_TILES = listOf(
    Tile("Read books", "book", apps = listOf("me.mauri.paperlessbooks"),
        tech = PAPERLESS_TECH, server = PAPERLESS_SERVER, web = PAPERLESS_WEB, remote = PAPERLESS_REMOTE,
        notes = "App: Paperless Books. Books are the documents tagged \"Libros\". Set your Paperless addresses in ⓘ → Edit."),
    Tile("Find documents", "document", apps = listOf("de.astubenbord.paperless_mobile"),
        tech = PAPERLESS_TECH, server = PAPERLESS_SERVER, web = PAPERLESS_WEB, remote = PAPERLESS_REMOTE,
        notes = "App: Paperless Mobile. Same Paperless server as the books."),
    Tile("Check my pictures", "camera", apps = listOf("app.alextran.immich"), url = "https://immich.example.com",
        tech = "Immich", server = "immich.local:2283", web = "http://immich.local:2283",
        remote = "https://immich.example.com", notes = "App: Immich."),
)

fun loadTiles(ctx: Context): List<Tile> = seedTiles(ctx,
    ctx.getSharedPreferences("tiles", 0).getString("json", null)?.let { runCatching { fromJson(it) }.getOrNull() } ?: DEFAULT_TILES)

fun saveTiles(ctx: Context, tiles: List<Tile>) =
    ctx.getSharedPreferences("tiles", 0).edit().putString("json", toJson(tiles)).apply()

fun isInstalled(ctx: Context, pkg: String) = pkg.isNotBlank() && ctx.packageManager.getLaunchIntentForPackage(pkg) != null

private fun Context.tryStart(i: Intent) = try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true } catch (_: ActivityNotFoundException) { false }

private fun Context.view(url: String) = tryStart(Intent(Intent.ACTION_VIEW, Uri.parse(url)))

fun isLink(action: String) = action.startsWith("http://") || action.startsWith("https://")

/** One action: a web address opens in the browser; an app opens, else [fallback] (a web address), else its Play Store page. */
fun openAction(ctx: Context, action: String, fallback: String = "") {
    if (isLink(action)) return openLink(ctx, action)
    val pkg = action
    val launch = pkg.takeIf { it.isNotBlank() }?.let { ctx.packageManager.getLaunchIntentForPackage(it) }
    if (launch != null && ctx.tryStart(launch)) return
    if (fallback.isNotBlank() && ctx.view(fallback)) {
        if (pkg.isNotBlank()) Toast.makeText(ctx, tr("App not installed, opening the web page", "App no instalada, abriendo la web"), Toast.LENGTH_SHORT).show()
        return
    }
    if (pkg.isNotBlank()) {
        // The author's own apps (me.mauri.*) are sideloaded, not on the Play Store.
        if (pkg.startsWith("me.mauri.")) { Toast.makeText(ctx, pkg + tr(" is not installed on this device", " no está instalada en este dispositivo"), Toast.LENGTH_LONG).show(); return }
        Toast.makeText(ctx, tr("App not installed, opening the Play Store", "App no instalada, abriendo Play Store"), Toast.LENGTH_SHORT).show()
        if (ctx.view("market://details?id=$pkg") || ctx.view("https://play.google.com/store/apps/details?id=$pkg")) return
    }
    Toast.makeText(ctx, tr("Nothing to open: add an app or web address to this tile", "Nada que abrir: añade una app o una web a este mosaico"), Toast.LENGTH_LONG).show()
}

fun openLink(ctx: Context, url: String) { if (!ctx.view(url)) Toast.makeText(ctx, tr("Can't open ", "No se puede abrir ") + url, Toast.LENGTH_SHORT).show() }
