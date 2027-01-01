package com.devdoots.vyomacre.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.data.RoofDto
import com.devdoots.vyomacre.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/** Shown inside the app so it is obvious which build is running. */
const val APP_VERSION = "v5.0"

@Composable
fun VersionTag(modifier: Modifier = Modifier) {
    Text(
        "VyomAcre $APP_VERSION • native Android build",
        color = Muted,
        fontSize = 10.5.sp,
        modifier = modifier
    )
}

@Composable
fun VyomLogo(size: Dp = 34.dp) {
    val transition = rememberInfiniteTransition(label = "orbit")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing)),
        label = "angle"
    )
    Canvas(Modifier.size(size)) {
        val r = size.toPx() / 2f
        val c = Offset(r, r)
        val ring = r * 0.94f
        drawCircle(Green.copy(alpha = 0.30f), radius = ring, center = c, style = Stroke(width = 1.1.dp.toPx()))
        drawCircle(Green.copy(alpha = 0.16f), radius = ring * 0.62f, center = c, style = Stroke(width = 1.dp.toPx()))
        drawCircle(Green, radius = r * 0.26f, center = c)
        val rad = Math.toRadians(angle.toDouble())
        drawCircle(
            TextMain,
            radius = r * 0.11f,
            center = Offset(c.x + ring * cos(rad).toFloat(), c.y + ring * sin(rad).toFloat())
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(Panel)
        .border(1.dp, Line, RoundedCornerShape(20.dp))
    Column(modifier = if (onClick != null) base.clickable { onClick() } else base) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
fun HeroPanel(title: String, subtitle: String, badge: String? = null, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0B2A1E), Color(0xFF08130F), Color(0xFF0A1017))))
            .border(1.dp, Color(0xFF16352A), RoundedCornerShape(24.dp))
            .padding(22.dp)
    ) {
        Column {
            badge?.let {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Green.copy(alpha = 0.12f))
                        .border(1.dp, Green.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(it.uppercase(), color = Green, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                }
                Spacer(Modifier.height(12.dp))
            }
            Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = Muted, fontSize = 13.5.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier.padding(top = 6.dp, bottom = 2.dp)) {
        Text(title, color = TextMain, fontFamily = SpaceGrotesk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        subtitle?.let {
            Spacer(Modifier.height(3.dp))
            Text(it, color = Muted, fontSize = 12.5.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier, accent: Color = Green) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Panel2)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = accent, fontFamily = SpaceGrotesk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(label, color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
    }
}

@Composable
fun StatusBadge(text: String, modifier: Modifier = Modifier) {
    val color = when (text.lowercase()) {
        "approved", "accepted", "verified", "scanned" -> Green
        "rejected", "flagged", "verification_failed", "failed" -> Danger
        "leased" -> Info
        "pending", "pending_verification", "skipped_redundant" -> Amber
        "owner" -> Info
        "seeker" -> Green
        "admin" -> Amber
        else -> Muted
    }
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.42f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 3.5.dp)
    ) {
        Text(
            text.replace("_", " ").uppercase(),
            color = color,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
    }
}

fun prettyType(raw: String): String = raw.replaceFirstChar { it.uppercase() }

@Composable
fun RoofCard(roof: RoofDto, onClick: () -> Unit) {
    GlassCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Green.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text("⌂", color = Green, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${prettyType(roof.roof_type)} rooftop",
                    color = TextMain,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp
                )
                Spacer(Modifier.height(3.dp))
                Text("${roof.area_sqft.toInt()} sq.ft • ${roof.owner_name}", color = Text2, fontSize = 12.5.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    "${"%.4f".format(roof.latitude)}, ${"%.4f".format(roof.longitude)}",
                    color = Muted,
                    fontSize = 11.5.sp
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusBadge(roof.verification_status)
            StatusBadge(roof.status)
            roof.gee_estimated_area_sqft?.let { StatusBadge("GEE ${it.toInt()} sqft") }
        }
    }
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(vertical = 44.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Muted, fontSize = 13.5.sp, lineHeight = 20.sp)
    }
}

@Composable
fun LoadingRow(label: String = "Loading…") {
    Column(
        Modifier.fillMaxWidth().padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Green, strokeWidth = 2.dp, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(10.dp))
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun ThinkingDots() {
    val transition = rememberInfiniteTransition(label = "dots")
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(3) { i ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(650, delayMillis = i * 180, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot$i"
            )
            Box(
                Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Green.copy(alpha = alpha))
            )
        }
    }
}
