package com.weffly.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.io.BufferedReader
import java.io.InputStreamReader

private val Bg = Color(0xFF09050D)
private val Panel = Color(0xFF1A0D22)
private val Panel2 = Color(0xFF281332)
private val Purple = Color(0xFF9B35D5)
private val Muted = Color(0xFFB9A9C2)
private val White = Color(0xFFF8F4FA)

data class Channel(val league: String, val match: String, val time: String, val live: Boolean = false, val streamUrl: String? = null)

private val sampleEvents = listOf(
    Channel("Women's Korean V-League", "Soo Yeon vs Hyundai Hillstate", "SEDANG LIVE", true),
    Channel("A-League Men", "Western Sydney Wanderers FC vs Newcastle", "27 Des 15:30"),
    Channel("BRI Super League", "Bhayangkara Presisi vs Persik Kediri", "27 Des 15:30"),
    Channel("A-League Men", "Adelaide United vs Central Coast Mariners", "27 Des 16:00"),
    Channel("Scottish Premiership", "Rangers vs Hibernian", "27 Des 19:00"),
    Channel("BRI Super League", "Bandung vs PSIM Yogyakarta", "27 Des 19:00"),
    Channel("Premier League", "Coventry City vs Chelsea", "27 Des 22:00"),
    Channel("AFC Champions League Elite", "Al Nassr vs Al Sadd", "27 Des 22:30")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { WefflyApp() }
    }
}

private fun readM3u(context: android.content.Context, uri: Uri): List<Channel> {
    val result = mutableListOf<Channel>()
    context.contentResolver.openInputStream(uri)?.use { stream ->
        val reader = BufferedReader(InputStreamReader(stream))
        var name = "Saluran"
        var group = "Playlist"
        reader.forEachLine { raw ->
            val line = raw.trim()
            if (line.startsWith("#EXTINF", true)) {
                val comma = line.lastIndexOf(',')
                if (comma >= 0 && comma < line.length - 1) name = line.substring(comma + 1).trim()
                group = Regex("group-title=\"([^\"]+)\"").find(line)?.groupValues?.get(1) ?: "Playlist"
            } else if (line.startsWith("http://", true) || line.startsWith("https://", true)) {
                result.add(Channel(group, name, "PLAYLIST", streamUrl = line))
                name = "Saluran"
            }
        }
    }
    return result
}

