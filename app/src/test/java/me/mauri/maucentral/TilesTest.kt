package me.mauri.maucentral

import org.junit.Assert.assertEquals
import org.junit.Test

class TilesTest {
    @Test fun jsonRoundTrip() = assertEquals(DEFAULT_TILES, fromJson(toJson(DEFAULT_TILES)))

    @Test fun oldSinglePkgBecomesOneApp() =
        assertEquals(listOf("app.alextran.immich"), fromJson("""[{"label":"Pics","pkg":"app.alextran.immich"}]""")[0].apps)

    @Test fun severalAppsRoundTrip() {
        val t = listOf(Tile("Watch movies", "movie", apps = listOf("org.jellyfin.mobile", "com.netflix.mediaclient", "https://example.org")))
        assertEquals(t, fromJson(toJson(t)))
    }

    @Test fun missingFieldsBecomeBlank() =
        assertEquals(listOf(Tile("Watch TV", "app")), fromJson("""[{"label":"Watch TV"}]"""))
}

class SeedTest {
    @Test fun labelsAreUniqueAndTranslated() {
        val labels = DEFAULT_TILES.map { it.label } + TASK_TILES.map { it.label }
        assertEquals(labels.size, labels.toSet().size)
        TASK_TILES.forEach { assert(!SEED_ES[it.label].isNullOrBlank()) { it.label } }
    }

    @Test fun everyActionIsAPackageOrAddress() = (TASK_TILES.flatMap { it.apps } + TASK_TILES.map { it.url }.filter { it.isNotEmpty() })
        .forEach { assert(isLink(it) || Regex("[A-Za-z]\\w*(\\.[A-Za-z_]\\w*)+").matches(it)) { it } }

    @Test fun iconsExist() = TASK_TILES.forEach { assert(it.icon in ICONS.keys) { it.icon } }

    @Test fun keepsUserTilesAddsOnlyMissingAndInstalled() {
        val mine = listOf(Tile("Chat", "chat", listOf("my.own")))
        val added = newTaskTiles(mine) { it == "org.jellyfin.mobile" || it == "my.own" }
        assert(added.none { it.label == "Chat" })
        assertEquals(listOf("org.jellyfin.mobile"), added.single { it.label == "Watch movies and series" }.apps)
        assertEquals("https://www.youtube.com", added.single { it.label == "Watch YouTube" }.url) // app missing, web stays
        assert(added.none { it.label == "Dating" }) // nothing installed
    }
}

class ColumnsTest {
    @Test fun uprightIsThreeOrFive() {
        assertEquals(3, columns(411, landscape = false, phone = true))
        assertEquals(5, columns(800, landscape = false, phone = false))
    }

    @Test fun landscapeFillsAndStaysOdd() {
        assertEquals(5, columns(915, landscape = true, phone = true))   // 6 fit -> 5
        assertEquals(7, columns(1280, landscape = true, phone = false)) // 8 fit -> 7
        assertEquals(3, columns(400, landscape = true, phone = true))
    }
}

class AccentTest {
    @Test fun parsesOnlyRrggbb() {
        assertEquals(0xFF1E88E5.toInt(), AccentStore.parse(" #1e88e5 "))
        assertEquals(null, AccentStore.parse("#FFF"))
        assertEquals(null, AccentStore.parse(""))
        assertEquals("#E8650A", AccentStore.hex(ORANGE))
    }
}

class WidgetColumnsTest {
    @Test fun neverEvenAtMostFive() {
        assertEquals(1, widgetColumns(100f))
        assertEquals(3, widgetColumns(250f))   // 3 fit
        assertEquals(3, widgetColumns(330f))   // 4 fit -> 3
        assertEquals(5, widgetColumns(420f))
        assertEquals(5, widgetColumns(900f))   // Glance max
    }
}
