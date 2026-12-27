package com.weffly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09050D)
private val Panel = Color(0xFF1A0D22)
private val Panel2 = Color(0xFF25102F)
private val Purple = Color(0xFF9B00F5)
private val Muted = Color(0xFFB9A9C2)
private val White = Color(0xFFF8F4FA)

data class Channel(val league: String, val match: String, val time: String, val icon: String, val live: Boolean = false)

private val channels = listOf(
    Channel("Women's Korean V-League", "Soo Yeon vs Hyundai Hillstate", "SEDANG LIVE", "🏐", true),
    Channel("A-League Men", "Western Sydney Wanderers FC vs Newcastle", "27 Des 15:30", "⚽"),
    Channel("BRI Super League", "Bhayangkara Presisi vs Persik Kediri", "27 Des 15:30", "⚽"),
    Channel("A-League Men", "Adelaide United vs Central Coast Mariners", "27 Des 16:00", "⚽"),
    Channel("Scottish Premiership", "Rangers vs Hibernian", "27 Des 19:00", "⚽"),
    Channel("BRI Super League", "Bandung vs PSIM Yogyakarta", "27 Des 19:00", "⚽"),
    Channel("Premier League", "Coventry City vs Chelsea", "27 Des 22:00", "🏆"),
    Channel("AFC Champions League Elite", "Al Nassr vs Al Sadd", "27 Des 22:30", "🏆"),
    Channel("EFL Championship", "Millwall vs Wolves", "1 Jan 20:00", "⚽")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { WefflyApp() }
    }
}

@Composable
fun WefflyApp() {
    var selectedCategory by remember { mutableStateOf("Events") }
    var showSettings by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    var showVersion by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Channel?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple, onBackground = White, onSurface = White, onPrimary = White)) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            if (selected != null) {
                PlayerScreen(channel = selected!!, onBack = { selected = null })
            } else {
                Box(Modifier.weight(1f)) {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxWidth().height(205.dp).background(Color.Black), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PlayCircleOutline, null, tint = Purple, modifier = Modifier.size(54.dp))
                                Text("WEFFLY PLAYER", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                            }
                        }
                        Row(Modifier.fillMaxWidth().height(54.dp).background(Color(0xFF08060A)).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("WE", color = Color(0xFFB5FF45), fontSize = 22.sp, fontWeight = FontWeight.Black)
                            Text("FFLY", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.weight(1f))
                            if (search) {
                                OutlinedTextField(query, { query = it }, modifier = Modifier.weight(1f).height(48.dp), singleLine = true, placeholder = { Text("Cari saluran...", color = Muted) })
                            }
                            TextButton(onClick = { showCategories = true }) { Text(selectedCategory, color = White); Icon(Icons.Default.ArrowDropDown, null, tint = White) }
                            IconButton(onClick = { search = !search; if (!search) query = "" }) { Icon(Icons.Default.Search, null, tint = White) }
                            IconButton(onClick = { selectedCategory = "Favorit" }) { Icon(Icons.Default.FavoriteBorder, null, tint = White) }
                            IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, null, tint = White) }
                        }
                        LazyColumn(Modifier.weight(1f).padding(horizontal = 10.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            val shown = channels.filter { ((selectedCategory == "Events" || selectedCategory == "Sports" || selectedCategory == "Indonesia") && (query.isBlank() || it.league.contains(query, true) || it.match.contains(query, true))) || (selectedCategory == "Favorit" && favorites.contains(it.league + it.match)) }
                            items(shown) { channel ->
                                ChannelCard(channel, favorites.contains(channel.league + channel.match), onClick = { selected = channel }, onFavorite = {
                                    val key = channel.league + channel.match
                                    favorites = if (favorites.contains(key)) favorites - key else favorites + key
                                })
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF110818)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showVersion = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = White)) { Text("Gabung Komunitas", fontSize = 12.sp) }
                    Button(onClick = { showVersion = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Saweria", fontSize = 12.sp) }
                }
            }
        }
        if (showCategories) AlertDialog(onDismissRequest = { showCategories = false }, containerColor = Panel,
            title = { Text("Pilih Kategori", color = White, fontWeight = FontWeight.Bold) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Events" to "LIVE", "Indonesia" to "44", "Sports" to "108", "Kids" to "16", "Blockbuster" to "34", "Knowledge" to "25", "News" to "25", "Favorit" to favorites.size.toString()).forEach { (name, count) ->
                    Row(Modifier.fillMaxWidth().background(if (selectedCategory == name) Purple else Panel2, RoundedCornerShape(10.dp)).clickable { selectedCategory = name; showCategories = false }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, color = White, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Text(count, color = White, fontSize = 11.sp)
                    }
                }
            } }, confirmButton = { TextButton(onClick = { showCategories = false }) { Text("Batal", color = Muted) } })
        if (showSettings) SettingsDialog(onClose = { showSettings = false })
        if (showVersion) AlertDialog(onDismissRequest = { showVersion = false }, containerColor = Panel,
            title = { Text("ⓘ  WEFFLY 1.0.0", color = White, fontWeight = FontWeight.Bold) },
            text = { Text("WEFFLY — aplikasi streaming dan hiburan. Dukungan komunitas dan informasi pembaruan akan tersedia di sini.", color = Muted) },
            confirmButton = { TextButton(onClick = { showVersion = false }) { Text("Tutup", color = Purple) } })
    }
}

