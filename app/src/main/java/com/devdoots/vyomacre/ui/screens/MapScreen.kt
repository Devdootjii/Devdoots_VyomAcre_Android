package com.devdoots.vyomacre.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.devdoots.vyomacre.data.RoofDto
import com.devdoots.vyomacre.ui.StatusBadge
import com.devdoots.vyomacre.ui.prettyType
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

/* ---------------- tile sources (satellite + dark), same as the web map ---------------- */

private class ArcGisImagery : XYTileSource(
    "ArcGIS World Imagery",
    1,
    19,
    256,
    ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        return "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x.jpg"
    }
}

private fun darkTiles() = XYTileSource(
    "CARTO Dark",
    1,
    19,
    256,
    ".png",
    arrayOf(
        "https://a.basemaps.cartocdn.com/dark_all/",
        "https://b.basemaps.cartocdn.com/dark_all/",
        "https://c.basemaps.cartocdn.com/dark_all/"
    )
)

private val mapRoofTypes = listOf("ALL", "flat", "sloped", "tin", "concrete", "other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val roofs by vm.roofs.collectAsState()
    val verified by vm.verified.collectAsState()
    val zones by vm.zones.collectAsState()
    val context = LocalContext.current

    var selected by remember { mutableStateOf<RoofDto?>(null) }
    var mapRef by remember { mutableStateOf<MapView?>(null) }
    var satellite by remember { mutableStateOf(true) }
    var filtersOpen by remember { mutableStateOf(false) }
    var roofType by remember { mutableStateOf("ALL") }
    var minArea by remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        vm.loadRoofs()
        vm.loadVerified()
        vm.loadZones()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val loc = mapLocation(context)
            if (loc != null) {
                mapRef?.controller?.setZoom(16.0)
                mapRef?.controller?.animateTo(GeoPoint(loc.first, loc.second))
            }
        }
    }

    val allPins = remember(roofs, verified) { (verified + roofs).distinctBy { it.id } }
    val pins = remember(allPins, roofType, minArea) {
        allPins.filter { r ->
            (roofType == "ALL" || r.roof_type.equals(roofType, true)) &&
                r.area_sqft >= minArea
        }
    }

    // swap the tile source when the layer toggle changes
    LaunchedEffect(satellite) {
        mapRef?.let {
            it.setTileSource(if (satellite) ArcGisImagery() else darkTiles())
            it.invalidate()
        }
    }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Map dashboard", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(ArcGisImagery())
                        setMultiTouchControls(true)
                        setUseDataConnection(true)
                        controller.setZoom(5.0)
                        controller.setCenter(GeoPoint(22.9734, 78.6569))
                        mapRef = this
                    }
                },
                update = { map ->
                    mapRef = map
                    map.overlays.clear()

                    zones.forEach { zone ->
                        map.overlays.add(
                            Polygon(map).apply {
                                points = listOf(
                                    GeoPoint(zone.north, zone.west),
                                    GeoPoint(zone.north, zone.east),
                                    GeoPoint(zone.south, zone.east),
                                    GeoPoint(zone.south, zone.west)
                                )
                                outlinePaint.color = android.graphics.Color.argb(200, 96, 165, 250)
                                fillPaint.color = android.graphics.Color.argb(38, 96, 165, 250)
                                title = "Scanned zone ${zone.grid_id}"
                            }
                        )
                    }

                    pins.forEach { roof ->
                        map.overlays.add(
                            Marker(map).apply {
                                position = GeoPoint(roof.latitude, roof.longitude)
                                title = "${prettyType(roof.roof_type)} • ${roof.area_sqft.toInt()} sq.ft"
                                snippet = roof.owner_name
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    selected = roof
                                    true
                                }
                            }
                        )
                    }
                    map.invalidate()
                }
            )

            /* ---------- filter bar ---------- */
            Column(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Panel.copy(alpha = 0.92f))
                            .border(1.dp, Line, RoundedCornerShape(16.dp))
                            .clickable { filtersOpen = !filtersOpen }
                            .padding(horizontal = 13.dp, vertical = 10.dp)
                    ) {
                        Text("☰", color = Green, fontSize = 13.sp)
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(
                                "${pins.size} rooftops",
                                color = TextMain,
                                fontSize = 12.sp,
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (roofType == "ALL" && minArea == 0.0) "No filters" else "Filters active",
                                color = if (roofType == "ALL" && minArea == 0.0) Muted else Green,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Panel.copy(alpha = 0.92f))
                            .border(1.dp, Line, RoundedCornerShape(16.dp))
                            .clickable { satellite = !satellite }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(if (satellite) "◐ Dark view" else "◉ Satellite", color = Green, fontSize = 11.5.sp)
                    }
                }

                AnimatedVisibility(visible = filtersOpen) {
                    Column(
                        Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Panel.copy(alpha = 0.96f))
                            .border(1.dp, Line, RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Text("Roof type", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(7.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(mapRoofTypes) { t ->
                                FilterChip(
                                    selected = roofType == t,
                                    onClick = { roofType = t },
                                    label = { Text(if (t == "ALL") "All" else prettyType(t), fontSize = 11.5.sp) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Green,
                                        selectedLabelColor = GreenDark,
                                        labelColor = Muted,
                                        containerColor = Panel2
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Min area", color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text("${minArea.toInt()} sq.ft", color = Green, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Slider(
                            value = minArea.toFloat(),
                            onValueChange = { minArea = it.toDouble() },
                            valueRange = 0f..20000f,
                            colors = SliderDefaults.colors(
                                thumbColor = Green,
                                activeTrackColor = Green,
                                inactiveTrackColor = Line2
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { roofType = "ALL"; minArea = 0.0 },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Line2),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Muted),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) { Text("Reset", fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = {
                                    val loc = mapLocation(context)
                                    if (loc != null) {
                                        mapRef?.controller?.setZoom(16.0)
                                        mapRef?.controller?.animateTo(GeoPoint(loc.first, loc.second))
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Line2),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Green),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) { Text("Fit to my location", fontSize = 12.sp) }
                        }
                    }
                }
            }

            /* ---------- map controls ---------- */
            Column(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapButton("+") { mapRef?.controller?.zoomIn() }
                MapButton("−") { mapRef?.controller?.zoomOut() }
                MapButton("⌖") {
                    val fine = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (fine) {
                        val loc = mapLocation(context)
                        if (loc != null) {
                            mapRef?.controller?.setZoom(16.0)
                            mapRef?.controller?.animateTo(GeoPoint(loc.first, loc.second))
                        }
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }
                MapButton(if (satellite) "◐" else "◉") { satellite = !satellite }
            }

            /* ---------- selected rooftop card ---------- */
            selected?.let { roof ->
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(listOf(Panel, Panel2))
                        )
                        .border(1.dp, Line, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        "${prettyType(roof.roof_type)} rooftop • ${roof.area_sqft.toInt()} sq.ft",
                        color = TextMain,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Owner: ${roof.owner_name}", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(9.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(roof.verification_status)
                        StatusBadge(roof.status)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpen(roof.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
                        ) { Text("View details", fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = { selected = null },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Line2),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Muted)
                        ) { Text("Close") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapButton(glyph: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Panel.copy(alpha = 0.94f))
            .border(1.dp, Line, RoundedCornerShape(14.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(glyph, color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

private fun mapLocation(context: Context): Pair<Double, Double>? {
    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: Location? = null
        for (p in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            if (lm.isProviderEnabled(p)) {
                val loc = lm.getLastKnownLocation(p)
                if (loc != null && (best == null || loc.time > best!!.time)) best = loc
            }
        }
        best?.let { it.latitude to it.longitude }
    } catch (e: SecurityException) {
        null
    } catch (e: Exception) {
        null
    }
}
