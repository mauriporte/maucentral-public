package me.mauri.maucentral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.CircleShape
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// The A.R.T. dashboard look, as in Paperless Books' Theme.kt (from joint-launcher Dashboard.kt); Accent is in Accent.kt.
val Ink = Color(0xFF050505)
val Muted = Color(0xFF8A8A8E)
val Glass = Color(0x8C3A3A3E)
val Ring = Color(0x1AFFFFFF)

@Composable
fun dark() = darkColorScheme(
    primary = Accent, onPrimary = Ink, secondary = Accent,
    background = Ink, onBackground = Color.White,
    surface = Color(0xFF1C1C1E), onSurface = Color.White,
    surfaceVariant = Glass, onSurfaceVariant = Muted,
    secondaryContainer = Accent.copy(alpha = 0.33f), onSecondaryContainer = Color.White,
    outline = Color(0x33FFFFFF), outlineVariant = Ring,
)

fun Modifier.tile(radius: Dp = 20.dp) = RoundedCornerShape(radius).let { s -> clip(s).background(Glass, s).border(1.5.dp, Ring, s) }

/** Phosphor line icons a tile can use, by the name stored in its JSON. */
val ICONS: Map<String, ImageVector> = linkedMapOf(
    "book" to PhosphorIcons.Regular.BookOpen,
    "books" to PhosphorIcons.Regular.Books,
    "document" to PhosphorIcons.Regular.FileText,
    "folder" to PhosphorIcons.Regular.Folder,
    "camera" to PhosphorIcons.Regular.Camera,
    "images" to PhosphorIcons.Regular.Images,
    "movie" to PhosphorIcons.Regular.FilmSlate,
    "video" to PhosphorIcons.Regular.Video,
    "tv" to PhosphorIcons.Regular.Television,
    "music" to PhosphorIcons.Regular.MusicNotes,
    "headphones" to PhosphorIcons.Regular.Headphones,
    "microphone" to PhosphorIcons.Regular.Microphone,
    "home" to PhosphorIcons.Regular.House,
    "lightbulb" to PhosphorIcons.Regular.Lightbulb,
    "sun" to PhosphorIcons.Regular.Sun,
    "plant" to PhosphorIcons.Regular.Plant,
    "mail" to PhosphorIcons.Regular.Envelope,
    "chat" to PhosphorIcons.Regular.ChatCircle,
    "phone" to PhosphorIcons.Regular.Phone,
    "cloud" to PhosphorIcons.Regular.Cloud,
    "download" to PhosphorIcons.Regular.DownloadSimple,
    "database" to PhosphorIcons.Regular.Database,
    "server" to PhosphorIcons.Regular.HardDrives,
    "wifi" to PhosphorIcons.Regular.WifiHigh,
    "monitor" to PhosphorIcons.Regular.Monitor,
    "terminal" to PhosphorIcons.Regular.Terminal,
    "robot" to PhosphorIcons.Regular.Robot,
    "cpu" to PhosphorIcons.Regular.Cpu,
    "gear" to PhosphorIcons.Regular.Gear,
    "wrench" to PhosphorIcons.Regular.Wrench,
    "shield" to PhosphorIcons.Regular.ShieldCheck,
    "lock" to PhosphorIcons.Regular.Lock,
    "chart" to PhosphorIcons.Regular.ChartBar,
    "bank" to PhosphorIcons.Regular.Bank,
    "cart" to PhosphorIcons.Regular.ShoppingCart,
    "package" to PhosphorIcons.Regular.Package,
    "calendar" to PhosphorIcons.Regular.Calendar,
    "news" to PhosphorIcons.Regular.Newspaper,
    "globe" to PhosphorIcons.Regular.Globe,
    "airplane" to PhosphorIcons.Regular.Airplane,
    "car" to PhosphorIcons.Regular.Car,
    "food" to PhosphorIcons.Regular.ForkKnife,
    "gym" to PhosphorIcons.Regular.Barbell,
    "heart" to PhosphorIcons.Regular.Heart,
    "pet" to PhosphorIcons.Regular.PawPrint,
    "star" to PhosphorIcons.Regular.Star,
    "user" to PhosphorIcons.Regular.User,
    "users" to PhosphorIcons.Regular.Users,
    "game" to PhosphorIcons.Regular.GameController,
    "briefcase" to PhosphorIcons.Regular.Briefcase,
    "app" to PhosphorIcons.Regular.SquaresFour,
)

