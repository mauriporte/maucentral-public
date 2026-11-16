package me.mauri.maucentral

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.ColorFilter
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.GridCells
import androidx.glance.appwidget.lazy.LazyVerticalGrid
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Plus

/** Home-screen widget: the same tiles (order, icons, colours, language) plus "+" to add one. */
class TilesWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        Lang.load(context); AccentStore.load(context)
        val tiles = loadTiles(context)
        val icons = tiles.map { vectorBitmap(it.glyph(), it.tint().toArgb()) }
        val plus = vectorBitmap(PhosphorIcons.Regular.Plus, Accent.toArgb())
        provideContent { Content(context, tiles, icons, plus) }
    }

    companion object {
        /** Redraws every placed widget, e.g. after tiles, accent or language changed. */
        suspend fun refresh(c: Context) = TilesWidget().updateAll(c)
    }
}

class TilesWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = TilesWidget() }

/** Columns for a widget this wide: ~80 dp tiles, never 2 or 4, Glance allows at most 5. */
fun widgetColumns(widthDp: Float): Int {
    val n = (widthDp / 80f).toInt().coerceIn(1, 5)
    return if (n % 2 == 0) n - 1 else n
}

/** Like the Home Assistant widgets: no panel, tiles see-through inside with a thin outline in the icon colour, "+" as the last tile. */
@Composable
private fun Content(ctx: Context, tiles: List<Tile>, icons: List<Bitmap>, plus: Bitmap) {
    LazyVerticalGrid(GridCells.Fixed(widgetColumns(LocalSize.current.width.value)), GlanceModifier.fillMaxSize()) {
        itemsIndexed(tiles) { i, t -> WidgetTile(icons[i], tx(t.label), tileIntent(ctx, i, t), t.tint()) }
        item { WidgetTile(plus, tr("Add", "Añadir"), appIntent(ctx, "add"), Accent) }
    }
}

@Composable
private fun WidgetTile(icon: Bitmap, label: String, open: Intent, outline: Color) {
    Column(GlanceModifier.padding(3.dp)) {
        Column(GlanceModifier.fillMaxWidth().height(84.dp).background(ImageProvider(R.drawable.widget_tile_outline), colorFilter = ColorFilter.tint(ColorProvider(outline))) // outline = the icon colour
            .padding(vertical = 8.dp, horizontal = 4.dp).clickable(actionStartActivity(open)),
            horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(icon), null, GlanceModifier.size(30.dp))
            Spacer(GlanceModifier.height(4.dp))
            Text(label, maxLines = 2, style = TextStyle(color = ColorProvider(Color.White), fontSize = 12.sp,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center))
        }
    }
}

/** MauCentral itself, told what the widget asked for: maucentral://add or maucentral://tile/<index>. */
private fun appIntent(ctx: Context, what: String) =
    Intent(Intent.ACTION_VIEW, Uri.parse("maucentral://$what")).setComponent(ComponentName(ctx, MainActivity::class.java))

/** One installed app or web address opens straight from the widget; anything else (several, missing) goes through the app. */
private fun tileIntent(ctx: Context, i: Int, t: Tile): Intent {
    val a = t.apps.singleOrNull() ?: return appIntent(ctx, "tile/$i")
    if (isLink(a)) return Intent(Intent.ACTION_VIEW, Uri.parse(a))
    return ctx.packageManager.getLaunchIntentForPackage(a) ?: appIntent(ctx, "tile/$i")
}

/** Draws a (Phosphor) ImageVector into a bitmap, since widgets can't show Compose vectors. */
fun vectorBitmap(iv: ImageVector, color: Int, px: Int = 96): Bitmap {
    val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.scale(px / iv.viewportWidth, px / iv.viewportHeight)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
    fun draw(g: VectorGroup) {
        for (i in 0 until g.size) when (val n = g[i]) {
            is VectorPath -> canvas.drawPath(n.pathData.toPath().also { it.fillType = n.pathFillType }.asAndroidPath(), paint)
            is VectorGroup -> draw(n) // Phosphor groups carry no transforms
        }
    }
    draw(iv.root)
    return bmp
}
