package com.dotch1r.brucemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.using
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080910)
private val SurfaceA = Color(0xFF151722)
private val SurfaceB = Color(0xFF1D2030)
private val TextMain = Color(0xFFF6F4FF)
private val TextMuted = Color(0xFFB9B8C9)
private val Accent = Color(0xFFC7A6FF)
private val AccentBlue = Color(0xFF8DAEFF)
private val BorderGlass = Color(0x38FFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 9, 16)
        window.navigationBarColor = android.graphics.Color.rgb(8, 9, 16)
        setContent { BruceMobileApp() }
    }
}

private enum class Screen(val title: String, val icon: ImageVector, val subtitle: String) {
    Dashboard("Dashboard", Icons.Default.Dashboard, "Your device at a glance"),
    Wifi("Wi-Fi", Icons.Default.Wifi, "Wireless connection overview"),
    Devices("Devices", Icons.Default.Memory, "Hardware and connection options"),
    Files("File manager", Icons.Default.Folder, "Browse device storage"),
    Firmware("Firmware", Icons.Default.SystemUpdate, "Versions and update center"),
    Logs("System logs", Icons.Default.Terminal, "Diagnostics and event history"),
    Settings("Settings", Icons.Default.Tune, "Make Bruce Mobile yours")
}

@Composable
private fun BruceMobileApp() {
    var selected by remember { mutableStateOf(Screen.Dashboard) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Background, surface = SurfaceA, primary = Accent,
        onBackground = TextMain, onSurface = TextMain,
        onPrimary = Color(0xFF171020), secondary = AccentBlue
    )) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Background)
        ) {
            AmbientBackground()
            if (maxWidth >= 720.dp) {
                Row(Modifier.fillMaxSize().padding(22.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    GlassSurface(Modifier.width(238.dp).fillMaxHeight(), radius = 30.dp) {
                        Column(Modifier.fillMaxSize().padding(18.dp)) {
                            BrandBlock()
                            Spacer(Modifier.height(30.dp))
                            Text("WORKSPACE", color = TextMuted, fontSize = 10.sp, letterSpacing = 2.sp)
                            Spacer(Modifier.height(12.dp))
                            Screen.entries.forEach { screen ->
                                NavigationItem(screen, selected == screen) { selected = screen }
                            }
                            Spacer(Modifier.weight(1f))
                            AppVersionCard()
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        TopBar(selected)
                        Spacer(Modifier.height(18.dp))
                        AnimatedContent(
                            targetState = selected,
                            modifier = Modifier.weight(1f),
                            transitionSpec = {
                                (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 18 })
                                    .togetherWith(fadeOut(tween(140)))
                                    .using(SizeTransform(clip = false))
                            },
                            label = "screen"
                        ) { page -> PageContent(page, Modifier.fillMaxSize()) }
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(horizontal = 17.dp, vertical = 16.dp)) {
                    TopBar(selected)
                    Spacer(Modifier.height(16.dp))
                    AnimatedContent(
                        targetState = selected,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 20 })
                                .togetherWith(fadeOut(tween(130)))
                                .using(SizeTransform(clip = false))
                        },
                        label = "mobile-screen"
                    ) { page -> PageContent(page, Modifier.fillMaxSize()) }
                    Spacer(Modifier.height(12.dp))
                    GlassSurface(Modifier.fillMaxWidth(), radius = 24.dp) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(Screen.Dashboard, Screen.Wifi, Screen.Devices, Screen.Files, Screen.Settings)
                                .forEach { NavigationItemCompact(it, selected == it) { selected = it } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbientBackground() {
    val transition = rememberInfiniteTransition(label = "ambient")
    val drift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(brush = Brush.linearGradient(
            listOf(Color(0xFF111322), Background, Color(0xFF10101B)),
            start = Offset.Zero, end = Offset(size.width, size.height)
        ))
        val x = size.width * (0.72f - drift * 0.12f)
        val y = size.height * (0.12f + drift * 0.13f)
        drawCircle(Brush.radialGradient(listOf(Color(0x444F397B), Color.Transparent), center = Offset(x, y), radius = size.width * .58f),
            radius = size.width * .58f, center = Offset(x, y))
        drawCircle(Brush.radialGradient(listOf(Color(0x222D6382), Color.Transparent), center = Offset(size.width * .08f, size.height * .82f), radius = size.width * .46f),
            radius = size.width * .46f, center = Offset(size.width * .08f, size.height * .82f))
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "brand-pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.96f, targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1900), RepeatMode.Reverse),
        label = "logo-scale"
    )
    Box(
        modifier.scale(scale).size(52.dp).clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFE2D2FF), Accent, Color(0xFF8465C9))))
            .border(1.dp, Color.White.copy(.48f), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(31.dp)) {
            val w = size.width
            val h = size.height
            drawCircle(Color(0xFF21182E), radius = w * .42f, style = Stroke(width = w * .075f))
            drawArc(Color(0xFF21182E), 205f, 250f, false, style = Stroke(width = w * .09f, cap = StrokeCap.Round))
            drawLine(Color(0xFF21182E), Offset(w * .5f, h * .16f), Offset(w * .5f, h * .84f), w * .075f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF21182E), radius = w * .09f, center = Offset(w * .5f, h * .5f))
        }
    }
}

