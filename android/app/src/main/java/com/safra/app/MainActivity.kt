package com.safra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

private const val API_BASE = "https://ipanext.yousifjiboori-dd5.workers.dev"
private val Ink = Color(0xFF0A1019)
private val Panel = Color(0xFF172333)
private val Lime = Color(0xFFC5F28B)
private val Muted = Color(0xFF9EADBF)

data class Channel(val name: String, val group: String, val url: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SafraApp() }
    }
}

@Composable
private fun SafraApp() {
    var mode by remember { mutableStateOf("choose") }
    var channels by remember { mutableStateOf<List<Channel>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var playlistUrl by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Channel?>(null) }
    var search by remember { mutableStateOf("") }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(mode, reloadKey) {
        if (mode != "choose" && channels.isEmpty()) {
            loading = true
            error = ""
            try {
                val result = withContext(Dispatchers.IO) { loadChannels(playlistUrl) }
                channels = result
                if (result.isEmpty()) error = "ماكو قنوات بالقائمة حالياً. تأكد من رابط قائمة القنوات."
            } catch (e: Exception) {
                error = "تعذر تحميل القنوات. تحقق من اتصال الإنترنت أو رابط القائمة."
            } finally { loading = false }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Lime, onPrimary = Ink,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            when (mode) {
                "choose" -> DeviceChoice(
                    onMobile = { mode = "mobile" },
                    onTv = { mode = "tv" }
                )
                else -> {
                    if (selected == null) {
                        ChannelHome(
                            tv = mode == "tv",
                            channels = channels,
                            loading = loading,
                            error = error,
                            search = search,
                            onSearch = { search = it },
                            onBack = { mode = "choose" },
                            onSelect = { selected = it },
                            playlistUrl = playlistUrl,
                            onPlaylistUrl = { playlistUrl = it },
                            onReload = { channels = emptyList(); reloadKey++ }
                        )
                    } else {
                        PlayerScreen(channel = selected!!, channels = channels,
                            onBack = { selected = null },
                            onNext = { selected = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceChoice(onMobile: () -> Unit, onTv: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("◈ الصافرة", color = Lime, fontSize = 38.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text("اختر نوع جهازك", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("راح نضبط الواجهة حسب طريقة استخدامك", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(30.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            DeviceCard("📱", "الجوال", "واجهة لمس سهلة وسريعة", Modifier.weight(1f), onMobile)
            DeviceCard("📺", "الشاشات", "واجهة كبيرة تدعم الريموت", Modifier.weight(1f), onTv)
        }
    }
}

@Composable
private fun DeviceCard(icon: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.fillMaxWidth().heightIn(min = 175.dp)
            .background(Panel, RoundedCornerShape(22.dp))
            .clickable { onClick() }.focusable().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(icon, fontSize = 42.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = Lime, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun ChannelHome(
    tv: Boolean, channels: List<Channel>, loading: Boolean, error: String,
    search: String, onSearch: (String) -> Unit, onBack: () -> Unit,
    onSelect: (Channel) -> Unit, playlistUrl: String, onPlaylistUrl: (String) -> Unit, onReload: () -> Unit
) {
    val shown = channels.filter { it.name.contains(search, true) || it.group.contains(search, true) }
    Column(Modifier.fillMaxSize().padding(if (tv) 28.dp else 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("◈ الصافرة", color = Lime, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("تغيير الجهاز") }
        }
        Text(if (tv) "مشاهدة على الشاشة" else "القنوات", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
            label = { Text("ابحث عن قناة أو مجموعة") }, singleLine = true
        )
        if (channels.isEmpty() && !loading) {
            OutlinedTextField(
                value = playlistUrl, onValueChange = onPlaylistUrl,
                modifier = Modifier.fillMaxWidth(), label = { Text("رابط قائمة M3U (اختياري)") },
                singleLine = true
            )
            Button(onClick = onReload, modifier = Modifier.padding(top = 6.dp)) { Text("تحميل القنوات") }
        }
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Lime)
            }
            shown.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (error.isNotBlank()) error else "ماكو قنوات مطابقة", color = Muted)
            }
            tv -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 190.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown.size) { i -> ChannelCard(shown[i], true) { onSelect(shown[i]) } }
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(top = 10.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shown) { channel -> ChannelCard(channel, false) { onSelect(channel) } }
            }
        }
    }
}

@Composable
private fun ChannelCard(channel: Channel, tv: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (tv) 100.dp else 76.dp)
            .background(Panel, RoundedCornerShape(16.dp))
            .clickable { onClick() }.focusable().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(if (tv) 54.dp else 42.dp).background(Color(0xFF26384B), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) { Text("▶", color = Lime, fontSize = 19.sp) }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, fontWeight = FontWeight.Bold, fontSize = if (tv) 19.sp else 16.sp)
            Text(channel.group, color = Muted, fontSize = 12.sp)
        }
        Text("مشاهدة", color = Lime, fontSize = 13.sp)
    }
}

@Composable
private fun PlayerScreen(channel: Channel, channels: List<Channel>, onBack: () -> Unit, onNext: (Channel) -> Unit) {
    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(channel.url) {
        player.setMediaItem(MediaItem.fromUri(channel.url))
        player.prepare()
        player.playWhenReady = true
    }
    Column(Modifier.fillMaxSize().padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("رجوع للقنوات") }
            Spacer(Modifier.width(12.dp))
            Text(channel.name, color = Lime, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        AndroidView(
            factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
            update = { it.player = player },
            modifier = Modifier.fillMaxWidth().weight(1f).background(Color.Black)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            channels.take(4).forEach { c ->
                TextButton(onClick = { onNext(c) }) { Text(c.name.take(16), maxLines = 1) }
            }
        }
    }
}

private fun loadChannels(customUrl: String): List<Channel> {
    val client = OkHttpClient()
    // Prefer the same enabled channel records already stored in the Safra D1 database.
    val apiRequest = Request.Builder().url("$API_BASE/api/player/channels").build()
    val apiText = client.newCall(apiRequest).execute().use { it.body?.string().orEmpty() }
    val apiJson = JSONObject(apiText)
    val stored = apiJson.optJSONArray("channels")
    if (apiJson.optBoolean("ok") && stored != null && stored.length() > 0) {
        val result = mutableListOf<Channel>()
        for (i in 0 until stored.length()) {
            val item = stored.optJSONObject(i) ?: continue
            val url = item.optString("url", "")
            if (url.startsWith("http://") || url.startsWith("https://")) {
                result.add(Channel(
                    item.optString("name", "قناة"),
                    item.optString("group", "عام"),
                    url
                ))
            }
        }
        if (result.isNotEmpty()) return result
    }

    // If no database channels are configured, preserve support for the existing external M3U setting.
    val configRequest = Request.Builder().url("$API_BASE/api/config").build()
    val configText = client.newCall(configRequest).execute().use { it.body?.string().orEmpty() }
    val config = JSONObject(configText)
    val configured = config.optJSONObject("channels")?.optString("url", "").orEmpty()
    val url = customUrl.ifBlank { configured }
    if (url.isBlank()) return emptyList()

    val request = Request.Builder().url(url).build()
    val text = client.newCall(request).execute().use { it.body?.string().orEmpty() }
    val result = mutableListOf<Channel>()
    var name = ""
    var group = "عام"
    text.lineSequence().forEach { line ->
        when {
            line.startsWith("#EXTINF", true) -> {
                name = line.substringAfterLast(',').trim().ifBlank { "قناة" }
                group = Regex("group-title=\\"([^\\"]*)\\"").find(line)?.groupValues?.getOrNull(1) ?: "عام"
            }
            line.isNotBlank() && !line.startsWith("#") && name.isNotBlank() -> {
                if (line.startsWith("http://") || line.startsWith("https://")) {
                    result.add(Channel(name, group, line.trim()))
                }
                name = ""
            }
        }
    }
    return result
}
