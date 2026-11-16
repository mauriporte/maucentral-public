package me.mauri.maucentral

import android.content.Context

/**
 * Task tiles built from the apps on a few real phones and a tablet, for the user to prune.
 * Added once ([SEED]); on each device a tile keeps only the apps installed there, and a tile left with nothing is skipped.
 * A tile he deletes or renames never comes back. Labels are matched by their English text (the tile's id).
 */
const val SEED = 2

private fun t(label: String, es: String, icon: String, vararg apps: String, url: String = "") = Tile(label, icon, apps.toList(), url) to es

private val TASKS = listOf(
    t("Watch movies and series", "Ver películas y series", "movie", "org.jellyfin.mobile", "com.stremio.one", "com.netflix.mediaclient",
        "com.disney.disneyplus", "com.amazon.avod.thirdpartyclient", "com.google.android.videos", "es.vodafone.tvonline",
        "com.tvup.tivify.app.mobile", "com.wiseplay", "org.videolan.vlc", "com.miui.videoplayer", "teavideo.tvplayer.videoallformat"),
    t("Watch YouTube", "Ver YouTube", "video", "com.android.youtube.premium", url = "https://www.youtube.com"),
    t("Watch live streams", "Ver directos", "tv", "tv.twitch.android.app", "com.live.geesports"),
    t("Listen to music", "Escuchar música", "music", "com.spotify.music", "com.google.android.apps.youtube.music", "com.zarz.spotiflac",
        "com.miui.player", "radiotime.player", "com.miui.fm"),
    t("What song is this?", "¿Qué canción es esta?", "microphone", "com.shazam.android"),
    t("Make music", "Hacer música", "headphones", "com.imageline.FLM", "com.planeth.gstomper", "com.planeth.gstomperproducer",
        "com.djit.apps.edjing.expert", "br.com.rodrigokolb.realdrum", "com.agminstruments.drumpadmachine"),
    t("Adjust the sound", "Ajustar el sonido", "headphones", "jbl.stc.com", "com.turtlebeach.atom", "com.wstxda.viper4android",
        "org.lineageos.audiofx", "com.phascinate.precisevolume"),
    t("Get movies and series", "Conseguir películas y series", "download", "com.arrcade.app", "dev.bartuzen.qbitcontroller"),
    t("Control the house", "Controlar la casa", "home", "io.homeassistant.companion.android", "com.tuya.smartlife", "com.tuya.smart",
        "com.gosund.smart", "com.meross.meross", "com.refoss.refoss", "com.tplink.iot", "com.coolkit", "com.aigostar.smart",
        "es.cecotec.forceclima", "wl.smartled.rgb", "com.verisure.securitasdirect.owa", "com.ziicam.aws"),
    t("Control the TV", "Controlar la tele", "tv", "com.mau.remote", "com.google.android.apps.chromecast.app", "com.tvremote.starnest",
        "com.uei.ofa.smartcontrol", "org.videomap.droidmoteclient", "com.internet.browserremote", "com.yablio.sendfilestotv"),
    t("Manage the servers", "Gestionar los servidores", "server", "net.icewhale.zima", "it.Ettore.raspcontroller", "org.zwanoo.android.speedtest"),
    t("Connect from outside", "Conectarme desde fuera", "shield", "com.tailscale.ipn", "ch.protonvpn.android", "pan.alexander.tordnscrypt.gp",
        "us.ultrasurf.mobile.ultrasurf"),
    t("Ask an AI", "Preguntar a una IA", "robot", "com.anthropic.claude", "com.google.android.apps.bard", "com.google.android.apps.googleassistant"),
    t("Write notes", "Escribir notas", "document", "md.obsidian", "com.miui.notes"),
    t("Read my mail", "Leer mi correo", "mail", "com.google.android.gm", "com.microsoft.office.outlook", "net.thunderbird.android"),
    t("Chat", "Chatear", "chat", "com.beeper.android", "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger",
        "org.thoughtcrime.securesms", "com.facebook.orca", "com.google.android.apps.messaging", "com.android.messaging"),
    t("Make a call", "Llamar", "phone", "com.google.android.dialer", "com.android.dialer", "com.google.android.apps.tachyon",
        "com.google.android.contacts"),
    t("Social", "Redes sociales", "users", "com.instagram.android", "com.instagram.barcelona", "com.facebook.katana",
        "com.twitter.android", "com.linkedin.android", "com.snowcorp.stickerly.android"),
    t("Dating", "Citas", "heart", "co.hinge.app", "com.bumble.app", "com.tinder", "com.theinnercircle", "com.dately"),
    t("Find a place", "Buscar un sitio", "globe", "com.google.android.apps.maps", url = "https://maps.google.com"),
    t("Get around", "Moverme", "car", "com.ubercab", "com.cabify.rider", "taxi.android.client", "com.geomobile.tmbmobile", "cat.atm.tmobilitat"),
    t("Order food", "Pedir comida", "food", "com.glovo"),
    t("Go out", "Salir", "star", "com.feverup.fever", "fm.dice", "net.residentadvisor.raguide", "com.ticketmaster.mobile.android.na"),
    t("Shop", "Comprar", "cart", "com.amazon.mShop.android.shopping", "com.wallapop", "com.alibaba.aliexpresshd", "com.einnovation.temu",
        "vivino.web.app"),
    t("Money", "Dinero", "bank", "com.revolut.revolut", "com.transferwise.android", "com.paypal.android.p2pmobile",
        "com.google.android.apps.walletnfcrel", "com.bbva.nxt_argentina", "net.inverline.bancosabadell.officelocator.android",
        "com.younited.app.prod"),
    t("Paperwork and accounts", "Trámites y cuentas", "briefcase", "es.aeat.pin24h", "es.gob.interior.policia.midni", "cat.bcn.idbcn",
        "cat.bcn.butxaca", "cat.atm.cartera", "ar.gob.argentinagobar", "com.axa.app.myaxa.es", "es.clientes.portal.mobile",
        "es.vodafone.mobile.mivodafone", "com.services.movistar.ar"),
    t("Browse the web", "Navegar por internet", "globe", "com.brave.browser", "com.vivaldi.browser", "com.android.chrome",
        "com.alohamobile.browser", "com.mi.globalbrowser"),
    t("Passwords and codes", "Contraseñas y códigos", "lock", "com.x8bit.bitwarden", "com.google.android.apps.authenticator2",
        "com.salesforce.authenticator"),
    t("Send and store files", "Enviar y guardar archivos", "folder", "com.xiaomi.midrop", "org.kde.kdeconnect_tp",
        "com.github.catfriend1.syncthingandroid", "me.proton.android.drive", "com.google.android.apps.docs", "com.microsoft.skydrive",
        "com.google.android.apps.nbu.files"),
    t("Take a photo", "Hacer una foto", "camera", "com.android.camera", "com.google.android.GoogleCameraEng", "org.lineageos.aperture",
        "com.lensesdev.manual.camera.pro", "com.riseupgames.proshot2", "com.shamim.cam"),
    t("Edit photos", "Editar fotos", "images", "photoeditor.photoretouch.removeobjects.retouch", "com.oe.photocollage",
        "com.simplemobilephotoresizer", "com.rectfy.flip"),
    t("Translate or scan", "Traducir o escanear", "news", "com.google.android.apps.translate", "com.google.ar.lens", "com.xiaomi.scanner",
        "com.gamma.scan"),
    t("Check the weather", "Ver el tiempo", "sun", "org.breezyweather", "com.accuweather.android", "com.miui.weather2",
        "com.droid27.transparentclockweather"),
    t("Check my calendar", "Ver mi calendario", "calendar", "com.google.android.calendar", "com.xiaomi.calendar"),
    t("Exercise and health", "Ejercicio y salud", "gym", "io.github.mauriporte.gymcoach", "com.netpulse.mobile.jupitersport",
        "com.xiaomi.hm.health", "nodomain.freeyourgadget.gadgetbridge", "com.fossil.wearables.fossil", "com.google.android.wearable.app",
        "cat.gencat.mobi.lamevasalut", "com.appercut.kegel"),
    t("Play a game", "Jugar", "game", "com.valvesoftware.android.steam.community", "com.google.android.play.games",
        "com.blyts.trucolite.activities", "com.microsoft.mahjong", "com.wood.block.sudoku.puzzle.bm", "com.grandgames.catblockjam",
        "com.oakever.arrows", "game.bubble.physics.world", "com.igg.android.lordsmobile", "com.fungames.sniper3d",
        "com.explusalpha.Snes9xPlus", "com.nostalgiaemulators.nesfull"),
    t("Tune the device", "Ajustar el dispositivo", "wrench", "com.llamalab.automate", "com.topjohnwu.magisk", "com.dergoogler.mmrl",
        "com.ospolice.packagedisablerpro", "com.piriform.ccleaner", "com.apkpure.aegon", "com.adb.apkinstaller", "com.rarlab.rar",
        "kha.prog.usbhotspot", "de.ozerov.fully"),
    t("Other apps", "Otras apps", "app", "com.deepstash", "com.google.android.apps.adm", "net.blip.android", "com.app.cq.ring",
        "fm.mcs.pav1t1", "it.mirko.beta", "io.appground.blekpremium", "eu.toneiv.ubktouch", "com.esaba.downloader",
        "com.spaceman.octane", "com.pryshedko.mtisland", "com.wondershare.mobilego", "com.microsoft.appmanager", "me.mauri.waycar"),
)

val TASK_TILES = TASKS.map { it.first }
val SEED_ES = TASKS.associate { it.first.label to it.second }

/** The task tiles [have] doesn't have yet (by label), each with only the actions [installed] says are here; empty ones dropped. */
fun newTaskTiles(have: List<Tile>, installed: (String) -> Boolean): List<Tile> =
    TASK_TILES.filter { s -> have.none { it.label == s.label } }
        .map { s -> s.copy(apps = s.apps.filter { isLink(it) || installed(it) }) }
        .filter { it.apps.isNotEmpty() || it.url.isNotBlank() }

/** Adds the task tiles once per device ([SEED]); after that, the user's own edits stand. */
fun seedTiles(ctx: Context, have: List<Tile>): List<Tile> {
    val p = ctx.getSharedPreferences("tiles", 0)
    if (p.getInt("seed", 1) >= SEED) return have
    val all = have + newTaskTiles(have) { isInstalled(ctx, it) }
    saveTiles(ctx, all)
    p.edit().putInt("seed", SEED).apply()
    return all
}
