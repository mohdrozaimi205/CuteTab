package com.abangmie.cutetab

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* ---------- Warna gaya Cutefish ---------- */

data class CuteColors(
    val panel: Color,
    val panelBorder: Color,
    val text: Color,
    val subText: Color,
    val tile: Color,
    val accent: Color,
)

private val Accent = Color(0xFF3385FF)

private fun cuteColors(dark: Boolean) = if (dark) CuteColors(
    panel = Color(0xCC2A2A2E),
    panelBorder = Color(0x33FFFFFF),
    text = Color(0xFFF2F2F2),
    subText = Color(0xFFB0B0B5),
    tile = Color(0x22FFFFFF),
    accent = Accent,
) else CuteColors(
    panel = Color(0xCCF7F7FA),
    panelBorder = Color(0x66FFFFFF),
    text = Color(0xFF1C1C1E),
    subText = Color(0xFF6B6B70),
    tile = Color(0x14000000),
    accent = Accent,
)

/* ---------- Skrin utama ---------- */

@Composable
fun CuteTabApp(resumeTick: Int) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val c = remember(dark) { cuteColors(dark) }

    var apps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var dockKeys by remember { mutableStateOf<List<String>>(emptyList()) }
    var showLaunchpad by remember { mutableStateOf(false) }
    var showControl by remember { mutableStateOf(false) }

    LaunchedEffect(resumeTick) {
        showLaunchpad = false
        showControl = false
        val loaded = withContext(Dispatchers.IO) { AppRepo.loadApps(context) }
        apps = loaded
        dockKeys = AppRepo.loadDock(context, loaded)
    }

    fun setDock(keys: List<String>) {
        dockKeys = keys
        AppRepo.saveDock(context, keys)
    }

    BackHandler(enabled = true) {
        showLaunchpad = false
        showControl = false
    }

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Accent) else lightColorScheme(primary = Accent)) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showControl = false },
                        onLongPress = {
                            AppRepo.safeStart(
                                context,
                                Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Pilih kertas dinding")
                            )
                        }
                    )
                }
        ) {
            // Dok di tengah bawah
            Dock(
                c = c,
                apps = dockKeys.mapNotNull { k -> apps.firstOrNull { it.key == k } },
                onLaunchpad = { showControl = false; showLaunchpad = true },
                onRemove = { app -> setDock(dockKeys - app.key) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp)
            )

            // Launchpad (senarai semua app)
            AnimatedVisibility(
                visible = showLaunchpad,
                enter = fadeIn() + scaleIn(initialScale = 1.08f),
                exit = fadeOut() + scaleOut(targetScale = 1.08f),
            ) {
                Launchpad(
                    apps = apps,
                    dockKeys = dockKeys,
                    onClose = { showLaunchpad = false },
                    onAddDock = { app -> if (app.key !in dockKeys) setDock(dockKeys + app.key) },
                    onRemoveDock = { app -> setDock(dockKeys - app.key) },
                )
            }

            // Bar atas
            TopBar(
                c = c,
                title = if (showLaunchpad) "Launcher" else "Desktop",
                onStatusClick = { showControl = !showControl },
                onHomeClick = { showLaunchpad = false; showControl = false },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Pusat Kawalan
            AnimatedVisibility(
                visible = showControl,
                enter = fadeIn() + slideInVertically { -it / 6 },
                exit = fadeOut() + slideOutVertically { -it / 6 },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 38.dp, end = 10.dp)
            ) {
                ControlCenter(c = c, onDone = { showControl = false })
            }
        }
    }
}

/* ---------- Bar atas ---------- */

@Composable
private fun TopBar(
    c: CuteColors,
    title: String,
    onStatusClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    var battery by remember { mutableStateOf(readBattery(context)) }
    var wifi by remember { mutableStateOf(isOnWifi(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            battery = readBattery(context)
            wifi = isOnWifi(context)
            delay(5_000)
        }
    }

    val fmt = remember { SimpleDateFormat("EEE d MMM   HH:mm", Locale("ms", "MY")) }

    Row(
        modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(c.panel)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onHomeClick() }
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF5AA2FF), Color(0xFF2B6BF3)))),
            )
            Spacer(Modifier.width(10.dp))
            Text(title, color = c.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.weight(1f))

        Row(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onStatusClick() }
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(if (wifi) Icons.Rounded.Wifi else Icons.Rounded.WifiOff, null, tint = c.text, modifier = Modifier.size(16.dp))
            Icon(Icons.Rounded.VolumeUp, null, tint = c.text, modifier = Modifier.size(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (battery.second) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    null, tint = c.text, modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text("${battery.first}%", color = c.text, fontSize = 12.sp)
            }
            Text(fmt.format(now), color = c.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/* ---------- Dok ---------- */

@Composable
private fun Dock(
    c: CuteColors,
    apps: List<AppItem>,
    onLaunchpad: () -> Unit,
    onRemove: (AppItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier
            .widthIn(max = 1100.dp)
            .clip(shape)
            .background(c.panel)
            .border(1.dp, c.panelBorder, shape)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Butang Launcher (ikon grid biru Cutefish)
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF6BB0FF), Color(0xFF2B6BF3))))
                .clickable { onLaunchpad() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Apps, "Launcher", tint = Color.White, modifier = Modifier.size(30.dp))
        }

        if (apps.isNotEmpty()) {
            Box(
                Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(c.subText.copy(alpha = 0.35f))
            )
        }

        apps.forEach { app -> DockIcon(app = app, onRemove = { onRemove(app) }) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockIcon(app: AppItem, onRemove: () -> Unit) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Box {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .combinedClickable(
                    onClick = { AppRepo.launch(context, app) },
                    onLongClick = { menu = true },
                )
        )
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            Text(
                app.label,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
            )
            DropdownMenuItem(text = { Text("Buka") }, onClick = { menu = false; AppRepo.launch(context, app) })
            DropdownMenuItem(text = { Text("Buang dari Dok") }, onClick = { menu = false; onRemove() })
            DropdownMenuItem(text = { Text("Info App") }, onClick = { menu = false; AppRepo.openAppInfo(context, app.pkg) })
        }
    }
}

