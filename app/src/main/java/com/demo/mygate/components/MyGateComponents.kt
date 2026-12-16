package com.demo.mygate.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.demo.mygate.R
import com.demo.mygate.theme.MyGateThemeTokens
import kotlin.random.Random

@Composable
fun ProfileAvatar(
    photoUri: String?,
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    borderWidth: Dp = 0.dp,
) {
    val initials = name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "SK" }

    val baseModifier = modifier
        .size(size)
        .clip(CircleShape)
        .let { m ->
            if (borderColor != null && borderWidth > 0.dp) {
                m.border(borderWidth, borderColor, CircleShape)
            } else {
                m
            }
        }

    Box(
        modifier = baseModifier.background(
            Brush.linearGradient(
                colors = listOf(Color(0xFF2B3445), Color(0xFF111827)),
            ),
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.cd_profile_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
            )
        }
    }
}

@Composable
fun SimpleBackTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    val colors = MyGateThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceCard)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = colors.textPrimary,
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

@Composable
fun SectionGapDivider(height: Dp = 8.dp) {
    val colors = MyGateThemeTokens.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(colors.sectionGapBg),
    )
}

@Composable
fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeBg: Color? = null,
    badgeTextColor: Color? = null,
    showChevron: Boolean = true,
) {
    val colors = MyGateThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.iconCircleBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!badgeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(badgeBg ?: colors.idPillGrey)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = badgeTextColor ?: colors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_chevron),
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun QrCodeVectorCanvas(
    code: String,
    modifier: Modifier = Modifier,
    foregroundColor: Color = Color(0xFF0E1012),
) {
    Canvas(modifier = modifier) {
        val gridCount = 25
        val cell = size.minDimension / gridCount
        // Synthetic demo seed salted so this never reproduces any real gate QR code
        val rng = Random(("DEMO_QR_STYLE_$code").hashCode() xor 0x3C71B429)

        // 1. Build a 25x25 synthetic module grid
        val grid = Array(gridCount) { BooleanArray(gridCount) }

        fun isReserved(r: Int, c: Int): Boolean {
            val inTopLeft = r < 8 && c < 8
            val inTopRight = r < 8 && c >= gridCount - 8
            val inBottomLeft = r >= gridCount - 8 && c < 8
            val inAlignment = r in 16..20 && c in 16..20
            val inCenterLogo = r in 9..15 && c in 9..15
            return inTopLeft || inTopRight || inBottomLeft || inAlignment || inCenterLogo
        }

        for (r in 0 until gridCount) {
            for (c in 0 until gridCount) {
                if (isReserved(r, c)) continue
                val isTiming = (r == 6 && c in 8..(gridCount - 9)) || (c == 6 && r in 8..(gridCount - 9))
                grid[r][c] = if (isTiming) {
                    (r + c) % 2 == 0
                } else {
                    rng.nextFloat() < 0.50f
                }
            }
        }

        // 2. Draw 3 rounded 7x7 corner finder squares
        fun drawRoundedFinder(startCol: Int, startRow: Int) {
            drawRoundRect(
                color = foregroundColor,
                topLeft = Offset((startCol + 0.5f) * cell, (startRow + 0.5f) * cell),
                size = Size(6f * cell, 6f * cell),
                cornerRadius = CornerRadius(cell * 1.15f, cell * 1.15f),
                style = Stroke(width = cell),
            )
            drawRoundRect(
                color = foregroundColor,
                topLeft = Offset((startCol + 2f) * cell, (startRow + 2f) * cell),
                size = Size(3f * cell, 3f * cell),
                cornerRadius = CornerRadius(cell * 0.55f, cell * 0.55f),
            )
        }

        drawRoundedFinder(0, 0)
        drawRoundedFinder(gridCount - 7, 0)
        drawRoundedFinder(0, gridCount - 7)

        // 3. Draw bottom-right 5x5 alignment box
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(16.5f * cell, 16.5f * cell),
            size = Size(4f * cell, 4f * cell),
            cornerRadius = CornerRadius(cell * 0.8f, cell * 0.8f),
            style = Stroke(width = cell),
        )
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(18f * cell, 18f * cell),
            size = Size(cell, cell),
            cornerRadius = CornerRadius(cell * 0.42f, cell * 0.42f),
        )

        // 4. Draw smooth fluid/connected data modules (adjacent cells merge cleanly, outer tips stay rounded)
        val moduleRadius = CornerRadius(cell * 0.44f, cell * 0.44f)
        val seam = cell * 0.03f
        for (r in 0 until gridCount) {
            for (c in 0 until gridCount) {
                if (!grid[r][c]) continue

                val hasTop = r > 0 && grid[r - 1][c]
                val hasBottom = r < gridCount - 1 && grid[r + 1][c]
                val hasLeft = c > 0 && grid[r][c - 1]
                val hasRight = c < gridCount - 1 && grid[r][c + 1]

                // Base rounded cell
                drawRoundRect(
                    color = foregroundColor,
                    topLeft = Offset(c * cell, r * cell),
                    size = Size(cell, cell),
                    cornerRadius = moduleRadius,
                )

                // Smoothly join sides that touch a neighboring filled cell
                if (hasRight) {
                    drawRect(
                        color = foregroundColor,
                        topLeft = Offset((c + 0.5f) * cell, r * cell),
                        size = Size(cell * 0.5f + seam, cell),
                    )
                }
                if (hasLeft) {
                    drawRect(
                        color = foregroundColor,
                        topLeft = Offset(c * cell - seam, r * cell),
                        size = Size(cell * 0.5f + seam, cell),
                    )
                }
                if (hasBottom) {
                    drawRect(
                        color = foregroundColor,
                        topLeft = Offset(c * cell, (r + 0.5f) * cell),
                        size = Size(cell, cell * 0.5f + seam),
                    )
                }
                if (hasTop) {
                    drawRect(
                        color = foregroundColor,
                        topLeft = Offset(c * cell, r * cell - seam),
                        size = Size(cell, cell * 0.5f + seam),
                    )
                }
            }
        }

        // 5. Center miniature geometric emblem inside clean white clearing (cols 10..14, rows 10..14)
        val ox = 10f * cell
        val oy = 10f * cell
        val u = (5f * cell) / 24f
        val miniR = CornerRadius(1.1f * u, 1.1f * u)

        // Top-left short vertical bar
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 1.5f * u, oy + 5.5f * u),
            size = Size(3.8f * u, 6.8f * u),
            cornerRadius = miniR,
        )
        // Top-right stylized 'm' arch
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 6.8f * u, oy + 2.2f * u),
            size = Size(15.7f * u, 3.8f * u),
            cornerRadius = miniR,
        )
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 12.0f * u, oy + 4.0f * u),
            size = Size(3.8f * u, 8.3f * u),
            cornerRadius = miniR,
        )
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 18.7f * u, oy + 4.0f * u),
            size = Size(3.8f * u, 8.3f * u),
            cornerRadius = miniR,
        )
        // Bottom-left hollow square
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 1.5f * u, oy + 14.3f * u),
            size = Size(11.6f * u, 8.2f * u),
            cornerRadius = CornerRadius(1.5f * u, 1.5f * u),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(ox + 4.8f * u, oy + 16.7f * u),
            size = Size(5.0f * u, 3.4f * u),
            cornerRadius = CornerRadius(0.6f * u, 0.6f * u),
        )
        // Bottom-right inverted-L ('r') shape
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 15.2f * u, oy + 14.3f * u),
            size = Size(3.8f * u, 8.2f * u),
            cornerRadius = miniR,
        )
        drawRoundRect(
            color = foregroundColor,
            topLeft = Offset(ox + 15.2f * u, oy + 14.3f * u),
            size = Size(7.3f * u, 3.6f * u),
            cornerRadius = miniR,
        )
    }
}

@Composable
fun SheetHeaderRow(
    title: String,
    subtitle: String? = null,
) {
    val colors = MyGateThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}
// END OF FILE