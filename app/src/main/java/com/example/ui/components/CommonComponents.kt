package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.BilingualText
import com.example.ui.theme.*
import kotlin.math.abs

/**
 * Formats integer BDT amount with commas and optional Bangla numerals.
 */
fun formatBdt(amount: Int, lang: AppLanguage): String {
    val formatted = "%,d".format(amount)
    val digits = if (lang == AppLanguage.BENGALI) toBanglaDigits(formatted) else formatted
    return "৳ $digits"
}

fun toBanglaDigits(input: String): String {
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val sb = StringBuilder(input.length)
    for (c in input) {
        if (c in '0'..'9') sb.append(bnDigits[c - '0']) else sb.append(c)
    }
    return sb.toString()
}

/**
 * Subtle Bangladesh flag emblem pill (Deep Bottle Green with Crimson Sun).
 */
@Composable
fun BangladeshFlagBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 28.dp, height = 18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(BangladeshGreen)
            .border(0.6.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-1.5).dp)
                .size(9.dp)
                .clip(CircleShape)
                .background(BangladeshCrimson)
        )
    }
}

/**
 * Bilingual stacked header or label (Primary language bold, secondary subtle).
 */
@Composable
fun BilingualLabel(
    text: BilingualText,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.onSurface,
    secondaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    showSecondary: Boolean = true,
    maxLines: Int = 2
) {
    Column(modifier = modifier) {
        Text(
            text = text.primary(language),
            style = MaterialTheme.typography.titleMedium,
            color = primaryColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (showSecondary) {
            Text(
                text = text.secondary(language),
                style = MaterialTheme.typography.bodySmall,
                color = secondaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Glassmorphic surface card used over deep emerald gradients.
 */
@Composable
fun GlassSurfaceBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    fillAlpha: Float = 0.13f,
    borderAlpha: Float = 0.24f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.White.copy(alpha = fillAlpha))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = borderAlpha),
                        Color.White.copy(alpha = borderAlpha * 0.35f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        content = content
    )
}

/**
 * Premium Elevated Surface Card for light/dark crisp dashboards.
 */
@Composable
fun SovereignCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalBanglaIdColors.current.cardBorder,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = cardModifier,
        shape = shape,
        color = containerColor,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(content = content)
    }
}

/**
 * Compact Verified Government Pill.
 */
@Composable
fun VerifiedGovPill(
    language: AppLanguage,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = true
) {
    val bg = if (darkSurface) Color.White.copy(alpha = 0.16f) else EmeraldSoftContainer
    val fg = if (darkSurface) Color(0xFF6EE7B7) else BangladeshGreen
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(0.8.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.VerifiedUser,
            contentDescription = stringResource(R.string.cd_verified_badge),
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = if (language == AppLanguage.BENGALI) "যাচাইকৃত ডিজিটাল আইডি" else "Verified National ID",
            style = MaterialTheme.typography.labelSmall,
            color = if (darkSurface) Color.White else BottleGreenDeep,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Deterministic vector QR Code Matrix drawn cleanly via Jetpack Compose Canvas.
 */
@Composable
fun VectorQrCode(
    seed: String,
    modifier: Modifier = Modifier,
    moduleColor: Color = BottleGreenDeep,
    backgroundColor: Color = PureWhite,
    accentCenter: Boolean = true
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = 21
            val cellSize = size.minDimension / grid
            val offsetX = (size.width - cellSize * grid) / 2f
            val offsetY = (size.height - cellSize * grid) / 2f

            fun drawFinder(col: Int, row: Int) {
                val x = offsetX + col * cellSize
                val y = offsetY + row * cellSize
                drawRoundRect(
                    color = moduleColor,
                    topLeft = Offset(x, y),
                    size = Size(cellSize * 7, cellSize * 7),
                    cornerRadius = CornerRadius(cellSize * 0.8f)
                )
                drawRoundRect(
                    color = backgroundColor,
                    topLeft = Offset(x + cellSize, y + cellSize),
                    size = Size(cellSize * 5, cellSize * 5),
                    cornerRadius = CornerRadius(cellSize * 0.4f)
                )
                drawRoundRect(
                    color = moduleColor,
                    topLeft = Offset(x + cellSize * 2, y + cellSize * 2),
                    size = Size(cellSize * 3, cellSize * 3),
                    cornerRadius = CornerRadius(cellSize * 0.3f)
                )
            }

            drawFinder(0, 0)
            drawFinder(grid - 7, 0)
            drawFinder(0, grid - 7)

            val hashBase = seed.hashCode()
            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val inTopLeft = r < 8 && c < 8
                    val inTopRight = r < 8 && c >= grid - 8
                    val inBottomLeft = r >= grid - 8 && c < 8
                    val inCenterEmblem = accentCenter && r in 8..12 && c in 8..12
                    if (inTopLeft || inTopRight || inBottomLeft || inCenterEmblem) continue

                    val deterministicBit = abs((hashBase * 31 + r * 73 + c * 137 + r * c * 19)) % 11
                    if (deterministicBit < 5 || (r == 6 && c % 2 == 0) || (c == 6 && r % 2 == 0)) {
                        drawRoundRect(
                            color = moduleColor,
                            topLeft = Offset(offsetX + c * cellSize + 0.5f, offsetY + r * cellSize + 0.5f),
                            size = Size(cellSize - 1f, cellSize - 1f),
                            cornerRadius = CornerRadius(cellSize * 0.25f)
                        )
                    }
                }
            }

            if (accentCenter) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = BangladeshGreen,
                    radius = cellSize * 2.2f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = BangladeshCrimson,
                    radius = cellSize * 1.0f,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

/**
 * Animated contactless NFC pulsing rings visual.
 */
@Composable
fun AnimatedNfcPulse(
    modifier: Modifier = Modifier,
    ringColor: Color = EmeraldMint
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nfc_pulse")
    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse1"
    )
    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 530, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse2"
    )
    val pulse3 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 1060, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse3"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            listOf(pulse1, pulse2, pulse3).forEach { progress ->
                val alpha = (1f - progress).coerceIn(0f, 1f) * 0.65f
                drawCircle(
                    color = ringColor.copy(alpha = alpha),
                    radius = maxR * progress,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(BangladeshGreen, BottleGreenDeep)
                    )
                )
                .border(2.dp, EmeraldMint.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Nfc,
                contentDescription = stringResource(R.string.cd_nfc_wave),
                tint = PureWhite,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

/**
 * Reusable sub-screen top bar with bilingual title and back navigation.
 */
@Composable
fun SubScreenTopBar(
    title: BilingualText,
    language: AppLanguage,
    onBack: () -> Unit,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("subscreen_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = title.primary(language),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = title.secondary(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}

/**
 * Small status chip with dot indicator.
 */
@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(contentColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Verified toast/banner bar shown after Allow/Deny or payment.
 */
@Composable
fun VerifiedActionBanner(
    message: String,
    subtext: String,
    isSuccess: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSuccess) BottleGreen else CrimsonDeep
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onDismiss() },
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isSuccess) Color(0xFF6EE7B7) else Color(0xFFFFB4BE),
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp
                )
            }
        }
    }
}