/** Icon colours to pick from; "" follows the A.R.T. accent. */
val COLORS = listOf("", "#FF5A5F", "#F2C94C", "#6FCF97", "#2DD4BF", "#56CCF2", "#5B8DEF", "#A78BFA", "#F472B6", "#FFFFFF", "#A0A0A5")

fun Tile.tint(): Color = runCatching { Color(android.graphics.Color.parseColor(color)) }.getOrDefault(Accent)
fun Tile.glyph(): ImageVector = ICONS[icon] ?: PhosphorIcons.Regular.SquaresFour

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        AccentStore.load(this)
        Lang.load(this)
        fromWidget(intent)
        setContent { MaterialTheme(colorScheme = dark()) { Surface(color = Ink) { Home() } } }
    }

    override fun onNewIntent(intent: android.content.Intent) { super.onNewIntent(intent); fromWidget(intent) }

    /** The widget opens us with maucentral://add or maucentral://tile/<index>. */
    private fun fromWidget(i: android.content.Intent?) {
        val u = i?.data?.takeIf { it.scheme == "maucentral" } ?: return
        when (u.host) {
            "add" -> WidgetAsk.add = true
            "tile" -> WidgetAsk.tile = u.lastPathSegment?.toIntOrNull()
        }
    }

    override fun onStop() {
        super.onStop()
        kotlinx.coroutines.MainScope().launch { TilesWidget.refresh(applicationContext) } // tiles, accent or language may have changed
    }

    override fun onResume() {
        super.onResume()
        Thread { AccentStore.refresh(applicationContext) }.start() // the shared accent may have changed on another device
    }
}

/** What the widget asked for, picked up by Home. */
object WidgetAsk {
    var add by mutableStateOf(false)
    var tile by mutableStateOf<Int?>(null)
}

