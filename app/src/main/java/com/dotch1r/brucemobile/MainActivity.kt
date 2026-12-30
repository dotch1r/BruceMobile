package com.dotch1r.brucemobile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF080910)
private val Panel = Color(0xE61B1D2A)
private val MainText = Color(0xFFF7F4FF)
private val MutedText = Color(0xFFB9B7C9)
private val Purple = Color(0xFFC7A6FF)
private val Mint = Color(0xFF8FE0CB)
private val GlassBorder = Color(0x35FFFFFF)
private const val RELEASES_URL = "https://github.com/BruceDevices/firmware/releases"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 9, 16)
        window.navigationBarColor = android.graphics.Color.rgb(8, 9, 16)
        setContent { BruceMobileApp() }
    }
}

private enum class Screen(val title: String, val subtitle: String, val icon: ImageVector) {
    Home("Dashboard", "Your Bruce workspace", Icons.Default.Home),
    Wifi("Wi-Fi", "Phone network overview", Icons.Default.Wifi),
    Devices("Device manager", "Hardware and connection options", Icons.Default.Memory),
    Files("File manager", "Local file access", Icons.Default.Folder),
    More("More", "Firmware, logs and settings", Icons.Default.GridView),
    Firmware("Firmware", "Official releases and version info", Icons.Default.SystemUpdate),
    Logs("Activity", "Local app activity", Icons.Default.Terminal),
    Settings("Settings", "Personalize your workspace", Icons.Default.Tune)
}

@Composable
private fun BruceMobileApp() {
    var selected by rememberSaveable { mutableStateOf(Screen.Home) }
    var mintTheme by rememberSaveable { mutableStateOf(false) }
    var reduceMotion by rememberSaveable { mutableStateOf(false) }
    var showHints by rememberSaveable { mutableStateOf(true) }
    val logs = remember { mutableStateListOf("Bruce Mobile started") }
    val accent = if (mintTheme) Mint else Purple
    val context = LocalContext.current

    LaunchedEffect(selected) {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logs.add(0, "$stamp  Opened ${selected.title}")
        while (logs.size > 80) logs.removeAt(logs.lastIndex)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = accent,
        onBackground = MainText, onSurface = MainText,
        onPrimary = Color(0xFF171020), secondary = Mint
    )) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Bg)) {
            AmbientBackdrop()
            Column(
                Modifier.fillMaxSize().padding(
                    start = if (maxWidth > 700.dp) 28.dp else 16.dp,
                    end = if (maxWidth > 700.dp) 28.dp else 16.dp,
                    top = 14.dp, bottom = 8.dp
                )
            ) {
                Header(selected, accent)
                Spacer(Modifier.height(14.dp))
                Crossfade(
                    targetState = selected,
                    animationSpec = tween(if (reduceMotion) 0 else 230),
                    modifier = Modifier.weight(1f),
                    label = "page-transition"
                ) { page ->
                    ScreenContent(
                        screen = page,
                        accent = accent,
                        logs = logs,
                        showHints = showHints,
                        mintTheme = mintTheme,
                        reduceMotion = reduceMotion,
                        onNavigate = { selected = it },
                        onMintTheme = { mintTheme = it },
                        onReduceMotion = { reduceMotion = it },
                        onShowHints = { showHints = it },
                        onClearLogs = { logs.clear(); logs.add("Activity log cleared") },
                        context = context
                    )
                }
                Spacer(Modifier.height(10.dp))
                BottomNavigation(selected, accent) { selected = it }
            }
        }
    }
}

@Composable
private fun AmbientBackdrop() {
    val transition = rememberInfiniteTransition(label = "background-drift")
    val drift by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(9000), RepeatMode.Reverse),
        label = "drift"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.linearGradient(listOf(Color(0xFF121323), Bg, Color(0xFF0D151B))))
        val center = Offset(size.width * (.78f - drift * .15f), size.height * (.12f + drift * .12f))
        drawCircle(
            Brush.radialGradient(listOf(Color(0x554B3979), Color.Transparent), center, size.width * .65f),
            size.width * .65f, center
        )
    }
}