@Composable
fun ChannelCard(channel: Channel, favorite: Boolean, onClick: () -> Unit, onFavorite: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(11.dp)).clickable(onClick = onClick).padding(horizontal = 9.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(39.dp).background(Color(0xFF33203D), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) { Text(channel.icon, fontSize = 20.sp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.league, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(channel.match, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            if (channel.live) Text("SEDANG LIVE", color = Color(0xFFFF5B83), fontSize = 9.sp, fontWeight = FontWeight.Bold) else Text(channel.time, color = Muted, fontSize = 9.sp)
            IconButton(onClick = onFavorite, modifier = Modifier.size(26.dp)) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (favorite) Color(0xFFFF5B83) else Muted, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
fun PlayerScreen(channel: Channel, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Column(Modifier.weight(1f)) { Text(channel.league, color = White, fontWeight = FontWeight.Bold); Text(channel.match, color = Muted, fontSize = 11.sp) }
            IconButton(onClick = {}) { Icon(Icons.Default.Cast, null, tint = White) }
        }
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.PlayCircleOutline, null, tint = Purple, modifier = Modifier.size(64.dp))
                Text("Pilih sumber siaran yang tersedia", color = Muted, fontSize = 12.sp)
            }
        }
        Text("  ${channel.league}", color = White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        Text("  ${channel.match}", color = Muted, modifier = Modifier.padding(top = 5.dp))
        Spacer(Modifier.height(14.dp))
        Text("  Pemutar internal WEFFLY", color = Purple, fontSize = 12.sp)
    }
}

