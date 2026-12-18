package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.ChangeHistory
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppEntity

val StoreIconChoices: List<Pair<String, String>> = listOf(
    "lumina" to "Camera",
    "starfall" to "Rocket",
    "focus" to "Timer",
    "drift" to "Racing",
    "ledger" to "Wallet",
    "stillness" to "Calm",
    "prism" to "Prism",
    "beatcraft" to "Audio",
    "chrono" to "Grid",
    "terminote" to "Code",
    "aether" to "Bolt",
    "terratrail" to "Compass",
    "cozy" to "Nature",
    "keystone" to "Shield",
    "ricochet" to "Spark",
    "pantry" to "Food",
    "tnpay" to "TNPay",
    "paypal" to "PayPal",
    "creator20" to "Pro"
)

@Composable
fun AppSquircleIcon(
    app: AppEntity,
    size: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    AppSquirclePreviewIcon(
        iconKey = app.iconKey,
        accentColorHex = app.accentColorHex,
        secondaryColorHex = app.secondaryColorHex,
        contentDescription = "${app.name} icon",
        size = size,
        modifier = modifier
    )
}

@Composable
fun AppSquirclePreviewIcon(
    iconKey: String,
    accentColorHex: Long,
    secondaryColorHex: Long,
    contentDescription: String?,
    size: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(accentColorHex)
    val secondaryColor = Color(secondaryColorHex)
    val cornerRadius = size * 0.24f

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(primaryColor, secondaryColor),
                    start = Offset.Zero,
                    end = Offset(200f, 200f)
                )
            )
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle top-left gloss highlight
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = this.size.minDimension * 0.45f,
                center = Offset(this.size.width * 0.2f, this.size.height * 0.15f)
            )
        }
        Icon(
            imageVector = iconForKey(iconKey),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

private fun iconForKey(key: String): ImageVector = when (key) {
    "lumina" -> Icons.Rounded.Camera
    "starfall" -> Icons.Rounded.RocketLaunch
    "focus" -> Icons.Rounded.Timer
    "drift" -> Icons.Rounded.DirectionsCar
    "ledger" -> Icons.Rounded.AccountBalanceWallet
    "stillness" -> Icons.Rounded.SelfImprovement
    "prism" -> Icons.Rounded.ChangeHistory
    "beatcraft" -> Icons.Rounded.GraphicEq
    "chrono" -> Icons.Rounded.GridView
    "terminote" -> Icons.Rounded.Terminal
    "aether" -> Icons.Rounded.Bolt
    "terratrail" -> Icons.Rounded.Explore
    "cozy" -> Icons.Rounded.Park
    "keystone" -> Icons.Rounded.Lock
    "ricochet" -> Icons.Rounded.AutoAwesome
    "pantry" -> Icons.Rounded.Restaurant
    "tnpay" -> Icons.Rounded.Contactless
    "paypal" -> Icons.Rounded.Payments
    "creator20" -> Icons.Rounded.WorkspacePremium
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun AppScreenshotPreview(
    app: AppEntity,
    slideIndex: Int,
    modifier: Modifier = Modifier
) {
    val primary = Color(app.accentColorHex)
    val secondary = Color(app.secondaryColorHex)
    val darkBackdrop = Color(0xFF0E1523)

    val slideTitles = if (app.isGame) {
        listOf(
            "Dynamic Gameplay",
            "Customize Loadout",
            "Explore Biomes",
            "Global Leaderboards"
        )
    } else {
        listOf(
            "Clean Workspace",
            "Smart Analytics",
            "Customizable Presets",
            "Private & Synced"
        )
    }

    val caption = slideTitles[slideIndex % slideTitles.size]

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.92f),
                            darkBackdrop
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (app.isGame) "60 FPS" else "v${app.version}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Interactive stylized mockup inside the screenshot card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF131B2E))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    when (slideIndex % 4) {
                        0 -> PrimaryMockupVisual(app, primary, secondary)
                        1 -> AnalyticsMockupVisual(primary, secondary, app.isGame)
                        2 -> GridControlsMockupVisual(primary, secondary, app.isGame)
                        else -> TimelineMockupVisual(app, primary, secondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryMockupVisual(app: AppEntity, primary: Color, secondary: Color) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(primary.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForKey(app.iconKey),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = app.name,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = app.category,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(primary.copy(alpha = 0.35f), secondary.copy(alpha = 0.35f))),
                cornerRadius = CornerRadius(24f, 24f),
                size = Size(w, h)
            )
            val path = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.25f, h * 0.35f, w * 0.45f, h * 0.9f, w * 0.7f, h * 0.28f)
                cubicTo(w * 0.85f, h * 0.1f, w * 0.92f, h * 0.45f, w, h * 0.2f)
            }
            drawPath(
                path = path,
                color = Color.White,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )
            drawCircle(color = secondary, radius = 10f, center = Offset(w * 0.7f, h * 0.28f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (idx == 0) primary else Color.White.copy(alpha = 0.09f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (app.isGame) listOf("Play", "Gear", "Map")[idx] else listOf("Active", "Layers", "Export")[idx],
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMockupVisual(primary: Color, secondary: Color, isGame: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (isGame) "SEASON PROGRESS" else "WEEKLY OVERVIEW",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            val heights = listOf(0.45f, 0.72f, 0.58f, 0.92f, 0.68f, 0.84f, 0.98f)
            heights.forEachIndexed { index, ratio ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((88 * ratio).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            if (index == heights.lastIndex) secondary else primary.copy(alpha = 0.75f)
                        )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isGame) "Rank #12 Global" else "+24% vs last week",
                color = secondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "98.4%",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GridControlsMockupVisual(primary: Color, secondary: Color, isGame: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isGame) "LOADOUT & RELICS" else "PRESET LIBRARY",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        repeat(2) { rowIdx ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(2) { colIdx ->
                    val highlighted = rowIdx == 0 && colIdx == 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (highlighted) {
                                    Brush.linearGradient(listOf(primary, secondary))
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.08f),
                                            Color.White.copy(alpha = 0.05f)
                                        )
                                    )
                                }
                            )
                            .padding(8.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = if (isGame) "Slot ${(rowIdx * 2) + colIdx + 1}" else "Preset ${(rowIdx * 2) + colIdx + 1}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineMockupVisual(app: AppEntity, primary: Color, secondary: Color) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = app.developer.uppercase(),
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        repeat(3) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (idx == 0) secondary else primary)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (idx == 0) 0.7f else if (idx == 1) 0.55f else 0.85f)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.8f))
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.42f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}
