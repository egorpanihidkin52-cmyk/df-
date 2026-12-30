package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.formatRub
import com.example.data.model.PriceHistoryPoint
import com.example.ui.theme.MontserratFamily
import com.example.ui.theme.SpBgSecondary
import com.example.ui.theme.SpError
import com.example.ui.theme.SpErrorContainer
import com.example.ui.theme.SpPurpleDim
import com.example.ui.theme.SpPurpleGlow
import com.example.ui.theme.SpPurpleNeon
import com.example.ui.theme.SpPurplePrimary
import com.example.ui.theme.SpSuccess
import com.example.ui.theme.SpSuccessContainer
import com.example.ui.theme.SpSurfaceBorder
import com.example.ui.theme.SpSurfaceCard
import com.example.ui.theme.SpTextSecondary

/**
 * Official geometric EF monogram rendered natively with Jetpack Compose Canvas.
 */
@Composable
fun EfMonogramBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(SpPurpleDim.copy(alpha = 0.85f), SpBgSecondary)
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(SpPurpleGlow, SpPurplePrimary, SpPurpleNeon)
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "EF",
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.36f).sp,
            letterSpacing = 1.sp,
            color = Color.White
        )
    }
}

@Composable
fun BrandHeaderLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EfMonogramBadge(size = 40.dp)
        Column {
            Text(
                text = "SmartPrice",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.3).sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "by EF",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = SpPurpleGlow
            )
        }
    }
}

@Composable
fun NeonPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = SpSurfaceCard,
            disabledContentColor = SpTextSecondary
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = SpPurplePrimary,
                spotColor = SpPurpleNeon
            )
            .background(
                brush = if (enabled) {
                    Brush.horizontalGradient(listOf(SpPurplePrimary, SpPurpleNeon))
                } else {
                    Brush.horizontalGradient(listOf(SpSurfaceCard, SpSurfaceCard))
                },
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun NeonSurfaceCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SpSurfaceBorder,
    glow: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = SpSurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            brush = if (glow) {
                Brush.linearGradient(listOf(SpPurpleNeon.copy(alpha = 0.8f), SpPurplePrimary.copy(alpha = 0.35f)))
            } else {
                Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.5f)))
            }
        ),
        tonalElevation = if (glow) 6.dp else 2.dp
    ) {
        content()
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            androidx.compose.material3.TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = SpPurpleGlow
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    isSuccess: Boolean = false,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isSuccess -> SpSuccessContainer
        isError -> SpErrorContainer
        else -> SpPurpleDim.copy(alpha = 0.55f)
    }
    val fg = when {
        isSuccess -> SpSuccess
        isError -> SpError
        else -> SpPurpleGlow
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun OfflineBanner(isOnline: Boolean) {
    AnimatedVisibility(visible = !isOnline) {
        Surface(
            color = SpErrorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = "Нет подключения",
                    tint = SpError,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Нет подключения к интернету. Показаны сохранённые данные.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    NeonSurfaceCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SpPurpleDim.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SpPurpleGlow,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = SpTextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                NeonPrimaryButton(
                    text = actionLabel,
                    onClick = onAction
                )
            }
        }
    }
}

@Composable
fun PriceHistoryChart(
    points: List<PriceHistoryPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Text(
            text = "История цен ещё не накоплена. Точки появятся после подключения магазинов или добавления проверенных цен.",
            style = MaterialTheme.typography.bodySmall,
            color = SpTextSecondary
        )
        return
    }
    val minPrice = points.minOf { it.priceRub }
    val maxPrice = points.maxOf { it.priceRub }
    val range = (maxPrice - minPrice).coerceAtLeast(1L)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Мин: ${formatRub(minPrice)}",
                style = MaterialTheme.typography.labelSmall,
                color = SpSuccess
            )
            Text(
                text = "Макс: ${formatRub(maxPrice)}",
                style = MaterialTheme.typography.labelSmall,
                color = SpPurpleGlow
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SpBgSecondary)
                .padding(16.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = if (points.size > 1) w / (points.size - 1) else w / 2f

            // Subtle horizontal grid lines
            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(
                    color = SpSurfaceBorder.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val linePath = Path()
            val fillPath = Path()
            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size > 1) idx * stepX else w / 2f
                val normalized = (pt.priceRub - minPrice).toFloat() / range.toFloat()
                val y = h - (normalized * h * 0.85f + h * 0.08f)
                Offset(x, y)
            }
            coords.forEachIndexed { i, p ->
                if (i == 0) {
                    linePath.moveTo(p.x, p.y)
                    fillPath.moveTo(p.x, h)
                    fillPath.lineTo(p.x, p.y)
                } else {
                    linePath.lineTo(p.x, p.y)
                    fillPath.lineTo(p.x, p.y)
                }
            }
            if (coords.isNotEmpty()) {
                fillPath.lineTo(coords.last().x, h)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(SpPurpleNeon.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(SpPurplePrimary, SpPurpleNeon, SpSuccess)),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                coords.forEach { p ->
                    drawCircle(color = SpPurpleGlow, radius = 4.5.dp.toPx(), center = p)
                    drawCircle(color = SpBgSecondary, radius = 2.dp.toPx(), center = p)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().dateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = SpTextSecondary
            )
            if (points.size > 1) {
                Text(
                    text = points.last().dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SpTextSecondary
                )
            }
        }
    }
}
