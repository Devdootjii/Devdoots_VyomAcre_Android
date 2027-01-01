package com.devdoots.vyomacre.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.devdoots.vyomacre.data.LeaseDto
import com.devdoots.vyomacre.ui.*
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

private val allRoofTypes = listOf("flat", "sloped", "tin", "concrete", "other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = TextMain) }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRoofsScreen(vm: MainViewModel, onBack: () -> Unit, onMedia: (String) -> Unit, onAdd: () -> Unit) {
    val myRoofs by vm.myRoofs.collectAsState()
    LaunchedEffect(Unit) { vm.loadMyRoofs() }

    Scaffold(
        containerColor = Bg,
        topBar = {
            ScreenBar("My listings", onBack) {
                IconButton(onClick = { vm.loadMyRoofs() }) { Icon(Icons.Filled.Refresh, "Refresh", tint = Green) }
                IconButton(onClick = onAdd) { Icon(Icons.Filled.Add, "Add", tint = Green) }
            }
        }
    ) { padding ->
        if (myRoofs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState("You haven't listed a rooftop yet.\nTap + to add one.")
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myRoofs) { roof ->
                    GlassCard {
                        Text(
                            "${prettyType(roof.roof_type)} • ${roof.area_sqft.toInt()} sq.ft",
                            color = TextMain,
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "${"%.4f".format(roof.latitude)}, ${"%.4f".format(roof.longitude)}",
                            color = Muted,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(roof.verification_status)
                            StatusBadge(roof.status)
                        }
                        roof.verification_message?.let {
                            Spacer(Modifier.height(9.dp))
                            Text(it, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onMedia(roof.id) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Green.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
                        ) { Text("Photos & video (${roof.media.size})", fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoofScreen(vm: MainViewModel, onBack: () -> Unit, onCreated: (String) -> Unit) {
    val context = LocalContext.current
    val busy by vm.busy.collectAsState()

    var area by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("flat") }
    var lat by remember { mutableStateOf("") }
    var lon by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val loc = currentLocation(context)
            if (loc != null) {
                lat = "%.5f".format(loc.first)
                lon = "%.5f".format(loc.second)
                localError = null
            }
        } else {
            localError = "Location permission denied — enter latitude and longitude manually."
        }
    }

    Scaffold(
        containerColor = Bg,
        topBar = { ScreenBar("Add a rooftop", onBack) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            HeroPanel(
                "List your empty rooftop",
                "Google Earth Engine will auto-verify the area against satellite imagery once you submit.",
                badge = "Free for owners"
            )

            Spacer(Modifier.height(20.dp))

            FormField("Estimated area (sq.ft, optional)", area, KeyboardType.Number) { area = it }

            Text("Roof type", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allRoofTypes) { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(prettyType(t)) },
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

            Spacer(Modifier.height(16.dp))
            FormField("Latitude", lat, KeyboardType.Number) { lat = it }
            FormField("Longitude", lon, KeyboardType.Number) { lon = it }

            OutlinedButton(
                onClick = {
                    val fine = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (fine) {
                        val loc = currentLocation(context)
                        if (loc != null) {
                            lat = "%.5f".format(loc.first)
                            lon = "%.5f".format(loc.second)
                            localError = null
                        } else {
                            localError = "Couldn't read your location. Enter the coordinates manually."
                        }
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Line2),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
            ) {
                Icon(Icons.Filled.Place, null, tint = Green)
                Spacer(Modifier.width(8.dp))
                Text("Use my current location")
            }

            localError?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = Danger, fontSize = 12.sp, lineHeight = 17.sp)
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = {
                    val la = lat.trim().toDoubleOrNull()
                    val lo = lon.trim().toDoubleOrNull()
                    when {
                        la == null || lo == null ->
                            localError = "Enter valid latitude and longitude (e.g. 26.8467 and 80.9462)."
                        la !in -90.0..90.0 -> localError = "Latitude must be between -90 and 90."
                        lo !in -180.0..180.0 -> localError = "Longitude must be between -180 and 180."
                        else -> {
                            localError = null
                            vm.addRoof(area.trim().toDoubleOrNull(), type, la, lo) { created -> onCreated(created.id) }
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
            ) {
                if (busy) CircularProgressIndicator(color = GreenDark, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                else Text("Submit for verification", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun FormField(label: String, value: String, keyboard: KeyboardType, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green,
            unfocusedBorderColor = Line2,
            focusedLabelColor = Green,
            unfocusedLabelColor = Muted,
            focusedTextColor = TextMain,
            unfocusedTextColor = TextMain,
            cursorColor = Green,
            focusedContainerColor = Panel2,
            unfocusedContainerColor = Panel2
        ),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    )
}

private fun currentLocation(context: Context): Pair<Double, Double>? {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(vm: MainViewModel, onBack: () -> Unit, onAgreement: (String) -> Unit) {
    val incoming by vm.incomingLeases.collectAsState()
    LaunchedEffect(Unit) { vm.loadIncomingLeases() }

    var acceptFor by remember { mutableStateOf<LeaseDto?>(null) }
    var rentText by remember { mutableStateOf("") }
    var monthsText by remember { mutableStateOf("") }
    var startText by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Bg,
        topBar = {
            ScreenBar("Lease requests", onBack) {
                IconButton(onClick = { vm.loadIncomingLeases() }) { Icon(Icons.Filled.Refresh, "Refresh", tint = Green) }
            }
        }
    ) { padding ->
        if (incoming.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState("No lease requests yet.\nWhen a business requests your rooftop, it shows up here.")
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(incoming) { lease ->
                    GlassCard {
                        Text(lease.company_name, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(5.dp))
                        Text("Rooftop: ${lease.roof_id.take(8)}…", color = Muted, fontSize = 12.sp)
                        Text("Sent: ${lease.created_at?.take(19)?.replace("T", " ") ?: "—"}", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        StatusBadge(lease.status)
                        Spacer(Modifier.height(13.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onAgreement(lease.id) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Green.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
                            ) { Text("Agreement") }
                        }
                        if (lease.status == "pending") {
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { acceptFor = lease },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
                                ) { Text("Accept", fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { vm.decideLease(lease.id, "rejected") },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Line2),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
                                ) { Text("Reject") }
                            }
                        }
                    }
                }
            }
        }
    }

    val target = acceptFor
    if (target != null) {
        AlertDialog(
            onDismissRequest = { acceptFor = null },
            containerColor = Panel,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Accept lease request", color = TextMain, fontFamily = SpaceGrotesk) },
            text = {
                Column {
                    Text(
                        "Set the agreed terms for ${target.company_name}. You can also add them later from the agreement.",
                        color = Muted, fontSize = 12.5.sp, lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rentText,
                        onValueChange = { rentText = it.filter { c -> c.isDigit() } },
                        label = { Text("Monthly rent (₹)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green, unfocusedBorderColor = Line2,
                            focusedLabelColor = Green, unfocusedLabelColor = Muted,
                            focusedTextColor = TextMain, unfocusedTextColor = TextMain,
                            cursorColor = Green, focusedContainerColor = Panel2, unfocusedContainerColor = Panel2
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    )
                    OutlinedTextField(
                        value = monthsText,
                        onValueChange = { monthsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Lease length (months)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green, unfocusedBorderColor = Line2,
                            focusedLabelColor = Green, unfocusedLabelColor = Muted,
                            focusedTextColor = TextMain, unfocusedTextColor = TextMain,
                            cursorColor = Green, focusedContainerColor = Panel2, unfocusedContainerColor = Panel2
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    )
                    OutlinedTextField(
                        value = startText,
                        onValueChange = { startText = it },
                        label = { Text("Start date (YYYY-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green, unfocusedBorderColor = Line2,
                            focusedLabelColor = Green, unfocusedLabelColor = Muted,
                            focusedTextColor = TextMain, unfocusedTextColor = TextMain,
                            cursorColor = Green, focusedContainerColor = Panel2, unfocusedContainerColor = Panel2
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.decideLease(
                        target.id,
                        "accepted",
                        rentText.toIntOrNull(),
                        monthsText.toIntOrNull(),
                        startText.takeIf { it.isNotBlank() }
                    )
                    acceptFor = null
                    rentText = ""; monthsText = ""; startText = ""
                }) { Text("Accept", color = Green, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { acceptFor = null }) { Text("Cancel", color = Muted) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRequestsScreen(vm: MainViewModel, onBack: () -> Unit, onAgreement: (String) -> Unit) {
    val mine by vm.myLeases.collectAsState()
    LaunchedEffect(Unit) { vm.loadMyLeases() }

    Scaffold(
        containerColor = Bg,
        topBar = {
            ScreenBar("My lease requests", onBack) {
                IconButton(onClick = { vm.loadMyLeases() }) { Icon(Icons.Filled.Refresh, "Refresh", tint = Green) }
            }
        }
    ) { padding ->
        if (mine.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState("You haven't sent any lease requests yet.\nOpen a rooftop from Explore and send one.")
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(mine) { lease ->
                    GlassCard {
                        Text(lease.company_name, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(5.dp))
                        Text("Rooftop: ${lease.roof_id.take(8)}…", color = Muted, fontSize = 12.sp)
                        Text("Sent: ${lease.created_at?.take(19)?.replace("T", " ") ?: "—"}", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        StatusBadge(lease.status)
                        Spacer(Modifier.height(13.dp))
                        OutlinedButton(
                            onClick = { onAgreement(lease.id) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Green.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
                        ) { Text("Agreement") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(vm: MainViewModel, onBack: () -> Unit) {
    val stats by vm.stats.collectAsState()
    val roofs by vm.adminRoofs.collectAsState()
    val users by vm.adminUsers.collectAsState()
    val leases by vm.adminLeases.collectAsState()
    LaunchedEffect(Unit) { vm.loadAdmin() }

    Scaffold(
        containerColor = Bg,
        topBar = {
            ScreenBar("Admin panel", onBack) {
                IconButton(onClick = { vm.loadAdmin() }) { Icon(Icons.Filled.Refresh, "Refresh", tint = Green) }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val s = stats
                if (s == null) {
                    LoadingRow("Loading platform stats…")
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Roofs", s.total_roofs.toString(), Modifier.weight(1f))
                        StatTile("Pending", s.pending.toString(), Modifier.weight(1f), Amber)
                        StatTile("Verified", s.verified.toString(), Modifier.weight(1f), Green)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("Leased", s.leased.toString(), Modifier.weight(1f), Info)
                        StatTile("Users", s.total_users.toString(), Modifier.weight(1f))
                        StatTile("Leases", s.total_leases.toString(), Modifier.weight(1f))
                    }
                }
            }

            item { SectionTitle("Verification queue", "Approve or reject listings before they go live.") }

            if (roofs.isEmpty()) {
                item { EmptyState("No listings to moderate.") }
            } else {
                items(roofs) { roof ->
                    GlassCard {
                        Text(
                            "${prettyType(roof.roof_type)} • ${roof.area_sqft.toInt()} sq.ft",
                            color = TextMain,
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.height(5.dp))
                        Text("Owner: ${roof.owner_name} • ${roof.phone_number}", color = Muted, fontSize = 12.sp)
                        Text("GEE estimate: ${roof.gee_estimated_area_sqft?.toInt() ?: "—"} sq.ft", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(roof.verification_status)
                            StatusBadge(roof.status)
                        }
                        if (roof.status == "pending") {
                            Spacer(Modifier.height(13.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { vm.decideRoof(roof.id, "approved") },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
                                ) { Text("Approve", fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { vm.decideRoof(roof.id, "rejected") },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Line2),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
                                ) { Text("Reject") }
                            }
                        }
                    }
                }
            }

            item { SectionTitle("Accounts", "${users.size} account(s) on VyomAcre.") }
            if (users.isEmpty()) {
                item { EmptyState("No accounts to show.") }
            } else {
                items(users) { u ->
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(u.name, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Spacer(Modifier.height(3.dp))
                                Text(u.email, color = Muted, fontSize = 12.sp)
                                Text(u.phone, color = Muted, fontSize = 12.sp)
                            }
                            StatusBadge(u.role)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("${u.roofs} rooftop(s) • ${u.requests} request(s)", color = Muted, fontSize = 11.5.sp)
                    }
                }
            }

            item { SectionTitle("All lease requests", "${leases.size} request(s) across the platform.") }
            if (leases.isEmpty()) {
                item { EmptyState("No lease requests yet.") }
            } else {
                items(leases) { l ->
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(l.company_name, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Spacer(Modifier.height(3.dp))
                                l.roof?.let { r ->
                                    Text("${prettyType(r.roof_type)} rooftop • ${r.area_sqft.toInt()} sq.ft", color = Muted, fontSize = 12.sp)
                                    Text("Owner: ${r.owner_name}", color = Muted, fontSize = 12.sp)
                                }
                                l.seeker?.let { s ->
                                    Text("Business: ${s.name} (${s.email})", color = Muted, fontSize = 12.sp)
                                }
                            }
                            StatusBadge(l.status)
                        }
                    }
                }
            }
        }
    }
}