@Composable
private fun Header(screen: Screen, accent: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(screen.title, color = MainText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(screen.subtitle, color = MutedText, fontSize = 12.sp)
        }
        BrandMark(accent, Modifier.size(43.dp))
    }
}

@Composable
private fun BrandMark(accent: Color, modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "brand-pulse")
    val scale by pulse.animateFloat(.97f, 1.035f, infiniteRepeatable(tween(1700), RepeatMode.Reverse), label = "logo")
    Box(
        modifier.scale(scale).clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color.White, accent, Color(0xFF765BB7))))
            .border(1.dp, Color.White.copy(.4f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(27.dp)) {
            val w = size.width
            drawCircle(Color(0xFF21182E), w * .42f, style = Stroke(w * .075f))
            drawArc(Color(0xFF21182E), 205f, 250f, false, style = Stroke(w * .09f, cap = StrokeCap.Round))
            drawLine(Color(0xFF21182E), Offset(w * .5f, w * .15f), Offset(w * .5f, w * .85f), w * .075f, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    padding: androidx.compose.ui.unit.Dp = 17.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(23.dp))
            .background(Brush.linearGradient(listOf(Color(0xEF242635), Color(0xDD151722))))
            .border(1.dp, GlassBorder, RoundedCornerShape(23.dp))
            .padding(padding),
        content = content
    )
}

