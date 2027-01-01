package com.devdoots.vyomacre.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.ui.*
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val user by vm.user.collectAsState()
    val verified by vm.verified.collectAsState()
    val roofs by vm.roofs.collectAsState()
    val zones by vm.zones.collectAsState()
    val loading by vm.loading.collectAsState()

    LaunchedEffect(Unit) {
        vm.loadVerified()
        vm.loadRoofs()
        vm.loadZones()
    }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VyomLogo(26.dp)
                        Spacer(Modifier.width(9.dp))
                        Column {
                            Text("VyomAcre", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(
                                "Hi ${user?.name?.split(" ")?.firstOrNull() ?: "there"} • ${user?.role ?: ""}",
                                color = Green,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { vm.loadVerified(); vm.loadRoofs(); vm.loadZones() }) {
                        Icon(Icons.Filled.Refresh, "Refresh", tint = Green)
                    }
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
                HeroPanel(
                    "Rooftop leasing, verified from orbit",
                    "List an idle rooftop, let Google Earth Engine measure it, and connect with companies that need space.",
                    badge = "AI + Satellite powered"
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Listings", roofs.size.toString(), Modifier.weight(1f))
                    StatTile("Verified", verified.size.toString(), Modifier.weight(1f), Green)
                    StatTile("Zones", zones.size.toString(), Modifier.weight(1f), Info)
                }
            }
            item {
                SectionTitle(
                    "Verified rooftops",
                    "Every listing below has been cross-checked against satellite imagery."
                )
            }
            if (loading && verified.isEmpty()) {
                item { LoadingRow("Fetching rooftops…") }
            } else if (verified.isEmpty()) {
                item {
                    EmptyState("No verified listings yet.\nOwners can add a rooftop from Profile → Add a rooftop.")
                }
            } else {
                items(verified) { roof -> RoofCard(roof) { onOpen(roof.id) } }
            }
            item { Spacer(Modifier.height(6.dp)) }
        }
    }
}

private val roofTypes = listOf("ALL", "flat", "sloped", "tin", "concrete", "other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val type by vm.roofTypeFilter.collectAsState()
    val minArea by vm.minAreaFilter.collectAsState()
    val search by vm.searchText.collectAsState()
    val roofs by vm.roofs.collectAsState()
    val loading by vm.loading.collectAsState()

    LaunchedEffect(type, minArea) { vm.loadRoofs() }

    val shown = roofs.filter { r ->
        search.isBlank() || r.owner_name.contains(search, true) || r.roof_type.contains(search, true)
    }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Explore rooftops", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = search,
                onValueChange = { vm.searchText.value = it },
                placeholder = { Text("Search by owner or roof type", color = Muted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Green,
                    unfocusedBorderColor = Line2,
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain,
                    cursorColor = Green,
                    focusedContainerColor = Panel2,
                    unfocusedContainerColor = Panel2
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(roofTypes) { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { vm.roofTypeFilter.value = t },
                        label = { Text(if (t == "ALL") "All types" else prettyType(t)) },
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

            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Minimum area", color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("${minArea.toInt()} sq.ft", color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = minArea.toFloat(),
                onValueChange = { vm.minAreaFilter.value = it.toDouble() },
                valueRange = 0f..20000f,
                colors = SliderDefaults.colors(thumbColor = Green, activeTrackColor = Green, inactiveTrackColor = Line2),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            when {
                loading -> LoadingRow("Fetching rooftops…")
                shown.isEmpty() -> EmptyState("No rooftops match these filters.")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown) { roof -> RoofCard(roof) { onOpen(roof.id) } }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(vm: MainViewModel, roofId: String, onBack: () -> Unit) {
    val roof by vm.detail.collectAsState()
    val user by vm.user.collectAsState()
    val busy by vm.busy.collectAsState()

    LaunchedEffect(roofId) { vm.loadRoof(roofId) }

    var showDialog by remember { mutableStateOf(false) }
    var company by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Rooftop details", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = TextMain) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
            )
        }
    ) { padding ->
        val r = roof
        if (r == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Green)
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            HeroPanel(
                "${prettyType(r.roof_type)} rooftop",
                "${r.area_sqft.toInt()} sq.ft • listed by ${r.owner_name}",
                badge = r.verification_status.replace("_", " ")
            )

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                StatusBadge(r.verification_status)
                StatusBadge(r.status)
            }

            if (r.media.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SectionTitle("Photos & video")
                Spacer(Modifier.height(8.dp))
                r.media.forEach { m ->
                    GlassCard(padding = 10.dp, modifier = Modifier.padding(bottom = 10.dp)) {
                        coil.compose.AsyncImage(
                            model = m.url,
                            contentDescription = if (m.media_type.contains("video")) "Rooftop video" else "Rooftop photo",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            GlassCard {
                DetailRow("Listing ID", r.id.take(18) + "…")
                DetailRow("Owner", r.owner_name)
                DetailRow("Contact", r.phone_number)
                DetailRow("Claimed area", "${r.area_sqft.toInt()} sq.ft")
                DetailRow("GEE verified area", r.gee_estimated_area_sqft?.let { "${it.toInt()} sq.ft" } ?: "pending")
                r.measured_area_sqft?.let { DetailRow("Measured by admin", "${it.toInt()} sq.ft") }
                r.verified_by?.let { DetailRow("Verified by", it) }
                DetailRow("Roof type", prettyType(r.roof_type))
                DetailRow("Location", "${"%.5f".format(r.latitude)}, ${"%.5f".format(r.longitude)}")
                DetailRow("Created", r.created_at?.take(19)?.replace("T", " ") ?: "—")
            }

            r.verification_message?.let {
                Spacer(Modifier.height(12.dp))
                GlassCard {
                    Text("Verification note", color = Green, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(Modifier.height(5.dp))
                    Text(it, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            if (user?.role == "seeker") {
                Button(
                    onClick = { showDialog = true },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
                ) { Text("Send lease request", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
            } else {
                GlassCard {
                    Text(
                        "Only business (seeker) accounts can send lease requests. Sign in with a business account to contact this owner.",
                        color = Muted,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(Modifier.height(30.dp))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Panel,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Send lease request", color = TextMain, fontFamily = SpaceGrotesk) },
            text = {
                Column {
                    Text("Tell the owner which company you represent.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Company name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green,
                            unfocusedBorderColor = Line2,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            cursorColor = Green,
                            focusedLabelColor = Green,
                            focusedContainerColor = Panel2,
                            unfocusedContainerColor = Panel2
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.sendLease(roofId, company) { showDialog = false } }) {
                    Text("Send", color = Green, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel", color = Muted) } }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.5f))
    }
}