@Composable
fun WefflyApp() {
    val context = LocalContext.current
    var category by remember { mutableStateOf("Events") }
    var showSettings by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Channel?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    val imported = remember { mutableStateListOf<Channel>() }
    var message by remember { mutableStateOf("") }
    var showMessage by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val parsed = readM3u(context, uri)
                imported.clear()
                imported.addAll(parsed)
                category = "Playlist"
                message = if (parsed.isEmpty()) "Tidak ada URL saluran yang ditemukan." else parsed.size.toString() + " saluran berhasil dimuat."
            } catch (e: Exception) {
                message = "Gagal membaca playlist: " + (e.localizedMessage ?: "format tidak didukung")
            }
            showMessage = true
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Purple, onBackground = White, onSurface = White)) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            if (selected != null) {
                PlayerScreen(selected!!, { selected = null }, { picker.launch(arrayOf("*/*")) })
            } else {
                Box(Modifier.weight(1f)) {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxWidth().height(205.dp).background(Color.Black), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PlayCircleOutline, null, tint = Purple, modifier = Modifier.size(56.dp))
                                Text("WEFFLY STREAMING", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                                Text("Pilih saluran untuk mulai menonton", color = Muted, fontSize = 10.sp)
                            }
                        }
                        Row(Modifier.fillMaxWidth().height(58.dp).background(Color(0xFF100A14)).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("WE", color = Color(0xFFB5FF45), fontSize = 22.sp, fontWeight = FontWeight.Black)
                            Text("FFLY", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.weight(1f))
                            if (searchOpen) OutlinedTextField(query, { query = it }, Modifier.weight(1f).height(52.dp), singleLine = true, placeholder = { Text("Cari") })
                            IconButton(onClick = { showCategories = true }) { Icon(Icons.Default.Category, "Kategori", tint = White) }
                            IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) { Icon(Icons.Default.Search, "Cari", tint = White) }
                            IconButton(onClick = { category = "Favorit" }) { Icon(Icons.Default.Favorite, "Favorit", tint = White) }
                            IconButton(onClick = { picker.launch(arrayOf("*/*")) }) { Icon(Icons.Default.PlaylistAdd, "Impor playlist", tint = White) }
                            IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "Pengaturan", tint = White) }
                        }
                        val all = sampleEvents + imported
                        val shown = all.filter { item ->
                            val categoryMatch = when (category) {
                                "Favorit" -> favorites.contains(item.league + item.match)
                                "Playlist" -> imported.contains(item)
                                "Events", "Sports", "Indonesia" -> !imported.contains(item)
                                else -> false
                            }
                            categoryMatch && (query.isBlank() || item.league.contains(query, true) || item.match.contains(query, true))
                        }
                        if (shown.isEmpty()) {
                            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Default.LiveTv, null, tint = Muted, modifier = Modifier.size(42.dp))
                                Text("Belum ada saluran di kategori ini", color = White)
                                Text("Impor playlist M3U dari file yang kamu miliki.", color = Muted, fontSize = 11.sp)
                                Button(onClick = { picker.launch(arrayOf("*/*")) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Impor playlist") }
                            }
                        } else {
                            LazyColumn(Modifier.weight(1f).padding(horizontal = 10.dp), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                items(shown) { item ->
                                    val key = item.league + item.match
                                    ChannelCard(item, favorites.contains(key), { selected = item }) {
                                        favorites = if (favorites.contains(key)) favorites - key else favorites + key
                                    }
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF110818)).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { message = "Tautan komunitas belum dikonfigurasi."; showMessage = true }, Modifier.weight(1f)) { Icon(Icons.Default.Groups, null); Text("Komunitas") }
                    Button(onClick = { message = "Halaman dukungan belum dikonfigurasi."; showMessage = true }, Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Icon(Icons.Default.FavoriteBorder, null); Text("Dukungan") }
                }
            }
        }
        if (showCategories) AlertDialog(
            onDismissRequest = { showCategories = false }, containerColor = Panel,
            title = { Text("Pilih Kategori", color = White) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Events", "Indonesia", "Sports", "Kids", "Blockbuster", "Knowledge", "News", "Playlist", "Favorit").forEach { name ->
                    Row(Modifier.fillMaxWidth().background(if (category == name) Purple else Panel2, RoundedCornerShape(8.dp)).clickable { category = name; showCategories = false }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(when (name) {
                            "Playlist" -> Icons.Default.PlaylistPlay
                            "Favorit" -> Icons.Default.Favorite
                            "Kids" -> Icons.Default.ChildCare
                            "News" -> Icons.Default.Newspaper
                            "Knowledge" -> Icons.Default.School
                            "Blockbuster" -> Icons.Default.Movie
                            "Indonesia" -> Icons.Default.Flag
                            "Sports" -> Icons.Default.Sports
                            else -> Icons.Default.Event
                        }, null, tint = White)
                        Spacer(Modifier.width(10.dp))
                        Text(name, color = White, modifier = Modifier.weight(1f))
                        if (name == "Playlist") Text(imported.size.toString(), color = Muted)
                    }
                }
            } },
            confirmButton = { TextButton(onClick = { showCategories = false }) { Text("Tutup", color = Purple) } }
        )
        if (showSettings) SettingsDialog({ showSettings = false }, { picker.launch(arrayOf("*/*")) })
        if (showMessage) AlertDialog(onDismissRequest = { showMessage = false }, containerColor = Panel, title = { Text("Informasi", color = White) }, text = { Text(message, color = Muted) }, confirmButton = { TextButton(onClick = { showMessage = false }) { Text("OK", color = Purple) } })
    }
}

