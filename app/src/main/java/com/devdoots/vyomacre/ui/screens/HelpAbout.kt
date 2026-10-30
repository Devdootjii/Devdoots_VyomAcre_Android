package com.devdoots.vyomacre.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.ui.*
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

private data class Faq(val q: String, val a: String)

private val faqs = listOf(
    Faq(
        "How does AI satellite verification work?",
        "VyomAcre combines satellite and geospatial data with AI-assisted analysis to evaluate rooftop listings and their surroundings. This checks location consistency and improves confidence before a space is shown as verified."
    ),
    Faq(
        "What types of businesses lease rooftops?",
        "Rooftops can be used for solar infrastructure, telecommunications, outdoor equipment, mobility infrastructure and other commercial use cases. Suitability depends on the property and local requirements."
    ),
    Faq(
        "How is the lease rate determined?",
        "Lease rates vary with location, usable rooftop area, property type, demand and intended business use. VyomAcre shows transparent listing information so both sides can evaluate before discussing final terms."
    ),
    Faq(
        "How do I list my rooftop?",
        "Create an owner account, open Add a rooftop, and submit your property details — location, approximate area and roof type. Our satellite engine then cross-checks the location, and once verified your rooftop becomes discoverable to businesses."
    ),
    Faq(
        "Is my data secure?",
        "VyomAcre is built around controlled access and responsible handling of account and property information. Sensitive information should only be shared through authenticated workflows, and access is limited by user role."
    ),
    Faq(
        "What does VyomAcre cost?",
        "Browsing, listing and AI assistance are free for property owners and businesses. Commercial terms apply only to the final lease agreement negotiated between the owner and the leasing business."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(vm: MainViewModel, onBack: () -> Unit, onOpenAi: () -> Unit, onAddRoof: () -> Unit, onExplore: () -> Unit) {
    var open by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("Help centre", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = TextMain) }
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
            HeroPanel(
                "How can we help?",
                "Answers about listing, satellite verification, leasing and your account.",
                badge = "Help centre"
            )

            Spacer(Modifier.height(20.dp))
            SectionTitle("Quick actions")
            Spacer(Modifier.height(10.dp))

            ActionRow("✦", "Ask the AI", "Instant answers about listings, leasing and verification — in Hindi or English.") { onOpenAi() }
            Spacer(Modifier.height(10.dp))
            ActionRow("⌂", "List your rooftop", "Add your rooftop in minutes and get it satellite-verified.") { onAddRoof() }
            Spacer(Modifier.height(10.dp))
            ActionRow("▦", "Explore rooftops", "Browse verified rooftop spaces on the live map.") { onExplore() }

            Spacer(Modifier.height(24.dp))
            SectionTitle("Frequently asked questions")
            Spacer(Modifier.height(10.dp))

            faqs.forEachIndexed { index, faq ->
                val isOpen = open == index
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Panel)
                        .border(1.dp, if (isOpen) Green.copy(alpha = 0.4f) else Line, RoundedCornerShape(18.dp))
                        .clickable { open = if (isOpen) -1 else index }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            faq.q,
                            color = TextMain,
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.5.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(if (isOpen) "−" else "+", color = Green, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    AnimatedVisibility(visible = isOpen) {
                        Column {
                            Spacer(Modifier.height(10.dp))
                            Text(faq.a, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            GlassCard {
                Text("Still stuck?", color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(5.dp))
                Text(
                    "Ask VyomAI from the dock below, or reach Team Devdoots on Instagram.",
                    color = Muted,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(Modifier.height(24.dp))
            VersionTag()
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun ActionRow(glyph: String, title: String, desc: String, onClick: () -> Unit) {
    GlassCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Green.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) { Text(glyph, color = Green, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                Spacer(Modifier.height(3.dp))
                Text(desc, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Text("›", color = Green, fontSize = 22.sp)
        }
    }
}

private val team = listOf(
    "Divyansh" to "TPM & Backend",
    "Balram" to "Geospatial Engine",
    "Aryan" to "Frontend UI/UX",
    "Ritesh" to "Map Dashboard",
    "Harsh" to "Scrum Master & QA",
    "Khushi" to "Cloud & Resource Management"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("About", fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = TextMain) }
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
            HeroPanel(
                "Discover. Connect. Build.",
                "VyomAcre is a space discovery and connection platform that bridges property owners with companies looking for rooftops, land or other usable spaces.",
                badge = "About VyomAcre"
            )

            Spacer(Modifier.height(20.dp))
            SectionTitle("The problem")
            Spacer(Modifier.height(10.dp))
            GlassCard {
                Text(
                    "Companies need suitable rooftops for solar, telecom and logistics. Property owners have idle spaces but no efficient way to reach them. VyomAcre closes that discovery and connectivity gap with location data, geospatial processing and an interactive map.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionTitle("What's live today")
            Spacer(Modifier.height(10.dp))
            LiveRow("Satellite verification", "Every new rooftop is auto-verified with Google Earth Engine.")
            Spacer(Modifier.height(10.dp))
            LiveRow("Lease marketplace", "Owner listings, business requests and accept/reject flow with role-based access.")
            Spacer(Modifier.height(10.dp))
            LiveRow("AI assistant", "Gemini-powered assistant answering leasing questions inside the app.")

            Spacer(Modifier.height(20.dp))
            SectionTitle("Roadmap", "Straight from the VyomAcre website.")
            Spacer(Modifier.height(10.dp))
            RoadmapRow("Digital agreements", "Paperless lease signing and downloadable agreement documents.", "IN APP")
            Spacer(Modifier.height(10.dp))
            RoadmapRow("Beyond rooftops — plots & farmland", "The same satellite engine extended to open plots and farmland.", "NEXT")
            Spacer(Modifier.height(10.dp))
            RoadmapRow("Account recovery & verification", "Email verification, password reset and notification emails.", "NEEDS BACKEND")
            Spacer(Modifier.height(10.dp))
            RoadmapRow("Payments & payouts", "Automated monthly rent payouts to owner accounts.", "NEEDS BACKEND")

            Spacer(Modifier.height(20.dp))
            SectionTitle("Team Devdoots")
            Spacer(Modifier.height(10.dp))
            GlassCard {
                team.forEachIndexed { i, (n, r) ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(n, color = TextMain, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        Text(r, color = Muted, fontSize = 12.sp)
                    }
                    if (i != team.lastIndex) HorizontalDivider(color = Line, thickness = 1.dp)
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionTitle("Tech stack")
            Spacer(Modifier.height(10.dp))
            GlassCard {
                TechRow("Frontend", "React + Tailwind, native Android (Kotlin + Compose)")
                TechRow("Backend", "FastAPI + PostgreSQL")
                TechRow("Geospatial", "Python / Google Earth Engine")
                TechRow("AI", "Google Gemini")
            }

            Spacer(Modifier.height(26.dp))
            Text("Built by Team Devdoots.", color = Muted, fontSize = 11.5.sp)
            Spacer(Modifier.height(8.dp))
            VersionTag()
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun RoadmapRow(title: String, desc: String, status: String) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusBadge(if (status == "IN APP") "live" else "next")
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(3.dp))
                Text(desc, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                Spacer(Modifier.height(4.dp))
                Text(status, color = if (status == "IN APP") Green else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LiveRow(title: String, desc: String) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusBadge("live")
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(3.dp))
                Text(desc, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun TechRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(value, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f).padding(start = 16.dp))
    }
}