/* ---------- Launchpad ---------- */

@Composable
private fun Launchpad(
    apps: List<AppItem>,
    dockKeys: List<String>,
    onClose: () -> Unit,
    onAddDock: (AppItem) -> Unit,
    onRemoveDock: (AppItem) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val shown = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0x99000000), Color(0x77000000), Color(0x99000000)))
            )
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() }
    ) {
        Column(Modifier.fillMaxSize().padding(top = 60.dp)) {
            // Kotak carian
            Row(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(360.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x33FFFFFF))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Cari", color = Color(0xCCFFFFFF), fontSize = 14.sp)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                contentPadding = PaddingValues(start = 70.dp, end = 70.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(shown, key = { it.key }) { app ->
                    LaunchpadItem(
                        app = app,
                        inDock = app.key in dockKeys,
                        onOpen = { onClose() },
                        onAddDock = { onAddDock(app) },
                        onRemoveDock = { onRemoveDock(app) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LaunchpadItem(
    app: AppItem,
    inDock: Boolean,
    onOpen: () -> Unit,
    onAddDock: () -> Unit,
    onRemoveDock: () -> Unit,
) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Box(contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .clip(RoundedCornerShape(14.dp))
                .combinedClickable(
                    onClick = { AppRepo.launch(context, app); onOpen() },
                    onLongClick = { menu = true },
                )
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(app.icon, app.label, Modifier.size(68.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                app.label,
                color = Color.White,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(100.dp),
            )
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            if (inDock) {
                DropdownMenuItem(text = { Text("Buang dari Dok") }, onClick = { menu = false; onRemoveDock() })
            } else {
                DropdownMenuItem(text = { Text("Tambah ke Dok") }, onClick = { menu = false; onAddDock() })
            }
            DropdownMenuItem(text = { Text("Info App") }, onClick = { menu = false; AppRepo.openAppInfo(context, app.pkg) })
            DropdownMenuItem(text = { Text("Nyahpasang") }, onClick = { menu = false; AppRepo.uninstall(context, app.pkg) })
        }
    }
}

/* ---------- Pusat Kawalan ---------- */

@Composable
private fun ControlCenter(c: CuteColors, onDone: () -> Unit) {
    val context = LocalContext.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember { audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var vol by remember { mutableFloatStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }
    val battery = remember { readBattery(context) }
    val shape = RoundedCornerShape(20.dp)

    fun go(action: String) {
        AppRepo.safeStart(context, Intent(action)); onDone()
    }

    Column(
        Modifier
            .width(340.dp)
            .clip(shape)
            .background(c.panel)
            .border(1.dp, c.panelBorder, shape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Pusat Kawalan", color = c.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(c, Icons.Rounded.Wifi, "Wi-Fi", Modifier.weight(1f), highlight = true) { go(Settings.ACTION_WIFI_SETTINGS) }
            Tile(c, Icons.Rounded.Bluetooth, "Bluetooth", Modifier.weight(1f), highlight = true) { go(Settings.ACTION_BLUETOOTH_SETTINGS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(c, Icons.Rounded.BrightnessMedium, "Paparan", Modifier.weight(1f)) { go(Settings.ACTION_DISPLAY_SETTINGS) }
            Tile(c, Icons.Rounded.Settings, "Tetapan", Modifier.weight(1f)) { go(Settings.ACTION_SETTINGS) }
        }

        // Kelantangan
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(c.tile)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VolumeUp, null, tint = c.text, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Kelantangan", color = c.text, fontSize = 13.sp)
            }
            Slider(
                value = vol,
                onValueChange = {
                    vol = it
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, it.toInt(), 0)
                },
                valueRange = 0f..maxVol.toFloat(),
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = c.accent),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(c, Icons.Rounded.Wallpaper, "Kertas dinding", Modifier.weight(1f)) {
                AppRepo.safeStart(context, Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Pilih kertas dinding"))
                onDone()
            }
            Tile(c, Icons.Rounded.Home, "Tukar launcher", Modifier.weight(1f)) { go(Settings.ACTION_HOME_SETTINGS) }
        }

        Text(
            "Bateri ${battery.first}%" + if (battery.second) " • Sedang dicas" else "",
            color = c.subText, fontSize = 12.sp
        )
    }
}

@Composable
private fun Tile(
    c: CuteColors,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(c.tile)
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (highlight) c.accent else c.subText.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = if (highlight) Color.White else c.text, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(label, color = c.text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/* ---------- Bantuan ---------- */

private fun readBattery(context: Context): Pair<Int, Boolean> {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    return level to bm.isCharging
}

private fun isOnWifi(context: Context): Boolean = try {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.getNetworkCapabilities(cm.activeNetwork)
    caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
} catch (_: Exception) {
    false
}