@Composable
private fun BrandBlock() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BrandMark()
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text("BRUCE", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.4.sp)
            Text("MOBILE", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        }
    }
}

@Composable
private fun TopBar(screen: Screen) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(screen.title, color = TextMain, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text(screen.subtitle, color = TextMuted, fontSize = 12.sp)
        }
        Box(
            Modifier.size(43.dp).clip(CircleShape)
                .background(Color(0xFF1B1D2B))
                .border(1.dp, BorderGlass, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            BrandMark(Modifier.size(31.dp))
        }
    }
}

@Composable
private fun GlassSurface(
    modifier: Modifier = Modifier,
    radius: androidx.compose.ui.unit.Dp = 26.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(radius))
            .background(Brush.linearGradient(listOf(Color(0xE6242735), Color(0xD9141722))))
            .border(1.dp, BorderGlass, RoundedCornerShape(radius)),
        content = content
    )
}

@Composable
private fun NavigationItem(screen: Screen, active: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsStateCompat(if (active) Accent else TextMuted)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(15.dp))
            .background(if (active) Color(0x332D2742) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Icon(screen.icon, null, tint = tint, modifier = Modifier.size(19.dp))
        Text(screen.title, color = if (active) TextMain else TextMuted, fontSize = 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
        if (active) {
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(5.dp).background(Accent, CircleShape))
        }
    }
}

@Composable
private fun animateColorAsStateCompat(target: Color): State<Color> =
    androidx.compose.animation.animateColorAsState(target, tween(220), label = "nav-color")

