package com.devdoots.vyomacre.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.ui.*
import com.devdoots.vyomacre.ui.theme.*

private data class Step(val n: String, val title: String, val desc: String)

private val steps = listOf(
    Step("01", "List your roof in 2 minutes", "Roof type, a map pin and approximate area. No paperwork, no agent, no fees."),
    Step("02", "Satellite verification from orbit", "Google Earth Engine measures your roof's usable area automatically — no site visit, no guesswork."),
    Step("03", "Businesses discover you", "Solar, telecom and logistics companies search the live map and send lease requests to your inbox."),
    Step("04", "You earn rent for years", "Accept a request and your idle roof becomes a monthly income stream. They install and maintain their own equipment.")
)

@Composable
fun OnboardingScreen(onGetStarted: () -> Unit, onSignIn: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VyomLogo(38.dp)
            Spacer(Modifier.width(10.dp))
            Text("Vyom", color = TextMain, fontFamily = SpaceGrotesk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Acre", color = Green, fontFamily = SpaceGrotesk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Green.copy(alpha = 0.12f))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(APP_VERSION, color = Green, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(26.dp))

        HeroPanel(
            title = "Connecting empty spaces with the right opportunities.",
            subtitle = "List your idle rooftop, get it verified from orbit, and lease it to companies that need space.",
            badge = "AI + Satellite powered"
        )

        Spacer(Modifier.height(24.dp))

        SectionTitle(
            "What is VyomAcre?",
            "A rooftop marketplace that connects property owners with businesses looking for space."
        )
        Spacer(Modifier.height(12.dp))

        ExplainCard(
            "⌂", "For property owners",
            "List your rooftop for free. Google Earth Engine measures the usable area, and verified listings become visible to companies across the city."
        )
        Spacer(Modifier.height(10.dp))
        ExplainCard(
            "▦", "For businesses",
            "Browse verified rooftops on a live map, filter by roof type and size, and send a lease request straight to the owner."
        )
        Spacer(Modifier.height(10.dp))
        ExplainCard(
            "◈", "Verified from orbit",
            "Every listing is cross-checked against satellite imagery, so what you see is what you get — no brokers, no verbal claims."
        )

        Spacer(Modifier.height(26.dp))

        SectionTitle("How it works")
        Spacer(Modifier.height(12.dp))
        steps.forEach { s ->
            Row(Modifier.padding(bottom = 14.dp)) {
                Text(
                    s.n,
                    color = Green,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.width(34.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(s.title, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                    Spacer(Modifier.height(3.dp))
                    Text(s.desc, color = Muted, fontSize = 12.5.sp, lineHeight = 18.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onGetStarted,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = GreenDark)
        ) {
            Text("Create free account", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onSignIn,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Line2),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Text2)
        ) {
            Text("I already have an account", fontSize = 14.sp)
        }

        Spacer(Modifier.height(26.dp))
        Text(
            "Built by Team Devdoots\nBrowsing, listing and AI assistance are free for owners and businesses.",
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(10.dp))
        VersionTag()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ExplainCard(glyph: String, title: String, body: String) {
    GlassCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Green.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(glyph, color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(body, color = Muted, fontSize = 12.5.sp, lineHeight = 18.sp)
            }
        }
    }
}
