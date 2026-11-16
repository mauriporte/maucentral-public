package me.mauri.maucentral

import android.content.pm.ApplicationInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoTilesTest {
    private val none = ApplicationInfo.CATEGORY_UNDEFINED

    @Test fun createsTileForKnownApps() {
        val (out, tiles, apps) = autoTiles(emptyList(), mapOf("com.spotify.music" to none))
        val music = out.single { it.label == "Listen to music" }
        assertEquals(listOf("com.spotify.music"), music.apps)
        assertTrue(tiles >= 1); assertTrue(apps >= 1)
    }

    @Test fun joinsNewAppsToExistingTileWithoutTouchingTheRest() {
        val mine = Tile("Listen to music", "music", listOf("com.spotify.music"), notes = "mine")
        val (out, _, _) = autoTiles(listOf(mine), mapOf("com.spotify.music" to none, "com.example.player" to ApplicationInfo.CATEGORY_AUDIO))
        assertEquals(mine.copy(apps = listOf("com.spotify.music", "com.example.player")), out.first())
    }

    @Test fun appAlreadyInSomeTileIsNotAddedAgain() {
        val mine = Tile("Party", "music", listOf("com.spotify.music"))
        val (out, _, _) = autoTiles(listOf(mine), mapOf("com.spotify.music" to none))
        assertTrue(out.none { it.label == "Listen to music" && "com.spotify.music" in it.apps })
    }

    @Test fun deletedTilesStayDeleted() {
        val (out, _, _) = autoTiles(emptyList(), mapOf("com.spotify.music" to none), hidden = setOf("Listen to music"))
        assertTrue(out.none { it.label == "Listen to music" })
    }

    @Test fun runningTwiceAddsNothing() {
        val first = autoTiles(emptyList(), mapOf("com.spotify.music" to none, "org.jellyfin.mobile" to none)).first
        val (again, tiles, apps) = autoTiles(first, mapOf("com.spotify.music" to none, "org.jellyfin.mobile" to none))
        assertEquals(first, again); assertEquals(0, tiles); assertEquals(0, apps)
    }
}