@Composable
private fun NavigationItemCompact(screen: Screen, active: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(screen.icon, null, tint = if (active) Accent else TextMuted, modifier = Modifier.size(19.dp))
        Text(screen.title, color = if (active) TextMain else TextMuted, fontSize = 9.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppVersionCard() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
            .background(Color(0x331C2030)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BrandMark()
        Column {
            Text("BRUCE MOBILE", color = TextMain, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("v0.2.0  •  UI refresh", color = TextMuted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun PageContent(screen: Screen, modifier: Modifier = Modifier) {
    LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 12.dp)) {
        when (screen) {
            Screen.Dashboard -> {
                item { HeroDeviceCard() }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard("BATTERY", "—", "Waiting for device", Icons.Default.BatteryChargingFull, Modifier.weight(1f))
                        MetricCard("FIRMWARE", "—", "Not detected", Icons.Default.Memory, Modifier.weight(1f))
                    }
                }
                item { SectionLabel("QUICK OVERVIEW") }
                item { InfoCard("Connection status", "No device session is active. Choose a supported connection method from Device Manager.", Icons.Default.LinkOff) }
                item { InfoCard("Your data stays yours", "Device details and diagnostics will be shown only when a real supported connection is available.", Icons.Default.Shield) }
            }
            Screen.Wifi -> {
                item { PageIntro("Wireless overview", "Network details will appear when a supported device session is available.", Icons.Default.Wifi) }
                item { InfoCard("Device network", "No device connected", Icons.Default.Router) }
                item { InfoCard("Connection security", "This screen does not connect to or scan nearby networks.", Icons.Default.Lock) }
            }
            Screen.Devices -> {
                item { PageIntro("Connect your hardware", "Connection options are shown here. Live protocol support is not enabled in this build.", Icons.Default.Devices) }
                item { TransportCard("Bluetooth LE", "Wireless device discovery", Icons.Default.Bluetooth, "NOT AVAILABLE YET") }
                item { TransportCard("USB OTG", "Wired connection through a compatible data cable", Icons.Default.Usb, "NOT AVAILABLE YET") }
                item { InfoCard("Supported boards", "T-Embed CC1101 and other Bruce-compatible boards require per-device compatibility validation.", Icons.Default.Memory) }
            }
            Screen.Files -> {
                item { PageIntro("Device storage", "File browsing becomes available only after a verified device connection.", Icons.Default.FolderOpen) }
                item { EmptyState(Icons.Default.FolderOff, "Nothing mounted", "Connect a supported device to view its available storage.") }
            }
            Screen.Firmware -> {
                item { PageIntro("Firmware center", "Review firmware information and release readiness.", Icons.Default.SystemUpdate) }
                item { InfoCard("Installed version", "No device firmware version has been read.", Icons.Default.Info) }
                item { InfoCard("Update safety", "Firmware installation is not enabled. Compatibility and image integrity must be verified first.", Icons.Default.VerifiedUser) }
            }
            Screen.Logs -> {
                item { PageIntro("Diagnostics", "Connection and application events will be collected here.", Icons.Default.Terminal) }
                item { EmptyState(Icons.Default.Article, "No log entries", "There are no device logs because no device session is active.") }
            }
            Screen.Settings -> {
                item { PageIntro("Personalize your workspace", "A calmer interface with clear contrast and subtle motion.", Icons.Default.Tune) }
                item { InfoCard("Appearance", "Midnight glass • Lilac accent • High-contrast typography", Icons.Default.Palette) }
                item { InfoCard("Privacy", "No device information is collected in the background by this preview.", Icons.Default.Security) }
                item { InfoCard("About Bruce Mobile", "Version 0.2.0 • Built for Bruce-compatible hardware", Icons.Default.Info) }
            }
        }
    }
}

@Composable
private fun HeroDeviceCard() {
    GlassSurface(Modifier.fillMaxWidth(), radius = 29.dp) {
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x554D3A78), Color.Transparent)),
                    radius = size.width * .62f,
                    center = Offset(size.width * .93f, size.height * .1f)
                )
            }
            Column(Modifier.padding(21.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("YOUR HARDWARE", color = TextMuted, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Ready when you are", color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("T-Embed CC1101 • Device profile", color = TextMuted, fontSize = 12.sp)
                    }
                    BrandMark(Modifier.size(1.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusDot()
                    Spacer(Modifier.width(8.dp))
                    Text("NOT CONNECTED", color = Color(0xFFFFC58F), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.weight(1f))
                    Text("LIVE DATA UNAVAILABLE", color = TextMuted, fontSize = 8.sp, letterSpacing = .8.sp)
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                        .background(Color(0xFF302742)).padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Cable, null, tint = Accent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Open Device Manager", color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusDot() {
    val transition = rememberInfiniteTransition(label = "status")
    val alpha by transition.animateFloat(0.35f, 1f,
        infiniteRepeatable(tween(950), RepeatMode.Reverse), label = "status-alpha")
    Box(Modifier.size(8.dp).background(Color(0xFFFFB86F).copy(alpha = alpha), CircleShape))
}

@Composable
private fun MetricCard(title: String, value: String, detail: String, icon: ImageVector, modifier: Modifier) {
    GlassSurface(modifier, radius = 22.dp) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = Accent, modifier = Modifier.size(19.dp))
            Text(title, color = TextMuted, fontSize = 9.sp, letterSpacing = 1.1.sp)
            Text(value, color = TextMain, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = TextMuted, fontSize = 10.sp, maxLines = 2)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = TextMuted, fontSize = 10.sp, letterSpacing = 1.8.sp,
        fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 3.dp, top = 4.dp))
}

@Composable
private fun PageIntro(title: String, description: String, icon: ImageVector) {
    GlassSurface(Modifier.fillMaxWidth(), radius = 24.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(47.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0x443B3155)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Accent, modifier = Modifier.size(23.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(description, color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String, icon: ImageVector) {
    GlassSurface(Modifier.fillMaxWidth(), radius = 22.dp) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp))
                .background(Color(0x44362E4E)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Accent, modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(description, color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun TransportCard(title: String, subtitle: String, icon: ImageVector, state: String) {
    GlassSurface(Modifier.fillMaxWidth(), radius = 22.dp) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp))
                .background(Color(0x44362E4E)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Accent, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextMuted, fontSize = 11.sp)
            }
            Text(state, color = Color(0xFFFFC58F), fontSize = 8.sp, fontWeight = FontWeight.Bold,
                letterSpacing = .5.sp)
        }
    }
}

@Composable
private fun EmptyState(icon: ImageVector, title: String, description: String) {
    GlassSurface(Modifier.fillMaxWidth(), radius = 25.dp) {
        Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(Color(0x44362E4E)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Accent, modifier = Modifier.size(27.dp))
            }
            Text(title, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(description, color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}
