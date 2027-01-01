package com.devdoots.vyomacre.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.devdoots.vyomacre.ui.*
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

/**
 * Photos + video for one rooftop listing.
 *
 * The file goes straight from the phone to Cloudinary with the unsigned preset
 * from GET /api/roofs/media-config; the returned URL is then attached to the
 * listing with POST /api/roofs/{id}/media.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoofMediaScreen(vm: MainViewModel, roofId: String, onBack: () -> Unit) {
    val roof by vm.detail.collectAsState()
    val config by vm.mediaConfig.collectAsState()
    val uploading by vm.uploading.collectAsState()

    LaunchedEffect(roofId) {
        vm.loadRoof(roofId)
        vm.loadMediaConfig()
    }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.uploadMedia(roofId, uri, isVideo = false)
    }
    val pickVideo = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.uploadMedia(roofId, uri, isVideo = true)
    }

    val photos = roof?.media?.filter { it.media_type.contains("photo") } ?: emptyList()
    val videos = roof?.media?.filter { it.media_type.contains("video") } ?: emptyList()

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Photos & video", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = TextMain) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val cfg = config
                val minPhotos = cfg?.min_photos ?: 2
                val minVideos = cfg?.min_videos ?: 1
                val maxPhotos = cfg?.max_photos ?: 5
                val maxVideos = cfg?.max_videos ?: 1
                val enabled = cfg?.enabled == true

                HeroPanel(
                    "Add photos and a video",
                    "Listings need at least $minPhotos photos and $minVideos video. Files upload straight to our media host.",
                    badge = if (enabled) "Uploads on" else "Uploads off"
                )

                Spacer(Modifier.height(12.dp))

                if (!enabled) {
                    GlassCard {
                        Text(
                            "Uploads are not switched on for this server right now.",
                            color = Muted, fontSize = 13.sp, lineHeight = 19.sp
                        )
                    }
                    return@item
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { pickPhoto.launch("image/*") },
                        enabled = !uploading && photos.size < maxPhotos,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Green.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
                    ) { Text("Add photo (${photos.size}/$maxPhotos)", fontSize = 12.sp) }

                    OutlinedButton(
                        onClick = { pickVideo.launch("video/*") },
                        enabled = !uploading && videos.size < maxVideos,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Green.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
                    ) { Text("Add video (${videos.size}/$maxVideos)", fontSize = 12.sp) }
                }

                if (uploading) {
                    Spacer(Modifier.height(10.dp))
                    LoadingRow("Uploading…")
                }
            }

            if (photos.isNotEmpty()) {
                item { SectionTitle("Photos") }
                items(photos) { m ->
                    GlassCard(padding = 10.dp) {
                        AsyncImage(
                            model = m.url,
                            contentDescription = "Rooftop photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { vm.deleteMedia(roofId, m.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Line2),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
                        ) { Text("Remove", fontSize = 12.sp) }
                    }
                }
            }

            if (videos.isNotEmpty()) {
                item { SectionTitle("Video") }
                items(videos) { m ->
                    GlassCard(padding = 10.dp) {
                        AsyncImage(
                            model = m.url,
                            contentDescription = "Rooftop video",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { vm.deleteMedia(roofId, m.id) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Line2),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
                        ) { Text("Remove", fontSize = 12.sp) }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