@Composable
fun ChannelCard(channel: Channel, favorite: Boolean, onClick: () -> Unit, onFavorite: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(11.dp)).clickable(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Panel2, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
            Icon(if (channel.streamUrl != null) Icons.Default.LiveTv else Icons.Default.SportsSoccer, null, tint = Purple, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.league, color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(channel.match, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(if (channel.live) "SEDANG LIVE" else channel.time, color = if (channel.live) Color(0xFFFF5B83) else Muted, fontSize = 9.sp)
            IconButton(onClick = onFavorite, Modifier.size(28.dp)) { Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (favorite) Color(0xFFFF5B83) else Muted, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
fun PlayerScreen(channel: Channel, onBack: () -> Unit, onImport: () -> Unit) {
    val context = LocalContext.current
    val player = remember(channel.streamUrl) {
        channel.streamUrl?.let { url -> ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(url)); prepare(); playWhenReady = true } }
    }
    DisposableEffect(player) { onDispose { player?.release() } }
    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(Modifier.fillMaxWidth().padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Column(Modifier.weight(1f)) {
                Text(channel.league, color = White, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(channel.match, color = Muted, fontSize = 11.sp)
            }
        }
        if (player != null) {
            AndroidView(factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } }, modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        } else {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PlayCircleOutline, null, tint = Purple, modifier = Modifier.size(60.dp))
                    Text("Saluran ini belum memiliki URL streaming.", color = Muted, fontSize = 12.sp)
                    Button(onClick = onImport, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Impor playlist") }
                }
            }
        }
        Text(channel.league, color = White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        Text("Pemutar WEFFLY • Media3 ExoPlayer", color = Purple, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        Text("Gunakan sumber siaran yang legal dan kamu punya izin akses.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun SettingsDialog(onClose: () -> Unit, onImport: () -> Unit) {
    var tab by remember { mutableStateOf("Tampilan") }
    var autoplay by remember { mutableStateOf(true) }
    var rememberLast by remember { mutableStateOf(true) }
    var theme by remember { mutableStateOf("Purple Night") }
    AlertDialog(
        onDismissRequest = onClose, containerColor = Panel,
        title = {
            Column {
                Text("Pengaturan WEFFLY", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Tampilan", "Pemutar", "Playlist", "Tentang").forEach { name ->
                        Box(Modifier.weight(1f).background(if (tab == name) Purple else Panel2, RoundedCornerShape(6.dp)).clickable { tab = name }.padding(8.dp), contentAlignment = Alignment.Center) {
                            Text(name, color = White, fontSize = 10.sp)
                        }
                    }
                }
            }
        },
        text = {
            Column(Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (tab) {
                    "Tampilan" -> {
                        Text("Tema warna", color = White)
                        listOf("Purple Night", "Crimson", "Midnight").forEach { name ->
                            Row(Modifier.fillMaxWidth().clickable { theme = name }.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (theme == name) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked, null, tint = Purple)
                                Spacer(Modifier.width(8.dp)); Text(name, color = White)
                            }
                        }
                    }
                    "Pemutar" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Putar otomatis", color = White, modifier = Modifier.weight(1f))
                            Switch(autoplay, { autoplay = it })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Ingat saluran terakhir", color = White, modifier = Modifier.weight(1f))
                            Switch(rememberLast, { rememberLast = it })
                        }
                        Text("Kontrol pemutar mendukung pause, seek, dan fullscreen.", color = Muted, fontSize = 11.sp)
                    }
                    "Playlist" -> {
                        Text("Impor file playlist M3U/M3U8 dari penyimpanan perangkat.", color = Muted, fontSize = 11.sp)
                        Button(onClick = onImport, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Icon(Icons.Default.FolderOpen, null); Text("Pilih playlist") }
                    }
                    else -> {
                        Text("WEFFLY 1.1.0", color = White, fontWeight = FontWeight.Bold)
                        Text("Pemutar streaming menggunakan Android Media3 ExoPlayer.", color = Muted, fontSize = 11.sp)
                        Text("Sumber siaran disediakan pengguna.", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Selesai", color = Purple) } }
    )
}