@Composable
private fun BottomNavigation(selected: Screen, accent: Color, onSelect: (Screen) -> Unit) {
    val tabs = listOf(Screen.Home, Screen.Wifi, Screen.Devices, Screen.Files, Screen.More)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp))
            .background(Color(0xE91B1D2A))
            .border(1.dp, GlassBorder, RoundedCornerShape(23.dp))
            .padding(horizontal = 3.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val active = selected == tab || (tab == Screen.More && selected in listOf(Screen.Firmware, Screen.Logs, Screen.Settings))
            val tint by animateColorAsState(if (active) accent else MutedText, tween(180), label = "tab-tint")
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
                    .background(if (active) accent.copy(alpha = .12f) else Color.Transparent)
                    .clickable { onSelect(tab) }.padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(tab.icon, null, tint = tint, modifier = Modifier.size(20.dp))
                Text(tab.title, color = if (active) MainText else MutedText, fontSize = 9.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ScreenContent(
    screen: Screen,
    accent: Color,
    logs: List<String>,
    showHints: Boolean,
    mintTheme: Boolean,
    reduceMotion: Boolean,
    onNavigate: (Screen) -> Unit,
    onMintTheme: (Boolean) -> Unit,
    onReduceMotion: (Boolean) -> Unit,
    onShowHints: (Boolean) -> Unit,
    onClearLogs: () -> Unit,
    context: Context
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(13.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        when (screen) {
            Screen.Home -> {
                item { DeviceHero(accent, onNavigate) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickStat("DEVICE", "Not connected", Icons.Default.Memory, Modifier.weight(1f), accent)
                        QuickStat("APP", "Ready", Icons.Default.CheckCircle, Modifier.weight(1f), accent)
                    }
                }
                item { SectionTitle("DEVICE TOOLS") }
                item { ToolCard("Wi-Fi overview", "See your phone's current network state", Icons.Default.Wifi, accent) { onNavigate(Screen.Wifi) } }
                item { ToolCard("Firmware releases", "Open official Bruce firmware releases", Icons.Default.SystemUpdate, accent) { onNavigate(Screen.Firmware) } }
                if (showHints) item { HintCard(accent) }
            }
            Screen.Wifi -> {
                item { SectionTitle("PHONE NETWORK") }
                item { NetworkStatusCard(context, accent) }
                item { InfoCard("Device Wi-Fi", "T-Embed wireless details require a supported device connection. This page currently reports only the Android phone's network state.", Icons.Default.Router, accent) }
            }
            Screen.Devices -> {
                item { SectionTitle("CONNECTION METHODS") }
                item { DeviceTransportCard("Bluetooth LE", "Device discovery and connection", Icons.Default.Bluetooth, accent) }
                item { DeviceTransportCard("USB OTG", "Wired connection using a data-capable cable", Icons.Default.Usb, accent) }
                item { InfoCard("Compatibility", "T-Embed and other Bruce boards need a verified communication protocol before live device controls can be enabled.", Icons.Default.Memory, accent) }
                item { InfoCard("Connection state", "No hardware connection is active. The app will not display simulated battery or firmware data.", Icons.Default.LinkOff, accent) }
            }
            Screen.Files -> {
                item { SectionTitle("STORAGE") }
                item { InfoCard("Phone files", "Use your Android file manager to browse local files. Bruce device storage is not mounted in this build.", Icons.Default.FolderOpen, accent) }
                item { InfoCard("Device files", "Remote browsing and file transfer are not available until a verified, supported device connection exists.", Icons.Default.FolderOff, accent) }
            }
            Screen.More -> {
                item { SectionTitle("MORE FROM BRUCE MOBILE") }
                item { ToolCard("Firmware", "Official releases and update information", Icons.Default.SystemUpdate, accent) { onNavigate(Screen.Firmware) } }
                item { ToolCard("Activity log", "See actions performed inside this app", Icons.Default.Terminal, accent) { onNavigate(Screen.Logs) } }
                item { ToolCard("Settings", "Theme, motion and display preferences", Icons.Default.Tune, accent) { onNavigate(Screen.Settings) } }
                item { ToolCard("About Bruce Mobile", "App information and project links", Icons.Default.Info, accent) { openExternal(context, "https://github.com/dotch1r/BruceMobile") } }
            }
            Screen.Firmware -> {
                item { SectionTitle("FIRMWARE CENTER") }
                item { InfoCard("Official Bruce releases", "Open the official Bruce firmware release page to review available builds and supported hardware.", Icons.Default.Verified, accent) }
                item { PrimaryAction("View official releases", accent) { openExternal(context, RELEASES_URL) } }
                item { InfoCard("Installation", "This companion app does not flash firmware. Always follow the official device-specific installation instructions.", Icons.Default.Security, accent) }
            }
            Screen.Logs -> {
                item { Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LOCAL APP ACTIVITY", color = MutedText, fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClearLogs) { Text("Clear", color = accent) }
                } }
                if (logs.isEmpty()) item { InfoCard("No activity yet", "Actions inside the app will appear here.", Icons.Default.Article, accent) }
                items(logs) { entry -> LogRow(entry, accent) }
            }
            Screen.Settings -> {
                item { SectionTitle("APPEARANCE") }
                item { SettingSwitch("Mint accent", "Switch between lilac and mint highlights", mintTheme, accent, onMintTheme) }
                item { SettingSwitch("Reduce motion", "Use simpler page transitions", reduceMotion, accent, onReduceMotion) }
                item { SettingSwitch("Helpful hints", "Show tips on the dashboard", showHints, accent, onShowHints) }
                item { InfoCard("Privacy", "Settings and activity shown here stay local to this app session. No device telemetry is being collected.", Icons.Default.Shield, accent) }
                item { PrimaryAction("Open project on GitHub", accent) { openExternal(context, "https://github.com/dotch1r/BruceMobile") } }
            }
        }
    }
}

@Composable
private fun DeviceHero(accent: Color, onNavigate: (Screen) -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("BRUCE DEVICE", color = MutedText, fontSize = 10.sp, letterSpacing = 2.sp)
                Text("Your hardware hub", color = MainText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Connect and manage compatible boards", color = MutedText, fontSize = 11.sp)
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(Color(0xFFFFB86F), CircleShape))
                    Spacer(Modifier.width(7.dp))
                    Text("NOT CONNECTED", color = Color(0xFFFFC58F), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { onNavigate(Screen.Devices) },
                    colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = .2f), contentColor = MainText),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 9.dp)
                ) {
                    Icon(Icons.Default.Cable, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Device manager", fontSize = 11.sp)
                }
            }
            DeviceIllustration(accent, Modifier.width(112.dp).height(142.dp))
        }
    }
}