@Composable
fun SettingsDialog(onClose: () -> Unit) {
    var tab by remember { mutableStateOf("Tampilan & Tema") }
    val tabs = listOf("Tampilan & Tema", "Favorit & Kategori", "Pemutar Video", "Playlist & Cache", "Tentang")
    AlertDialog(onDismissRequest = onClose, containerColor = Panel, title = {
        Column {
            Text("⚙ Pengaturan Aplikasi", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("Tema, Bahasa, Mode UI, Favorit & Pemutar", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tabs.forEach { label ->
                    Box(Modifier.weight(1f).background(if (tab == label) Purple else Panel2, RoundedCornerShape(6.dp)).clickable { tab = label }.padding(vertical = 8.dp, horizontal = 3.dp), contentAlignment = Alignment.Center) {
                        Text(label, color = White, fontSize = 8.sp, maxLines = 2, lineHeight = 10.sp)
                    }
                }
            }
        }
    }, text = {
        Column(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            when (tab) {
                "Tampilan & Tema" -> {
                    SettingRow("MODE APLIKASI (BERLAKU DI SEMUA DEVICE: TV & HP)", "Mode Tampilan WEFFLY", "Pilih tampilan layar yang sesuai perangkat", "Mode Terbaru")
                    SettingRow("BAHASA APLIKASI", "Bahasa Antarmuka", "Sistem Android (selain Indonesia jadi Inggris)", "Sistem")
                    SettingRow("ORIENTASI LAYAR (HP / TABLET)", "Mode Layar & Rotasi", "Atur orientasi layar aplikasi", "Auto Rotate")
                    Text("TEMA WARNA APLIKASI (LIVE PREVIEW)", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Violet", "Purple Night", "Crimson", "Midnight").forEach { name ->
                            Box(Modifier.weight(1f).background(Panel2, RoundedCornerShape(8.dp)).clickable { }.padding(8.dp)) {
                                Column {
                                    Box(Modifier.fillMaxWidth().height(7.dp).background(Purple, CircleShape))
                                    Text(name, color = White, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
                "Favorit & Kategori" -> {
                    SettingRow("MANAJEMEN MENU MULTI-FAVORIT & KATEGORI", "Kelola Favorit", "Tambah, hapus, atau atur urutan favorit", "Buka")
                    SettingRow("", "Kelola Urutan Kategori", "Pindahkan urutan kategori", "Buka")
                    SettingRow("", "Tampilkan Favorit di Bar Kategori", "Tampilkan favorit dalam daftar", "Nonaktif")
                    SettingRow("BACKUP & RESTORE FAVORIT", "Backup ke Kode Cloud (HP / TV)", "Buat kode untuk memindahkan favorit", "Backup")
                    SettingRow("", "Restore dari Kode Cloud", "Pulihkan data favorit", "Restore")
                    SettingRow("", "Export File JSON (Google Drive / Lokal)", "Ekspor data kategori dan favorit", "Export")
                }
                "Pemutar Video" -> {
                    SettingRow("PEMUTAR & KUALITAS VIDEO", "Mode Decoder Video", "Pilih software atau hardware decoder", "Hardware")
                    SettingRow("", "Resolusi Video Bawaan", "Kualitas video awal yang digunakan", "Auto")
                    SettingRow("", "Aspek Rasio Layar", "Pengaturan rasio tampilan player", "Fit")
                    SettingRow("", "Mode Picture-in-Picture (PiP)", "Izinkan pemutar mengambang", "Otomatis")
                    SettingRow("", "Ingat Channel Terakhir saat Buka APK", "Lanjutkan channel terakhir", "Aktif")
                }
                "Playlist & Cache" -> {
                    SettingRow("PLAYLIST & PENYIMPANAN", "Sumber Playlist", "Kelola playlist yang ditambahkan", "Buka")
                    SettingRow("", "Bersihkan Cache", "Hapus data sementara aplikasi", "Bersihkan")
                }
                else -> {
                    SettingRow("TENTANG WEFFLY", "Versi Aplikasi", "WEFFLY 1.0.0", "Terbaru")
                    SettingRow("", "Kebijakan Privasi", "Informasi privasi aplikasi", "Buka")
                    SettingRow("", "Dukungan & Komunitas", "Hubungi komunitas WEFFLY", "Buka")
                }
            }
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Batal", color = Muted) } })
}

@Composable
fun SettingRow(section: String, title: String, desc: String, action: String) {
    Column(Modifier.fillMaxWidth().background(Panel2, RoundedCornerShape(8.dp)).padding(9.dp)) {
        if (section.isNotBlank()) Text(section, color = Color(0xFFC78BEA), fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(desc, color = Muted, fontSize = 9.sp)
            }
            Text(action + "  ›", color = White, fontSize = 9.sp, modifier = Modifier.background(Color(0xFF392044), RoundedCornerShape(6.dp)).padding(7.dp))
        }
    }
}
