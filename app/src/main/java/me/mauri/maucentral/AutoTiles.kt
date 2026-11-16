package me.mauri.maucentral

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo

/** Activities that also take apps Android files under a category, when no task list names them. */
private val BY_CATEGORY = mapOf(
    ApplicationInfo.CATEGORY_VIDEO to "Watch movies and series",
    ApplicationInfo.CATEGORY_AUDIO to "Listen to music",
    ApplicationInfo.CATEGORY_IMAGE to "Check my pictures",
    ApplicationInfo.CATEGORY_GAME to "Play a game",
    ApplicationInfo.CATEGORY_SOCIAL to "Social",
    ApplicationInfo.CATEGORY_MAPS to "Find a place",
)

/**
 * "Create tiles from my apps": every task tile (Seed.kt) this device has apps for, and every installed app joined to its
 * activity's tile, new or existing. Nothing is removed or reordered; labels in [hidden] (tiles the user deleted) are skipped.
 * [installed] = package to Android category. Returns the new list and how many tiles and apps were added.
 */
fun autoTiles(have: List<Tile>, installed: Map<String, Int>, hidden: Set<String> = emptySet()): Triple<List<Tile>, Int, Int> {
    val listed = TASK_TILES.flatMap { it.apps }.toSet()
    val inTiles = have.flatMap { it.apps }.toSet()
    val out = have.toMutableList()
    var newTiles = 0; var newApps = 0
    for (s in TASK_TILES) {
        if (s.label in hidden) continue
        val cat = BY_CATEGORY.entries.firstOrNull { it.value == s.label }?.key
        val wanted = s.apps.filter { isLink(it) || it in installed } +
            installed.filter { (p, c) -> cat != null && c == cat && p !in listed && p != "me.mauri.maucentral" }.keys.sorted()
        val i = out.indexOfFirst { it.label == s.label }
        if (i >= 0) {
            val add = wanted.filter { it !in out[i].apps && it !in inTiles }
            if (add.isNotEmpty()) { out[i] = out[i].copy(apps = out[i].apps + add); newApps += add.size }
        } else {
            val apps = wanted.filter { it !in inTiles }
            if (apps.isNotEmpty() || s.url.isNotBlank()) { out += s.copy(apps = apps); newTiles++; newApps += apps.size } // same rule as the seed
        }
    }
    return Triple(out, newTiles, newApps)
}

/** Apps with a launcher icon on this device, with the category Android gives them. */
fun installedApps(ctx: Context): Map<String, Int> =
    ctx.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        .associate { it.activityInfo.packageName to it.activityInfo.applicationInfo.category }

/** Tile labels the user deleted: "Create tiles from my apps" doesn't bring them back. */
fun hiddenTiles(ctx: Context): Set<String> = ctx.getSharedPreferences("tiles", 0).getStringSet("hidden", emptySet())!!

fun hideTile(ctx: Context, label: String) {
    val p = ctx.getSharedPreferences("tiles", 0)
    p.edit().putStringSet("hidden", hiddenTiles(ctx) + label).apply()
}