@Composable
fun Home() {
    val ctx = LocalContext.current
    val tiles = remember { mutableStateListOf<Tile>().apply { addAll(loadTiles(ctx)) } }
    var info by remember { mutableStateOf<Int?>(null) }
    var edit by remember { mutableStateOf<Int?>(null) } // -1 = new tile
    var settings by remember { mutableStateOf(false) }
    var choose by remember { mutableStateOf<Int?>(null) } // tile whose actions are on offer
    fun save() = saveTiles(ctx, tiles)
    LaunchedEffect(WidgetAsk.add) { if (WidgetAsk.add) { edit = -1; WidgetAsk.add = false } }
    LaunchedEffect(WidgetAsk.tile) {
        val i = WidgetAsk.tile ?: return@LaunchedEffect
        WidgetAsk.tile = null
        val t = tiles.getOrNull(i) ?: return@LaunchedEffect
        if (t.apps.size > 1) choose = i else openAction(ctx, t.apps.firstOrNull() ?: "", t.url)
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("What do you want to do?", "¿Qué quieres hacer?"), fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = { settings = true }) { Icon(PhosphorIcons.Regular.GearSix, tr("Settings", "Ajustes"), tint = Muted, modifier = Modifier.size(26.dp)) }
            IconButton(onClick = { edit = -1 }) { Icon(PhosphorIcons.Regular.Plus, tr("Add a tile", "Añadir un mosaico"), tint = Accent, modifier = Modifier.size(28.dp)) }
        }
        Spacer(Modifier.height(12.dp))
        val grid = rememberLazyGridState()
        var dragged by remember { mutableStateOf<Int?>(null) }
        var drag by remember { mutableStateOf(Offset.Zero) }
        fun itemAt(p: Offset) = grid.layoutInfo.visibleItemsInfo.firstOrNull {
            p.x >= it.offset.x && p.x < it.offset.x + it.size.width && p.y >= it.offset.y && p.y < it.offset.y + it.size.height }
        // Long-press a tile, then drag it: it swaps places with whatever tile its centre passes over.
        val cfg = LocalConfiguration.current
        val phone = cfg.smallestScreenWidthDp < 600
        LazyVerticalGrid(GridCells.Fixed(columns(cfg.screenWidthDp, landscape = cfg.screenWidthDp > cfg.screenHeightDp, phone = phone)), state = grid, horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.pointerInput(Unit) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { p -> dragged = itemAt(p)?.index; drag = Offset.Zero },
                    onDrag = { change, amount ->
                        change.consume()
                        val i = dragged ?: return@detectDragGesturesAfterLongPress
                        drag += amount
                        val cur = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.index == i } ?: return@detectDragGesturesAfterLongPress
                        val centre = Offset(cur.offset.x + cur.size.width / 2f, cur.offset.y + cur.size.height / 2f) + drag
                        val target = itemAt(centre)?.takeIf { it.index != i } ?: return@detectDragGesturesAfterLongPress
                        tiles.add(target.index, tiles.removeAt(i))
                        drag += Offset((cur.offset.x - target.offset.x).toFloat(), (cur.offset.y - target.offset.y).toFloat())
                        dragged = target.index
                    },
                    onDragEnd = { dragged = null; save() },
                    onDragCancel = { dragged = null; save() })
            }) {
            itemsIndexed(tiles) { i, t ->
                val lifted = i == dragged
                Box(Modifier.zIndex(if (lifted) 1f else 0f).graphicsLayer {
                    if (lifted) { translationX = drag.x; translationY = drag.y; scaleX = 1.06f; scaleY = 1.06f }
                }.aspectRatio(0.85f).tile().then(if (lifted) Modifier.border(2.dp, Accent, RoundedCornerShape(20.dp)) else Modifier)
                    .clickable { if (t.apps.size > 1) choose = i else openAction(ctx, t.apps.firstOrNull() ?: "", t.url) }) {
                    Column(Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Icon(t.glyph(), null, tint = t.tint(), modifier = Modifier.size(if (phone) 44.dp else 56.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(tx(t.label), fontSize = if (phone) 15.sp else 18.sp, lineHeight = if (phone) 18.sp else 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                    IconButton(onClick = { info = i }, Modifier.align(Alignment.TopEnd).size(36.dp)) {
                        Icon(PhosphorIcons.Regular.Info, tr("About ", "Acerca de ") + tx(t.label), tint = Muted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    info?.let { i ->
        val t = tiles[i]
        InfoDialog(t, onClose = { info = null }, onEdit = { info = null; edit = i },
            onMove = { d -> val j = i + d; if (j in tiles.indices) { tiles.add(j, tiles.removeAt(i)); save(); info = j } })
    }
    if (settings) SettingsDialog(onClose = { settings = false }, onAuto = {
        val (all, newTiles, newApps) = autoTiles(tiles, installedApps(ctx), hiddenTiles(ctx))
        tiles.clear(); tiles.addAll(all); save()
        if (newTiles + newApps == 0) tr("Every app here is already in a tile.", "Todas las apps de aquí ya están en un mosaico.")
        else tr("New tiles: $newTiles · apps added: $newApps", "Mosaicos nuevos: $newTiles · apps añadidas: $newApps")
    })
    choose?.let { i -> ChooserDialog(tiles[i]) { choose = null } }
    edit?.let { i ->
        EditDialog(if (i >= 0) tiles[i] else Tile(""), isNew = i < 0, onClose = { edit = null },
            onSave = { t -> if (i >= 0) tiles[i] = t else tiles.add(t); save(); edit = null },
            onDelete = { hideTile(ctx, tiles[i].label); tiles.removeAt(i); save(); edit = null })
    }
}

/** Upright: 3 on a phone, 5 on a tablet. Landscape: as many ~140 dp tiles as fit, kept odd (never 2 or 4). */
fun columns(widthDp: Int, landscape: Boolean, phone: Boolean): Int {
    if (!landscape) return if (phone) 3 else 5
    val fit = maxOf(3, (widthDp - 32 + 10) / (140 + 10))
    return if (fit % 2 == 0) fit - 1 else fit
}

@Composable
fun InfoDialog(t: Tile, onClose: () -> Unit, onEdit: () -> Unit, onMove: (Int) -> Unit) {
    val ctx = LocalContext.current
    AlertDialog(onDismissRequest = onClose, containerColor = Color(0xFF1C1C1E),
        icon = { Icon(t.glyph(), null, tint = t.tint(), modifier = Modifier.size(36.dp)) },
        title = { Text(tx(t.label), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (t.apps.isNotEmpty()) InfoRow(if (t.apps.size == 1) "App" else "Apps", t.apps.joinToString("\n") { actionName(ctx, it) })
                InfoRow(tr("Technology", "Tecnología"), t.tech)
                InfoRow(tr("Server", "Servidor"), t.server)
                InfoRow(tr("At home", "En casa"), t.web, link = true)
                InfoRow(tr("Away", "Fuera de casa"), t.remote, link = true)
                if (t.url.isNotBlank() && t.url != t.remote) InfoRow(tr("Fallback web", "Web de respaldo"), t.url, link = true)
                InfoRow(tr("Notes", "Notas"), tx(t.notes))
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(tr("Close", "Cerrar")) } },
        dismissButton = {
            Row {
                TextButton(onClick = { onMove(-1) }) { Text(tr("Earlier", "Antes")) }
                TextButton(onClick = { onMove(1) }) { Text(tr("Later", "Después")) }
                TextButton(onClick = onEdit) { Text(tr("Edit", "Editar")) }
            }
        })
}

@Composable
fun InfoRow(name: String, value: String, link: Boolean = false) {
    if (value.isBlank()) return
    val ctx = LocalContext.current
    Column {
        Text(name, color = Muted, fontSize = 13.sp)
        if (link) Text(value, color = Accent, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { openLink(ctx, value) })
        else Text(value)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditDialog(start: Tile, isNew: Boolean, onClose: () -> Unit, onSave: (Tile) -> Unit, onDelete: () -> Unit) {
    var t by remember { mutableStateOf(start.copy(label = tx(start.label), notes = tx(start.notes))) }
    var picking by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    @Composable fun field(name: String, value: String, multi: Boolean = false, set: (String) -> Unit) =
        OutlinedTextField(value, set, label = { Text(name) }, singleLine = !multi, modifier = Modifier.fillMaxWidth())

    AlertDialog(onDismissRequest = onClose, containerColor = Color(0xFF1C1C1E),
        title = { Text(if (isNew) tr("New tile", "Nuevo mosaico") else tr("Edit tile", "Editar mosaico"), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                field(tr("What it does (label)", "Qué hace (nombre)"), t.label) { t = t.copy(label = it) }
                Text(tr("Icon", "Icono"), color = Muted, fontSize = 13.sp)
                FlowRow {
                    ICONS.forEach { (name, icon) ->
                        val on = t.icon == name
                        IconButton(onClick = { t = t.copy(icon = name) },
                            Modifier.then(if (on) Modifier.border(1.5.dp, t.tint(), RoundedCornerShape(12.dp)) else Modifier)) {
                            Icon(icon, name, tint = if (on) t.tint() else Muted)
                        }
                    }
                }
                Text(tr("Colour", "Color"), color = Muted, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    COLORS.forEach { hex ->
                        val c = if (hex.isEmpty()) Accent else Color(android.graphics.Color.parseColor(hex))
                        val on = t.color == hex
                        Box(Modifier.size(36.dp).clip(CircleShape).background(c)
                            .border(if (on) 3.dp else 1.dp, if (on) Color.White else Ring, CircleShape)
                            .clickable { t = t.copy(color = hex) })
                    }
                }
                field(tr("Colour code (#RRGGBB)", "Código de color (#RRGGBB)"), t.color) { t = t.copy(color = it.trim()) }
                Text(tr("Opens (one = straight away, several = you pick)", "Abre (una = directamente, varias = eliges)"), color = Muted, fontSize = 13.sp)
                if (t.apps.isEmpty()) Text(tr("Nothing yet: add an app or a web address.", "Nada todavía: añade una app o una web."), color = Muted)
                t.apps.forEachIndexed { k, a ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ActionIcon(a)
                        Spacer(Modifier.width(8.dp))
                        Text(actionName(ctx, a), Modifier.weight(1f), fontSize = 14.sp, color = Color.White)
                        IconButton(onClick = { t = t.copy(apps = t.apps.toMutableList().apply { add(k - 1, removeAt(k)) }) }, enabled = k > 0) {
                            Icon(PhosphorIcons.Regular.ArrowUp, tr("Move up", "Subir"), tint = if (k > 0) Muted else Ring) }
                        IconButton(onClick = { t = t.copy(apps = t.apps - a) }) { Icon(PhosphorIcons.Regular.X, tr("Remove", "Quitar"), tint = Muted) }
                    }
                }
                TextButton(onClick = { picking = true }) { Text(tr("+ Add app", "+ Añadir app")) }
                var link by remember { mutableStateOf("") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(link, { link = it.trim() }, label = { Text(tr("Web address (https://...)", "Dirección web (https://...)")) }, singleLine = true, modifier = Modifier.weight(1f))
                    TextButton(onClick = { t = t.copy(apps = t.apps + link); link = "" }, enabled = isLink(link)) { Text(tr("Add", "Añadir")) }
                }
                if (t.apps.size <= 1) field(tr("Web address if the app is missing", "Web si la app no está instalada"), t.url) { t = t.copy(url = it.trim()) }
                field(tr("Technology", "Tecnología"), t.tech) { t = t.copy(tech = it) }
                field(tr("Server (name, IP:port)", "Servidor (nombre, IP:puerto)"), t.server) { t = t.copy(server = it) }
                field(tr("Address at home", "Dirección en casa"), t.web) { t = t.copy(web = it.trim()) }
                field(tr("Address away", "Dirección fuera de casa"), t.remote) { t = t.copy(remote = it.trim()) }
                field(tr("Notes", "Notas"), t.notes, multi = true) { t = t.copy(notes = it) }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(t) }, enabled = t.label.isNotBlank()) { Text(tr("Save", "Guardar")) } },
        dismissButton = {
            Row {
                if (!isNew) TextButton(onClick = onDelete) { Text(tr("Delete", "Borrar"), color = Color(0xFFFF6B6B)) }
                TextButton(onClick = onClose) { Text(tr("Cancel", "Cancelar")) }
            }
        })
    if (picking) AppPicker(onClose = { picking = false }) { pkg -> if (pkg !in t.apps) t = t.copy(apps = t.apps + pkg); picking = false }
}

/** "Netflix", a web address, or the package with "(not installed)". */
fun actionName(ctx: android.content.Context, a: String) =
    if (isLink(a)) a else appLabel(ctx, a) ?: (a + tr(" (not installed)", " (no instalada)"))

/** The app's own icon, a globe for a web address, or a box when the app is missing. */
@Composable
fun ActionIcon(a: String, size: Dp = 32.dp) {
    val ctx = LocalContext.current
    val bmp = remember(a) { if (isLink(a)) null else runCatching { ctx.packageManager.getApplicationIcon(a).toBitmap(96, 96).asImageBitmap() }.getOrNull() }
    if (bmp != null) Image(bmp, null, Modifier.size(size))
    else Icon(if (isLink(a)) PhosphorIcons.Regular.Globe else PhosphorIcons.Regular.Package, null, tint = Muted, modifier = Modifier.size(size))
}

/** A tile with several actions: pick one ("Watch movies" -> Jellyfin, Netflix, ...). */
@Composable
fun ChooserDialog(t: Tile, onClose: () -> Unit) {
    val ctx = LocalContext.current
    AlertDialog(onDismissRequest = onClose, containerColor = Color(0xFF1C1C1E),
        icon = { Icon(t.glyph(), null, tint = t.tint(), modifier = Modifier.size(36.dp)) },
        title = { Text(tx(t.label), fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(Modifier.heightIn(max = 480.dp)) {
                items(t.apps) { a ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onClose(); openAction(ctx, a) }
                        .padding(vertical = 10.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        ActionIcon(a, 40.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(actionName(ctx, a), fontSize = 17.sp, color = Color.White)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(tr("Close", "Cerrar")) } })
}

fun appLabel(ctx: android.content.Context, pkg: String): String? =
    runCatching { ctx.packageManager.run { getApplicationLabel(getApplicationInfo(pkg, 0)).toString() } }.getOrNull()

/** Every app with a launcher icon on this device, searchable. */
@Composable
fun AppPicker(onClose: () -> Unit, onPick: (String) -> Unit) {
    val ctx = LocalContext.current
    val apps = remember {
        val pm = ctx.packageManager
        pm.queryIntentActivities(android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LAUNCHER), 0)
            .map { Triple(it.loadLabel(pm).toString(), it.activityInfo.packageName, it) }
            .distinctBy { it.second }.sortedBy { it.first.lowercase() }
    }
    var q by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose, containerColor = Color(0xFF1C1C1E),
        title = { Text(tr("Choose app", "Elegir app"), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(q, { q = it }, label = { Text(tr("Search", "Buscar")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(apps.filter { q.isBlank() || it.first.contains(q, true) || it.second.contains(q, true) }) { (label, pkg, ri) ->
                        val icon = remember(pkg) { ri.loadIcon(ctx.packageManager).toBitmap(96, 96).asImageBitmap() }
                        Row(Modifier.fillMaxWidth().clickable { onPick(pkg) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(icon, null, Modifier.size(36.dp))
                            Spacer(Modifier.width(12.dp))
                            Column { Text(label); Text(pkg, color = Muted, fontSize = 12.sp) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(tr("Cancel", "Cancelar")) } })
}

/** Settings: language (Automatic / English / Español, like the launchers), then the A.R.T. accent picker. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(onClose: () -> Unit, onAuto: () -> String) {
    val ctx = LocalContext.current
    var pick by remember { mutableStateOf(AccentStore.current) }
    var status by remember { mutableStateOf("") }
    var autoStatus by remember { mutableStateOf("") }
    val local = AccentStore.override(ctx)
    AlertDialog(onDismissRequest = onClose, containerColor = Color(0xFF1C1C1E),
        title = { Text(tr("Settings", "Ajustes"), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tr("Tiles", "Mosaicos"), fontWeight = FontWeight.Bold)
                Text(tr("Makes a tile for each activity you have apps for and adds new apps to your tiles. Nothing is removed; tiles you deleted stay deleted.",
                    "Crea un mosaico por cada actividad para la que tienes apps y añade las apps nuevas a tus mosaicos. No se borra nada; los mosaicos que borraste no vuelven."), color = Muted, fontSize = 13.sp)
                Button(onClick = { autoStatus = onAuto() }, Modifier.fillMaxWidth()) { Text(tr("Create tiles from my apps", "Crear mosaicos con mis apps")) }
                if (autoStatus.isNotEmpty()) Text(autoStatus, color = Muted)
                Text(tr("Language", "Idioma"), fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("auto" to tr("Automatic (like the device)", "Automático (como el dispositivo)"), "en" to "English", "es" to "Español").forEach { (code, name) ->
                        FilterChip(selected = Lang.choice == code, onClick = { Lang.set(ctx, code) }, label = { Text(name) })
                    }
                }
                Text(tr("Accent colour", "Color de acento"), fontWeight = FontWeight.Bold)
                Text(if (local != null) tr("This device uses its own colour.", "Este dispositivo usa su propio color.")
                    else tr("This device follows the shared colour.", "Este dispositivo sigue el color compartido."), color = Muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentStore.SWATCHES.forEach { c ->
                        val on = c == pick
                        Box(Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                            .border(if (on) 3.dp else 1.dp, if (on) Color.White else Ring, CircleShape).clickable { pick = c })
                    }
                }
                Button(onClick = {
                    status = tr("Saving for all devices…", "Guardando para todos los dispositivos…")
                    Thread {
                        val r = runCatching { AccentStore.writeShared(ctx.applicationContext, pick) }
                        status = r.fold({ tr("Saved for all devices.", "Guardado para todos los dispositivos.") },
                            { tr("Couldn't save: ", "No se pudo guardar: ") + it.message })
                    }.start()
                }, enabled = AccentStore.canReachMaster, modifier = Modifier.fillMaxWidth()) { Text(tr("All devices", "Todos los dispositivos")) }
                if (!AccentStore.canReachMaster) Text(tr("All devices needs the master address and token in this build.",
                    "Todos los dispositivos necesita la dirección y el token del master en esta versión."), color = Muted, fontSize = 12.sp)
                OutlinedButton(onClick = { AccentStore.setOverride(ctx, pick); status = tr("Saved on this device.", "Guardado en este dispositivo.") },
                    Modifier.fillMaxWidth()) { Text(tr("This device only", "Solo este dispositivo")) }
                OutlinedButton(onClick = {
                    AccentStore.setOverride(ctx, null); pick = AccentStore.current
                    status = tr("Following the shared colour.", "Siguiendo el color compartido.")
                }, Modifier.fillMaxWidth()) { Text(tr("Follow shared", "Seguir el compartido")) }
                if (status.isNotEmpty()) Text(status, color = Muted)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(tr("Close", "Cerrar")) } })
}