@Composable
private fun DeviceIllustration(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(Color(0xFF090A11), Offset(w * .13f, h * .04f), androidx.compose.ui.geometry.Size(w * .74f, h * .91f), androidx.compose.ui.geometry.CornerRadius(w * .13f))
        drawRoundRect(Brush.linearGradient(listOf(Color(0xFF373044), Color(0xFF171925))), Offset(w * .17f, h * .07f), androidx.compose.ui.geometry.Size(w * .66f, h * .85f), androidx.compose.ui.geometry.CornerRadius(w * .11f))
        drawRoundRect(Color(0xFF111622), Offset(w * .24f, h * .18f), androidx.compose.ui.geometry.Size(w * .52f, h * .39f), androidx.compose.ui.geometry.CornerRadius(w * .035f))
        drawCircle(accent.copy(alpha = .9f), w * .045f, Offset(w * .5f, h * .35f))
        drawCircle(Color(0xFF5A5268), w * .055f, Offset(w * .34f, h * .68f))
        drawCircle(Color(0xFF5A5268), w * .055f, Offset(w * .5f, h * .68f))
        drawCircle(Color(0xFF5A5268), w * .055f, Offset(w * .66f, h * .68f))
        drawRoundRect(accent.copy(alpha = .35f), Offset(w * .34f, h * .81f), androidx.compose.ui.geometry.Size(w * .32f, h * .025f), androidx.compose.ui.geometry.CornerRadius(8f))
    }
}

@Composable
private fun QuickStat(title: String, value: String, icon: ImageVector, modifier: Modifier, accent: Color) {
    GlassCard(modifier, 14.dp) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(7.dp))
        Text(title, color = MutedText, fontSize = 9.sp, letterSpacing = 1.sp)
        Text(value, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = MutedText, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.7.sp, modifier = Modifier.padding(start = 3.dp, top = 4.dp))
}

@Composable
private fun ToolCard(title: String, subtitle: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), 15.dp) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MutedText, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MutedText)
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String, icon: ImageVector, accent: Color) {
    GlassCard(Modifier.fillMaxWidth(), 15.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = MutedText, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun DeviceTransportCard(title: String, subtitle: String, icon: ImageVector, accent: Color) {
    GlassCard(Modifier.fillMaxWidth(), 15.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = MutedText, fontSize = 11.sp)
            }
            Text("NOT CONNECTED", color = Color(0xFFFFC58F), fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NetworkStatusCard(context: Context, accent: Color) {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork
    val capabilities = network?.let { manager.getNetworkCapabilities(it) }
    val label = when {
        capabilities == null -> "Offline"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi connected"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data connected"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet connected"
        else -> "Connected"
    }
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Wifi, null, tint = accent, modifier = Modifier.size(25.dp))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("Android phone network", color = MutedText, fontSize = 11.sp)
                Text(label, color = MainText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(9.dp).background(if (capabilities == null) Color(0xFFFFB86F) else Mint, CircleShape))
        }
        Spacer(Modifier.height(8.dp))
        Text("This is your phone's network status, not the Bruce board's Wi-Fi status.", color = MutedText, fontSize = 11.sp)
    }
}

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = MutedText, fontSize = 11.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF171020), checkedTrackColor = accent)
            )
        }
    }
}

@Composable
private fun PrimaryAction(label: String, accent: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = .2f), contentColor = MainText),
        shape = RoundedCornerShape(15.dp),
        contentPadding = PaddingValues(15.dp)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(7.dp))
        Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun LogRow(entry: String, accent: Color) {
    GlassCard(Modifier.fillMaxWidth(), 13.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).background(accent, CircleShape))
            Spacer(Modifier.width(10.dp))
            Text(entry, color = MainText, fontSize = 12.sp)
        }
    }
}

@Composable
private fun HintCard(accent: Color) {
    GlassCard(Modifier.fillMaxWidth(), 15.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Lightbulb, null, tint = accent)
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Quick tip", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Use Device Manager to review the available connection methods and board compatibility.", color = MutedText, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
    }
}

private fun openExternal(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

