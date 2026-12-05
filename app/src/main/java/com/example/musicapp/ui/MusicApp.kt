package com.example.musicapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musicapp.domain.model.Artwork
import com.example.musicapp.domain.model.Track
import com.example.musicapp.presentation.MusicViewModel
import com.example.musicapp.presentation.MusicTab
import com.example.musicapp.presentation.MusicUiState

private val Night = Color(0xFF10131B)
private val Surface = Color(0xFF1C202B)
private val SurfaceRaised = Color(0xFF242936)
private val TextPrimary = Color(0xFFF5F5F7)
private val TextMuted = Color(0xFF9A9FAB)
private val Lime = Color(0xFFD5FF55)

@Composable
fun MusicApp(viewModel: MusicViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(state.isPlayerOpen) { viewModel.closePlayer() }
    Box(Modifier.fillMaxSize().background(Night).windowInsetsPadding(WindowInsets.systemBars)) {
        when {
            state.isPlayerOpen -> PlayerScreen(state, viewModel)
            state.tab == MusicTab.HOME -> HomeScreen(state, viewModel)
            state.tab == MusicTab.EXPLORE -> ExploreScreen(state, viewModel)
            else -> LibraryScreen(state, viewModel)
        }
    }
}

@Composable
private fun HomeScreen(state: MusicUiState, vm: MusicViewModel) {
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {
            item { HomeGreeting { vm.navigate(MusicTab.EXPLORE) } }
            item { FeaturedCard(state.featuredTrack, vm) }
            item {
                MusicSection("Made for you", "›", onAction = { vm.navigate(MusicTab.EXPLORE) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MoodCard("Chill Mix", "Fresh vibe for you", Artwork.CHILL, Modifier.width(142.dp)) { vm.exploreMood("Chill") }
                        MoodCard("Travel Mode", "For the next journey", Artwork.TRAVEL, Modifier.width(142.dp)) { vm.exploreMood("Feel good") }
                        MoodCard("Focus Flow", "Find your headspace", Artwork.FOCUS, Modifier.width(142.dp)) { vm.exploreMood("Focus") }
                    }
                }
            }
            item {
                MusicSection("Recently played", "›", onAction = { vm.navigate(MusicTab.EXPLORE) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.catalog.recentlyPlayedIds.mapNotNull(state::track).forEach { track ->
                            ArtworkCard(track.artwork, Modifier.size(72.dp), shape = 13.dp) { vm.playTrack(track.id); vm.openPlayer() }
                        }
                    }
                }
            }
        }
        MiniPlayer(state, vm)
        BottomNavigation(state.tab, vm::navigate)
    }
}

@Composable
private fun HomeGreeting(onExplore: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ArtworkCard(Artwork.PORTRAIT, Modifier.size(40.dp), shape = 50.dp, clickable = false) {}
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Hello, Rebecca 👋", color = TextMuted, fontSize = 13.sp)
            Row {
                Text("Find your ", color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("wave", color = Lime, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
        }
        IconButton("⌕", "Search music", onClick = onExplore)
    }
}

@Composable
private fun FeaturedCard(track: Track, vm: MusicViewModel) {
    Box(Modifier.fillMaxWidth().height(192.dp).clip(RoundedCornerShape(20.dp))) {
        ArtworkCard(track.artwork, Modifier.fillMaxSize(), shape = 20.dp, clickable = false) {}
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA090A13)))))
        Column(Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 17.dp)) {
            Text("FEATURED PLAYLIST", color = Color.White.copy(alpha = .77f), fontSize = 9.sp, letterSpacing = 1.1.sp)
            Spacer(Modifier.height(5.dp))
            Text(track.title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Your late-night soundtrack", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(15.dp).size(42.dp).clip(CircleShape).background(Lime).clickable { vm.playTrack(track.id); vm.openPlayer() }, Alignment.Center) {
            Text("▶", color = Night, fontSize = 17.sp)
        }
    }
}

@Composable
private fun MusicSection(title: String, action: String, onAction: () -> Unit, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(action, color = TextMuted, fontSize = 26.sp, modifier = Modifier.clickable(onClick = onAction))
        }
        content()
    }
}

