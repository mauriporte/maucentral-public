# MauCentral

One Android screen that answers "what's the app I use for X?". Each big tile is a task in plain words. Tap a tile to open the right app.

| | |
|---|---|
| App name | MauCentral |
| Package | `me.mauri.maucentral` |
| Stack | Kotlin + Jetpack Compose, minSdk 26, A.R.T. dashboard look (orange accent, near-black, glass tiles), [Phosphor](https://phosphoricons.com) line icons (`com.adamglin:phosphor-icon`) |
| Secrets | none: the app only opens other apps and web pages |

## Using it

- **Tap a tile** to open its app. A tile can hold several apps and web addresses ("Watch movies" → Jellyfin, Netflix, YouTube…): then tapping it shows a chooser with each app's own icon. With one, it opens straight away; if that app is missing, MauCentral opens the tile's web address. With no web address, it opens the app's Play Store page. The author's own sideloaded apps (`me.mauri.*`) aren't on the Play Store, so for those it shows "not installed".
- **ⓘ on a tile** shows its info: app (installed or not), technology, server IP:port, home and away addresses (tap one to open it), and notes. The same sheet has **Earlier / Later** and **Edit**.
- **Long-press and drag** a tile to move it anywhere.
- **Layout**: 3 columns on a phone held upright, 5 on a tablet. In landscape, as many ~140 dp tiles as fit, always an odd number.
- **+** adds a tile: label, icon picker (Phosphor line icons), icon colour (swatches or a `#RRGGBB` code), **Opens**: the tile's actions, added with **+ Add app** (a searchable list of the apps on the device) or as a web address, reordered with ↑ and removed with ✕; a fallback web address when there's one app; and the info fields. **Edit → Delete** removes a tile.

## Create tiles from my apps

Settings → **Create tiles from my apps** (Crear mosaicos con mis apps) looks at the apps installed on this device and:
- makes a tile for each activity in `Seed.kt` (TASK_TILES) that this device has apps for;
- adds newly installed apps to the matching tiles you already have;
- files apps the list doesn't name by Android's own category (video, music, photos, games, social, maps).
Nothing is removed, reordered or renamed, and tiles you deleted stay deleted (`hidden` in the `tiles` prefs). Pressing it again adds nothing new.

## Widget

Long-press the home screen → Widgets → MauCentral. It shows the same tiles (order, icons, colours, language) like the Home Assistant widgets: see-through inside with a thin outline in each icon's colour, no background, plus an **Add** tile. A tile with one installed app or a web address opens it straight from the widget; a tile with several (or a missing app) opens MauCentral's chooser or fallback; **Add** opens the new-tile form. Columns follow the widget's width (1, 3 or 5). The widget refreshes whenever you leave the app.

## Language

Settings (gear) → **Language**: Automatic (the device's language), English or Español, the same as the launchers (pref `lang` = `auto|en|es`). All of the app's text is in both languages. The built-in tiles' labels and notes are translated too; text you type yourself is shown as typed.

## Accent colour (A.R.T. spec)

Settings (gear) → **Accent colour** sets the accent used for icons, links and buttons. The colour comes from this device's override, else the shared `accent` in the A.R.T. master overlay, else `#E8650A`.
- **All devices**: reads `overlay/master.json`, changes only `accent`, and PUTs the rest back unchanged.
- **This device only**: saves a local override.
- **Follow shared**: clears the local override.

The shared accent is re-read every time the app comes to the front. The master address and HA token come from git-ignored `local.properties`:

```
overlay.master=http://<your-server>:8798/overlay/master.json
overlay.token=<a Home Assistant token>
```

Without a token, "All devices" is disabled, and the shared accent can't be read either (the master needs the token for GET). Note: the token is compiled into that APK, so don't share an APK built with one.
A tile's icon colour can be set to "follow accent" (the first swatch, saved as blank) or to a fixed colour.

## Tiles

Tiles are stored as JSON in the app's SharedPreferences (`tiles` → `json`). The first launch uses `DEFAULT_TILES` in `Tiles.kt` (example addresses; change them in ⓘ → Edit):

| Tile | Opens | Fallback | Info |
|---|---|---|---|
| Read books | Paperless Books `me.mauri.paperlessbooks` | none (sideloaded) | Paperless-ngx, example addresses `paperless.local:8000` / `paperless.example.com`, books = tag "Libros" |
| Find documents | Paperless Mobile `de.astubenbord.paperless_mobile` | Play Store | same Paperless server |
| Check my pictures | Immich `app.alextran.immich` | https://immich.example.com | Immich, example address `immich.local:2283` |

Tile fields: `label`, `icon`, `color` (`#RRGGBB`, blank = accent), `apps` (array of packages and/or http(s) addresses; older saves with a single `pkg` are read as one app), `url` (fallback for a single app), `tech`, `server`, `web` (home address), `remote` (away address), `notes`.
Icons: 51 Phosphor names (`book books document folder camera images movie video tv music … app`). The full list is `ICONS` in `MainActivity.kt`. To add more, map a name to any of the library's ~1,500 `PhosphorIcons.Regular.*` icons.

## Build

```bash
./gradlew testDebugUnitTest assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`. Or download the APK from the [releases](../../releases).
