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
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.data.ApiClient
import com.devdoots.vyomacre.ui.*
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

private val suggestions = listOf(
    "Rooftop list karne se kya milega?",
    "How does satellite verification work?",
    "Lease kaise kar sakta hoon?",
    "सैटेलाइट वेरिफिकेशन कैसे होता है?"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(vm: MainViewModel) {
    val chat by vm.chat.collectAsState()
    val thinking by vm.aiThinking.collectAsState()
    val elapsed by vm.aiElapsed.collectAsState()
    var input by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Green.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) { Text("✦", color = Green, fontSize = 14.sp) }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("VyomAI assistant", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text("AI assistant • ask in any language", color = Green, fontSize = 11.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chat) { line ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (line.fromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth(0.88f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (line.fromUser) Color(0xFF0C3A2C) else Panel)
                                .border(1.dp, if (line.fromUser) Color(0xFF1B5A45) else Line, RoundedCornerShape(18.dp))
                                .padding(13.dp)
                        ) {
                            Text(
                                if (line.fromUser) "You" else "VyomAI",
                                color = Green,
                                fontSize = 10.5.sp,
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(line.text, color = TextMain, fontSize = 14.sp, lineHeight = 20.sp)
                            if (line.failed) {
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { vm.retryAi() },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Green.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Green),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                                ) { Text("Retry", fontSize = 12.sp) }
                            }
                        }
                    }
                }

                if (thinking) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Panel)
                                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ThinkingDots()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    if (elapsed > 0) "VyomAI is thinking… ${elapsed}s" else "VyomAI is thinking…",
                                    color = Muted,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }

            if (chat.size <= 1 && !thinking) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suggestions) { s ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Panel2)
                                .border(1.dp, Line2, RoundedCornerShape(50))
                                .clickable { vm.ask(s) }
                                .padding(horizontal = 13.dp, vertical = 8.dp)
                        ) { Text(s, color = Text2, fontSize = 12.sp) }
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().background(Panel).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask about listing, verification, leasing…", color = Muted, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green,
                        unfocusedBorderColor = Line2,
                        focusedTextColor = TextMain,
                        unfocusedTextColor = TextMain,
                        cursorColor = Green,
                        focusedContainerColor = Panel2,
                        unfocusedContainerColor = Panel2
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        vm.ask(input)
                        input = ""
                    },
                    enabled = !thinking && input.isNotBlank(),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (input.isNotBlank() && !thinking) Green else Panel2)
                ) {
                    Icon(Icons.Filled.Send, "Send", tint = if (input.isNotBlank() && !thinking) GreenDark else Muted)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    vm: MainViewModel,
    onMyRoofs: () -> Unit,
    onAddRoof: () -> Unit,
    onInbox: () -> Unit,
    onMyRequests: () -> Unit,
    onAdmin: () -> Unit,
    onHelp: () -> Unit,
    onAbout: () -> Unit,
    onSettings: () -> Unit,
    onPrivacy: () -> Unit
) {
    val user by vm.user.collectAsState()
    val myRoofs by vm.myRoofs.collectAsState()
    val myLeases by vm.myLeases.collectAsState()
    val incoming by vm.incomingLeases.collectAsState()

    LaunchedEffect(Unit) { vm.refreshAll() }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { vm.logout() }) {
                        Icon(Icons.Filled.ExitToApp, "Sign out", tint = Danger)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel, titleContentColor = TextMain)
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Green.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (user?.name?.firstOrNull() ?: 'V').uppercase(),
                            color = Green,
                            fontFamily = SpaceGrotesk,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user?.name ?: "—", color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(user?.email ?: "", color = Muted, fontSize = 12.sp)
                        Text(user?.phone ?: "", color = Muted, fontSize = 12.sp)
                    }
                    StatusBadge(user?.role ?: "")
                }
            }

            Spacer(Modifier.height(14.dp))

            when (user?.role) {
                "owner" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("My listings", myRoofs.size.toString(), Modifier.weight(1f))
                        StatTile("Requests", incoming.size.toString(), Modifier.weight(1f), Amber)
                    }
                    Spacer(Modifier.height(14.dp))
                    SectionTitle("Owner tools")
                    Spacer(Modifier.height(8.dp))
                    MenuRow("My listings", "Status of every rooftop you submitted") { onMyRoofs() }
                    MenuRow("Add a rooftop", "Submit a new space for satellite verification") { onAddRoof() }
                    MenuRow("Lease requests", "Accept or reject incoming requests") { onInbox() }
                }
                "seeker" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("My requests", myLeases.size.toString(), Modifier.weight(1f), Green)
                    }
                    Spacer(Modifier.height(14.dp))
                    SectionTitle("Business tools")
                    Spacer(Modifier.height(8.dp))
                    MenuRow("My lease requests", "Track the requests you have sent") { onMyRequests() }
                }
                "admin" -> {
                    SectionTitle("Admin")
                    Spacer(Modifier.height(8.dp))
                    MenuRow("Admin panel", "Verification queue and platform stats") { onAdmin() }
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionTitle("More")
            Spacer(Modifier.height(8.dp))
            MenuRow("Settings", "Change password and payout UPI ID") { onSettings() }
            MenuRow("Help centre", "FAQs about listing, verification and leasing") { onHelp() }
            MenuRow("About VyomAcre", "What this platform is and who built it") { onAbout() }
            MenuRow("Privacy policy", "What data VyomAcre keeps and why") { onPrivacy() }

            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { vm.logout() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Line2),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
            ) { Text("Sign out", fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(22.dp))
            Text(
                "VyomAcre • Team Devdoots\n${ApiClient.DISPLAY_HOST}",
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(8.dp))
            VersionTag()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MenuRow(title: String, subtitle: String, onClick: () -> Unit) {
    GlassCard(onClick = onClick, modifier = Modifier.padding(bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Text("›", color = Green, fontSize = 22.sp)
        }
    }
}