@Composable
private fun MoodCard(title: String, subtitle: String, artwork: Artwork, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.height(132.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)) {
        ArtworkCard(artwork, Modifier.fillMaxSize(), shape = 16.dp, clickable = false) {}
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000)))))
        Column(Modifier.align(Alignment.BottomStart).padding(11.dp)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.White.copy(alpha = .72f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ExploreScreen(state: MusicUiState, vm: MusicViewModel) {
    val genres = listOf("All", "Pop", "Electronic", "Indie", "Rock")
    val moods = listOf(
        Triple("Energy", "Fresh vibe for you", Artwork.ENERGY),
        Triple("Focus", "For the next journey", Artwork.FOCUS),
        Triple("Relax", "Slow down and breathe", Artwork.RELAX),
        Triple("Feel good", "A little more sunshine", Artwork.FEEL_GOOD)
    )
    val filtered = state.catalog.tracks.filter { track ->
        (state.selectedGenre == "All" || track.genre == state.selectedGenre) &&
            (state.selectedMood == null || track.mood.equals(state.selectedMood, ignoreCase = true)) &&
            (state.searchQuery.isBlank() || track.title.contains(state.searchQuery, true) || track.artist.contains(state.searchQuery, true))
    }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f), contentPadding = PaddingValues(top = 17.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item { Text("Explore", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 22.dp)) }
            item { SearchField(state.searchQuery, vm::updateSearch, vm::resetFilters, Modifier.padding(horizontal = 22.dp)) }
            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 22.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    genres.forEach { genre -> FilterChip(genre, state.selectedGenre == genre) { vm.selectGenre(genre) } }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    SectionHeading("Your moods", "›") { vm.selectMood(null) }
                    Column(Modifier.padding(horizontal = 22.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        moods.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                row.forEach { (title, subtitle, art) ->
                                    MoodCard(title, subtitle, art, Modifier.weight(1f).height(124.dp)) { vm.selectMood(if (state.selectedMood == title) null else title) }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item { SectionHeading("Trending now", "›") { vm.resetFilters() } }
            if (filtered.isEmpty()) item { Text("No tracks found. Try another search.", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 22.dp)) }
            items(filtered, key = { it.id }) { track -> TrackRow(track, track.id in state.likedTrackIds, vm) }
        }
        MiniPlayer(state, vm)
        BottomNavigation(state.tab, vm::navigate)
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onAction: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(action, color = TextMuted, fontSize = 24.sp, modifier = Modifier.clickable(onClick = onAction))
    }
}

@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit, onReset: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(14.dp)).background(SurfaceRaised).padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("⌕", color = TextMuted, fontSize = 24.sp)
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) Text("Songs or artists", color = TextMuted.copy(alpha = .75f), fontSize = 13.sp)
            BasicTextField(value = query, onValueChange = onQuery, singleLine = true, textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary), modifier = Modifier.fillMaxWidth())
        }
        Text(if (query.isBlank()) "☷" else "×", color = TextMuted, fontSize = 18.sp, modifier = Modifier.clickable(onClick = onReset).padding(start = 8.dp))
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.clip(CircleShape).background(if (selected) Lime else SurfaceRaised).clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 8.dp)) {
        Text(label, color = if (selected) Night else TextPrimary.copy(alpha = .86f), fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun TrackRow(track: Track, liked: Boolean, vm: MusicViewModel) {
    Row(
        Modifier.fillMaxWidth().clickable { vm.playTrack(track.id); vm.openPlayer() }.padding(horizontal = 22.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArtworkCard(track.artwork, Modifier.size(56.dp), shape = 12.dp, clickable = false) {}
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = TextMuted, fontSize = 11.sp, maxLines = 1)
        }
        Text(if (liked) "♥" else "♡", color = if (liked) Lime else TextMuted, fontSize = 20.sp, modifier = Modifier.clickable { vm.toggleFavorite(track.id) }.padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
private fun LibraryScreen(state: MusicUiState, vm: MusicViewModel) {
    val liked = state.catalog.tracks.filter { it.id in state.likedTrackIds }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text("Your library", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            item {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Surface).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(Color(0xFF8E4AFF), Color(0xFFF16C91)))), Alignment.Center) { Text("♥", color = Color.White, fontSize = 24.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text("Liked songs", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold); Text("${liked.size} songs", color = TextMuted, fontSize = 11.sp) }
                    Text("▶", color = Lime, fontSize = 17.sp, modifier = Modifier.clickable { liked.firstOrNull()?.let { vm.playTrack(it.id); vm.openPlayer() } })
                }
            }
            item { Text("Recently played", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
            items(state.catalog.recentlyPlayedIds.mapNotNull(state::track), key = { "library-${it.id}" }) { TrackRow(it, it.id in state.likedTrackIds, vm) }
            item { Text("Your favorites", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp)) }
            if (liked.isEmpty()) item { Text("Tap a heart on any track to save it here.", color = TextMuted, fontSize = 12.sp) }
            items(liked, key = { "liked-${it.id}" }) { TrackRow(it, true, vm) }
        }
        MiniPlayer(state, vm)
        BottomNavigation(state.tab, vm::navigate)
    }
}

