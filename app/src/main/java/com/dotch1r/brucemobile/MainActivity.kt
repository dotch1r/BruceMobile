package com.dotch1r.brucemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090910)
private val Muted = Color(0xFFAAA9BC)
private val Lilac = Color(0xFFC5A8FF)
private val PanelTop = Color(0xD02D2A40)
private val PanelBottom = Color(0x92201E2D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BruceMobileApp() }
    }
}

private enum class Screen(val title: String, val icon: ImageVector) {
    Dashboard("Dashboard", Icons.Default.Dashboard),
    Wifi("Wi-Fi", Icons.Default.Wifi),
    Devices("Device Manager", Icons.Default.Devices),
    Files("File Manager", Icons.Default.Folder),
    Firmware("Firmware", Icons.Default.SystemUpdate),
    Logs("Logs", Icons.Default.Terminal),
    Settings("Settings", Icons.Default.Settings)
}

@Composable
private fun BruceMobileApp() {
    var selected by remember { mutableStateOf(Screen.Dashboard) }
    var demoConnected by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Color(0xFF171522), primary = Lilac,
        onBackground = Color.White, onSurface = Color.White
    )) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFF171326), Ink, Color(0xFF101821)))
            )
        ) {
            Box(Modifier.offset(x = maxWidth * .58f, y = 65.dp).size(190.dp)
                .blur(85.dp).background(Color(0x665F3CA5), CircleShape))
            Box(Modifier.offset(x = (-75).dp, y = 440.dp).size(180.dp)
                .blur(90.dp).background(Color(0x334A9EAD), CircleShape))

            if (maxWidth >= 720.dp) {
                Row(Modifier.fillMaxSize().padding(22.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    GlassPanel(Modifier.width(235.dp).fillMaxHeight()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Brand()
                            Spacer(Modifier.height(20.dp))
                            Screen.entries.forEach { item ->
                                SideItem(item, selected == item) { selected = item }
                            }
                            Spacer(Modifier.weight(1f))
                            Text("STAGE 1  •  PREVIEW", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        ScreenHeader(selected)
                        Spacer(Modifier.height(18.dp))
                        ScreenBody(selected, demoConnected, { demoConnected = it }, Modifier.weight(1f))
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 18.dp)) {
                    ScreenHeader(selected)
                    Spacer(Modifier.height(16.dp))
                    ScreenBody(selected, demoConnected, { demoConnected = it }, Modifier.weight(1f))
                    Spacer(Modifier.height(12.dp))
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly) {
                            listOf(Screen.Dashboard, Screen.Wifi, Screen.Devices, Screen.Files, Screen.Settings)
                                .forEach { item -> BottomItem(item, selected == item) { selected = item } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
        Box(Modifier.size(43.dp).clip(RoundedCornerShape(15.dp))
            .background(Brush.linearGradient(listOf(Lilac, Color(0xFF7755B7)))),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Waves, null, tint = Color(0xFF171222))
        }
        Column {
            Text("BRUCE", fontWeight = FontWeight.Black, letterSpacing = 2.sp, fontSize = 18.sp)
            Text("MOBILE", color = Lilac, letterSpacing = 3.sp, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ScreenHeader(screen: Screen) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(screen.title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Device companion  /  Stage 1", color = Muted, fontSize = 12.sp)
        }
        Box(Modifier.clip(CircleShape).background(Color(0x662A2639))
            .border(1.dp, Color.White.copy(.14f), CircleShape).padding(12.dp)) {
            Icon(Icons.Default.Bluetooth, null, tint = Lilac)
        }
    }
}

@Composable
private fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(25.dp))
        .background(Brush.linearGradient(listOf(PanelTop, PanelBottom)))
        .border(1.dp, Color.White.copy(.13f), RoundedCornerShape(25.dp)),
        content = content)
}

@Composable
private fun SideItem(screen: Screen, active: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
        .background(if (active) Color(0x443F345B) else Color.Transparent)
        .clickable(onClick = onClick).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(screen.icon, null, tint = if (active) Lilac else Muted)
        Text(screen.title, color = if (active) Color.White else Muted, fontSize = 13.sp)
    }
}

@Composable
private fun BottomItem(screen: Screen, active: Boolean, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)
        .padding(horizontal = 7.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(screen.icon, null, tint = if (active) Lilac else Muted, modifier = Modifier.size(20.dp))
        Text(screen.title, color = if (active) Lilac else Muted, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun ScreenBody(screen: Screen, connected: Boolean, setConnected: (Boolean) -> Unit,
                       modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp),
        contentPadding = PaddingValues(bottom = 8.dp)) {
        when (screen) {
            Screen.Dashboard -> {
                item {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("MY BRUCE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                                    Text("T-Embed CC1101", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                    Text("Demo device profile", color = Muted, fontSize = 12.sp)
                                }
                                Box(Modifier.size(54.dp).clip(CircleShape).background(Color(0x333D9B83)),
                                    contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Memory, null, tint = Color(0xFF8DE0BD),
                                        modifier = Modifier.size(28.dp))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ConnectionPill(connected)
                                Spacer(Modifier.weight(1f))
                                Text("SIMULATED DATA", color = Lilac, fontSize = 9.sp, letterSpacing = 1.sp)
                            }
                            Button(onClick = { setConnected(!connected) }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8064B8)),
                                shape = RoundedCornerShape(15.dp)) {
                                Icon(Icons.Default.BluetoothSearching, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (connected) "Disconnect demo" else "Simulate connection")
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard("BATTERY", "—", "Not available", Icons.Default.BatteryFull, Modifier.weight(1f))
                        MetricCard("FIRMWARE", "—", "Not detected", Icons.Default.Memory, Modifier.weight(1f))
                    }
                }
                item { InfoCard("Connection", "BLE and USB OTG transport modules will be integrated after protocol validation.", Icons.Default.Cable) }
                item { InfoCard("Device health", "Memory, storage and uptime will appear after a real device connection.", Icons.Default.MonitorHeart) }
            }
            Screen.Wifi -> {
                item { InfoCard("Network status", "No Bruce device connected. Network information will appear after a supported connection.", Icons.Default.Wifi) }
                item { InfoCard("Wireless link", "Wi-Fi device communication is planned. This preview does not scan or connect to networks.", Icons.Default.Router) }
            }
            Screen.Devices -> {
                item { InfoCard("Supported hardware", "Device profiles for T-Embed and other Bruce-compatible boards will be added after compatibility testing.", Icons.Default.Devices) }
                item { InfoCard("USB OTG", "Connect a supported board using a data-capable cable. USB host communication is not active in this preview.", Icons.Default.Usb) }
            }
            Screen.Files -> {
                item { InfoCard("Device storage", "No device mounted. File listing and ordinary file operations will be implemented after transport testing.", Icons.Default.FolderOpen) }
                item { InfoCard("Storage locations", "SD card and internal storage depend on the connected board and firmware configuration.", Icons.Default.SdStorage) }
            }
            Screen.Firmware -> {
                item { InfoCard("Firmware version", "Connect a device to read its reported firmware version. No update is started automatically.", Icons.Default.SystemUpdate) }
                item { InfoCard("Update verification", "Future releases will check board compatibility and firmware image integrity before installation.", Icons.Default.VerifiedUser) }
            }
            Screen.Logs -> {
                item { InfoCard("System logs", "Live device logs are not connected in Stage 1. App and connection diagnostics will be added later.", Icons.Default.Terminal) }
                item { InfoCard("Local privacy", "Diagnostics should remain on this device unless you explicitly export them.", Icons.Default.Lock) }
            }
            Screen.Settings -> {
                item { InfoCard("Appearance", "Liquid Glass inspired • Dark • Lilac accent", Icons.Default.Palette) }
                item { InfoCard("Connection preferences", "BLE and USB OTG support are planned. Permissions will be requested only when required.", Icons.Default.Tune) }
                item { InfoCard("About", "Bruce Mobile 0.1.0 • Stage 1 UI Foundation", Icons.Default.Info) }
            }
        }
    }
}

@Composable
private fun ConnectionPill(connected: Boolean) {
    Row(Modifier.clip(CircleShape)
        .background(if (connected) Color(0x333FAD82) else Color(0x33D69B62))
        .padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).background(
            if (connected) Color(0xFF83E0B1) else Color(0xFFFFC27C), CircleShape))
        Spacer(Modifier.width(7.dp))
        Text(if (connected) "DEMO CONNECTED" else "DISCONNECTED",
            fontSize = 9.sp, letterSpacing = 1.sp,
            color = if (connected) Color(0xFF9AE8C0) else Color(0xFFFFD09A))
    }
}

@Composable
private fun MetricCard(title: String, value: String, detail: String, icon: ImageVector,
                       modifier: Modifier = Modifier) {
    GlassPanel(modifier) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = Lilac)
            Text(title, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
            Text(value, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String, icon: ImageVector) {
    GlassPanel(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp))
                .background(Color(0x334D416A)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Lilac)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(description, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}