@Composable
private fun MiniPlayer(state: MusicUiState, vm: MusicViewModel) {
    val track = state.currentTrack
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 3.dp).clip(RoundedCornerShape(15.dp)).background(SurfaceRaised).clickable { vm.openPlayer() }) {
        Row(Modifier.padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            ArtworkCard(track.artwork, Modifier.size(38.dp), shape = 10.dp, clickable = false) {}
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(track.title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(track.artist, color = TextMuted, fontSize = 9.sp, maxLines = 1)
            }
            Text(if (track.id in state.likedTrackIds) "♥" else "♡", color = if (track.id in state.likedTrackIds) Lime else TextMuted, fontSize = 19.sp, modifier = Modifier.clickable { vm.toggleFavorite(track.id) }.padding(horizontal = 11.dp))
            Text(if (state.isPlaying) "Ⅱ" else "▶", color = Color.White, fontSize = 18.sp, modifier = Modifier.clickable { vm.togglePlayback() }.padding(horizontal = 5.dp))
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(Surface)) { Box(Modifier.fillMaxWidth(if (state.isPlaying) .38f else .1f).fillMaxHeight().background(Lime)) }
    }
}

@Composable
private fun BottomNavigation(selected: MusicTab, onSelect: (MusicTab) -> Unit) {
    Row(Modifier.fillMaxWidth().height(59.dp).background(Night).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(MusicTab.HOME to "⌂", MusicTab.EXPLORE to "⌕", MusicTab.LIBRARY to "▤").forEach { (tab, glyph) ->
            Column(Modifier.weight(1f).fillMaxHeight().clickable { onSelect(tab) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(glyph, color = if (tab == selected) Lime else TextMuted, fontSize = 21.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(3.dp))
                Text(tab.label, color = if (tab == selected) Lime else TextMuted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun PlayerScreen(state: MusicUiState, vm: MusicViewModel) {
    var panel by remember { mutableStateOf<PlayerPanel?>(null) }
    val context = LocalContext.current
    val track = state.currentTrack
    val totalSeconds = remember(track.id) {
        track.duration.split(":").let { parts ->
            (parts.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (parts.getOrNull(1)?.toIntOrNull() ?: 0)
        }
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF173B69), Color(0xFF401D36), Color(0xFF17131E)))).padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("⌄", color = Color.White, fontSize = 26.sp, modifier = Modifier.clickable { vm.closePlayer() }.padding(end = 18.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PLAYING FROM", color = Color.White.copy(alpha = .64f), fontSize = 9.sp, letterSpacing = 1.1.sp)
                Text("After Hours", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("•••", color = Color.White, fontSize = 18.sp)
        }
        Spacer(Modifier.weight(.48f))
        ArtworkCard(track.artwork, Modifier.fillMaxWidth().aspectRatio(1f).shadow(16.dp, RoundedCornerShape(22.dp)), shape = 22.dp, clickable = false) {}
        Spacer(Modifier.weight(.55f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(track.title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(track.artist, color = Color.White.copy(alpha = .68f), fontSize = 14.sp)
            }
            IconButton("↗", "Share song", onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Listening to ${track.title} by ${track.artist} on WAVYX")
                }
                context.startActivity(Intent.createChooser(send, "Share song"))
            })
        }
        Spacer(Modifier.height(14.dp))
        var progress = androidx.compose.runtime.remember(track.id) { androidx.compose.runtime.mutableFloatStateOf(if (state.isPlaying) .39f else .2f) }
        Slider(value = progress.floatValue, onValueChange = { progress.floatValue = it }, modifier = Modifier.fillMaxWidth().height(25.dp), colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime, inactiveTrackColor = Color.White.copy(alpha = .24f)))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val elapsed = (totalSeconds * progress.floatValue).toInt().coerceIn(0, totalSeconds)
            Text(formatTime(elapsed), color = Color.White.copy(alpha = .65f), fontSize = 10.sp)
            Text("-${formatTime(totalSeconds - elapsed)}", color = Color.White.copy(alpha = .65f), fontSize = 10.sp)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("⤨", color = if (state.isShuffling) Lime else Color.White.copy(alpha = .75f), fontSize = 21.sp, modifier = Modifier.semantics { contentDescription = "Toggle shuffle" }.clickable { vm.toggleShuffle() })
            Text("|◀", color = Color.White, fontSize = 22.sp, modifier = Modifier.clickable { vm.skip(-1) }.padding(8.dp))
            Box(Modifier.size(62.dp).clip(CircleShape).background(Lime).clickable { vm.togglePlayback() }, Alignment.Center) { Text(if (state.isPlaying) "Ⅱ" else "▶", color = Night, fontSize = 24.sp) }
            Text("▶|", color = Color.White, fontSize = 22.sp, modifier = Modifier.clickable { vm.skip(1) }.padding(8.dp))
            Text(if (track.id in state.likedTrackIds) "♥" else "♡", color = if (track.id in state.likedTrackIds) Lime else Color.White, fontSize = 21.sp, modifier = Modifier.clickable { vm.toggleFavorite(track.id) })
        }
        Spacer(Modifier.weight(.5f))
        Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlayerPill("▣  Lyrics", Modifier.weight(1f)) { panel = PlayerPanel.LYRICS }
            PlayerPill("☷  List", Modifier.weight(1f)) { panel = PlayerPanel.QUEUE }
        }
    }
    when (panel) {
        PlayerPanel.LYRICS -> AlertDialog(
            onDismissRequest = { panel = null },
            containerColor = Surface,
            title = { Text("Lyrics", color = TextPrimary) },
            text = { Text("Lyrics aren’t available for this demo track.", color = TextMuted) },
            confirmButton = { Text("Done", color = Lime, modifier = Modifier.clickable { panel = null }.padding(12.dp)) }
        )
        PlayerPanel.QUEUE -> AlertDialog(
            onDismissRequest = { panel = null },
            containerColor = Surface,
            title = { Text("Up next", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.catalog.tracks.filterNot { it.id == track.id }.take(6).forEach { queued ->
                        Row(Modifier.fillMaxWidth().clickable { vm.playTrack(queued.id); panel = null }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            ArtworkCard(queued.artwork, Modifier.size(40.dp), shape = 9.dp, clickable = false) {}
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(queued.title, color = TextPrimary, fontSize = 12.sp)
                                Text(queued.artist, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { Text("Close", color = Lime, modifier = Modifier.clickable { panel = null }.padding(12.dp)) }
        )
        null -> Unit
    }
}

@Composable
private fun PlayerPill(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.height(42.dp).clip(CircleShape).background(Color.White.copy(alpha = .08f)).clickable(onClick = onClick), Alignment.Center) { Text(label, color = Color.White.copy(alpha = .88f), fontSize = 12.sp) }
}

private enum class PlayerPanel { LYRICS, QUEUE }

private fun formatTime(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

@Composable
private fun IconButton(glyph: String, description: String, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).semantics { contentDescription = description }.clickable(onClick = onClick), Alignment.Center) {
        Text(glyph, color = TextMuted, fontSize = 20.sp)
    }
}

@Composable
private fun ArtworkCard(artwork: Artwork, modifier: Modifier, shape: Dp, clickable: Boolean = true, onClick: () -> Unit) {
    val gradient = when (artwork) {
        Artwork.MIDNIGHT, Artwork.PORTRAIT -> listOf(Color(0xFF1B5B9B), Color(0xFF692C62), Color(0xFFF17848))
        Artwork.SUNSET -> listOf(Color(0xFFED7546), Color(0xFF8C2352), Color(0xFF132645))
        Artwork.CHILL -> listOf(Color(0xFF101C20), Color(0xFF244D50), Color(0xFFE19A77))
        Artwork.TRAVEL -> listOf(Color(0xFFEA987B), Color(0xFF945C55), Color(0xFF253E45))
        Artwork.ENERGY -> listOf(Color(0xFF13295C), Color(0xFF087BA0), Color(0xFF0B1935))
        Artwork.FOCUS -> listOf(Color(0xFFA5C6D2), Color(0xFF53717B), Color(0xFF1D3244))
        Artwork.RELAX -> listOf(Color(0xFFF4B47C), Color(0xFFDD7757), Color(0xFF293F4B))
        Artwork.FEEL_GOOD -> listOf(Color(0xFF623D91), Color(0xFFE65EA0), Color(0xFF272F64))
        Artwork.INDIE -> listOf(Color(0xFFE09C73), Color(0xFF462B4A), Color(0xFF132136))
    }
    Box(modifier.clip(RoundedCornerShape(shape)).then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier).background(Brush.linearGradient(gradient))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            when (artwork) {
                Artwork.SUNSET, Artwork.RELAX -> {
                    val sunR = w * .17f
                    drawCircle(Color(0xFFFFE4A2), sunR, Offset(w * .72f, h * .48f))
                    drawRect(Brush.verticalGradient(listOf(Color(0x00FFC979), Color(0xA8E76A4A)), startY = h * .58f, endY = h), topLeft = Offset(0f, h * .58f), size = Size(w, h * .42f))
                    repeat(7) { i -> drawLine(Color(0x55FFE1A5), Offset(w * .44f, h * (.68f + i * .045f)), Offset(w * .91f, h * (.67f + i * .046f)), 1.2f) }
                    drawPath(Path().apply { moveTo(0f, h * .62f); cubicTo(w * .22f, h * .48f, w * .36f, h * .7f, w * .54f, h * .63f); cubicTo(w * .72f, h * .54f, w * .82f, h * .68f, w, h * .57f); lineTo(w, h); lineTo(0f, h); close() }, Color(0x70202139))
                }
                Artwork.ENERGY, Artwork.FEEL_GOOD -> {
                    repeat(5) { i ->
                        val path = Path().apply { moveTo(-w * .1f, h * (.27f + i * .12f)); cubicTo(w * .18f, h * (.05f + i * .12f), w * .45f, h * (.53f + i * .12f), w * 1.1f, h * (.18f + i * .12f)) }
                        drawPath(path, Brush.horizontalGradient(listOf(Color(0x004EF6FF), Color(0xCC52E9F7), Color(0x0052E9F7))), style = Stroke(width = h * .026f, cap = StrokeCap.Round))
                    }
                }
                Artwork.FOCUS -> {
                    drawCircle(Color(0xFFDFD4B2), w * .11f, Offset(w * .5f, h * .31f))
                    drawPath(Path().apply { moveTo(w * .22f, h); lineTo(w * .29f, h * .7f); lineTo(w * .5f, h * .58f); lineTo(w * .71f, h * .7f); lineTo(w * .8f, h); close() }, Color(0xCC16242D))
                    drawLine(Color(0x77E7F5F1), Offset(0f, h * .76f), Offset(w, h * .76f), 2f)
                    repeat(3) { i -> drawLine(Color(0x55202E3E), Offset(0f, h * (.81f + .04f * i)), Offset(w, h * (.81f + .04f * i)), 2f) }
                }
                Artwork.CHILL, Artwork.TRAVEL -> {
                    for (i in 0..3) {
                        val wave = Path().apply { moveTo(-w * .1f, h * (.56f + i * .1f)); cubicTo(w * .15f, h * (.22f + i * .12f), w * .63f, h * (.91f - i * .07f), w * 1.1f, h * (.46f + i * .1f)) }
                        drawPath(wave, Color.White.copy(alpha = .12f + i * .02f), style = Stroke(width = h * .06f, cap = StrokeCap.Round))
                    }
                    if (artwork == Artwork.TRAVEL) {
                        drawCircle(Color(0xFFD89A5D), w * .11f, Offset(w * .77f, h * .32f))
                        drawPath(Path().apply { moveTo(w * .7f, h * .48f); cubicTo(w * .77f, h * .56f, w * .76f, h * .73f, w * .81f, h); lineTo(w * .67f, h); close() }, Color(0xFF18252D))
                    }
                }
                Artwork.MIDNIGHT, Artwork.PORTRAIT -> {
                    val cx = if (artwork == Artwork.PORTRAIT) w * .62f else w * .53f
                    drawCircle(Color(0xFF211624), w * .34f, Offset(cx, h * .48f))
                    drawOval(Brush.verticalGradient(listOf(Color(0xFFFFB078), Color(0xFFB83B53))), Offset(cx - w * .22f, h * .28f), Size(w * .44f, h * .51f))
                    drawOval(Color(0xFF211624), Offset(cx - w * .25f, h * .21f), Size(w * .5f, h * .33f))
                    drawRect(Brush.verticalGradient(listOf(Color(0x00311D35), Color(0xEE101724))), Offset(0f, h * .76f), Size(w, h * .24f))
                    if (artwork == Artwork.MIDNIGHT) {
                        drawCircle(Color(0x55FFBD89), w * .07f, Offset(w * .2f, h * .19f))
                        drawCircle(Color(0x668EF5FF), w * .08f, Offset(w * .86f, h * .24f))
                    }
                }
                Artwork.INDIE -> {
                    drawCircle(Color(0xFFD8A99B), w * .14f, Offset(w * .67f, h * .35f))
                    drawRect(Color(0xFF171C28), Offset(w * .43f, h * .48f), Size(w * .49f, h * .65f))
                    drawLine(Color(0x99FFE3BD), Offset(w * .13f, h * .76f), Offset(w * .78f, h * .57f), h * .025f)
                }
            }
        }
        if (artwork == Artwork.MIDNIGHT) {
            androidx.compose.foundation.Image(
                painter = painterResource(com.example.musicapp.R.drawable.wavyx_midnight_city),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
