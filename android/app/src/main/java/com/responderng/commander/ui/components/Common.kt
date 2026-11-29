package com.responderng.commander.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.responderng.commander.data.Diagnostics
import com.responderng.commander.ui.theme.Amber
import com.responderng.commander.ui.theme.Cyan
import com.responderng.commander.ui.theme.Danger
import com.responderng.commander.ui.theme.Ink
import com.responderng.commander.ui.theme.Line
import com.responderng.commander.ui.theme.Mist
import com.responderng.commander.ui.theme.MistDim
import com.responderng.commander.ui.theme.Mono
import com.responderng.commander.ui.theme.Neon
import com.responderng.commander.ui.theme.OnNeon
import com.responderng.commander.ui.theme.Panel as PanelColor
import com.responderng.commander.ui.theme.PanelHigh
import com.responderng.commander.ui.theme.Plasma
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PanelColor)
            .border(1.dp, accent ?: Line, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        content = content,
    )
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(),
            color = Neon,
            fontFamily = Mono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
fun MonoText(
    text: String,
    color: Color = Mist,
    size: Int = 12,
    weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = color,
        fontFamily = Mono,
        fontSize = size.sp,
        fontWeight = weight,
        modifier = modifier,
    )
}

@Composable
fun Pill(text: String, color: Color = MistDim, filled: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (filled) color.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = text.uppercase(),
            color = color,
            fontFamily = Mono,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun KeyValue(key: String, value: String, valueColor: Color = Mist) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            key.uppercase(),
            color = MistDim,
            fontFamily = Mono,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.width(86.dp),
        )
        Text(
            value,
            color = valueColor,
            fontSize = 11.sp,
            fontFamily = Mono,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Line.copy(alpha = 0.6f)))
}

@Composable
fun Hint(text: String, color: Color = MistDim) {
    Text(
        text = text,
        color = color,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = Line, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Mist, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Spacer(Modifier.height(6.dp))
        Text(body, color = MistDim, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 17.sp)
    }
}

/** The signature element: a live radar scope that reacts to the session. */
@Composable
fun RadarScope(
    active: Boolean,
    alert: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        alert -> Plasma
        active -> Neon
        else -> Cyan
    }
    val transition = rememberInfiniteTransition(label = "radar")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (active) 2200 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sweep",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Canvas(modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        listOf(0.34f, 0.60f, 0.86f).forEach { f ->
            drawCircle(Line.copy(alpha = 0.5f), radius * f, center, style = Stroke(1.dp.toPx()))
        }
        drawLine(
            Line.copy(alpha = 0.35f),
            Offset(center.x - radius * 0.86f, center.y),
            Offset(center.x + radius * 0.86f, center.y),
            1.dp.toPx(),
        )
        drawLine(
            Line.copy(alpha = 0.35f),
            Offset(center.x, center.y - radius * 0.86f),
            Offset(center.x, center.y + radius * 0.86f),
            1.dp.toPx(),
        )

        rotate(sweep) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(
                        accent.copy(alpha = 0f),
                        accent.copy(alpha = 0.20f),
                        accent.copy(alpha = 0.85f),
                    ),
                    center = center,
                ),
                startAngle = -22f,
                sweepAngle = 44f,
                useCenter = true,
                topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
                size = Size(radius * 1.72f, radius * 1.72f),
            )
        }

        drawCircle(accent.copy(alpha = 0.05f + 0.10f * pulse), radius * 0.28f, center)
        drawCircle(accent, radius * 0.055f, center)
        drawCircle(accent.copy(alpha = 0.55f), radius * 0.115f, center, style = Stroke(1.5.dp.toPx()))

        listOf(0.55f to -40f, 0.70f to 118f, 0.44f to 208f, 0.76f to 300f).forEach { (r, deg) ->
            val a = deg * PI / 180.0
            val p = Offset(
                center.x + (radius * r * cos(a)).toFloat(),
                center.y + (radius * r * sin(a)).toFloat(),
            )
            drawCircle(accent.copy(alpha = 0.75f), 2.2.dp.toPx(), p)
        }
    }
}

@Composable
fun GlowActionButton(
    text: String,
    icon: ImageVector,
    active: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (active) Danger else Neon
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = if (enabled) 18.dp else 0.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.45f),
                spotColor = accent.copy(alpha = 0.45f),
            )
            .clip(shape)
            .background(if (active) Danger.copy(alpha = 0.14f) else Neon.copy(alpha = 0.12f))
            .border(1.4.dp, accent.copy(alpha = if (enabled) 0.9f else 0.3f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text,
                color = accent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
fun GhostButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(11.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(PanelHigh)
            .border(1.dp, Line, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = Mist, fontFamily = Mono, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}

@Composable
fun <T> Segmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Ink)
            .border(1.dp, Line, RoundedCornerShape(12.dp))
            .padding(4.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) Neon.copy(alpha = 0.15f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (active) Neon.copy(alpha = 0.6f) else Color.Transparent,
                        RoundedCornerShape(9.dp),
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (active) Neon else MistDim,
                    fontFamily = Mono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
            }
        }
    }
}

@Composable
fun NeonToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    hint: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = if (enabled) Mist else MistDim, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (hint != null) {
                Text(hint, color = MistDim, fontSize = 10.sp, lineHeight = 14.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnNeon,
                checkedTrackColor = Neon,
                uncheckedThumbColor = MistDim,
                uncheckedTrackColor = PanelHigh,
                uncheckedBorderColor = Line,
            ),
        )
    }
}

@Composable
fun DiagChip(label: String, check: Diagnostics.Check) {
    val color = when (check) {
        Diagnostics.Check.OK -> Neon
        Diagnostics.Check.FAIL -> Danger
        Diagnostics.Check.RUNNING -> Amber
        Diagnostics.Check.PENDING -> MistDim
    }
    val state = when (check) {
        Diagnostics.Check.OK -> "OK"
        Diagnostics.Check.FAIL -> "FAIL"
        Diagnostics.Check.RUNNING -> "…"
        Diagnostics.Check.PENDING -> "—"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(
            "$label $state",
            color = color,
            fontFamily = Mono,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun DiagRow(label: String, check: Diagnostics.Check) {
    val color = when (check) {
        Diagnostics.Check.OK -> Neon
        Diagnostics.Check.FAIL -> Danger
        Diagnostics.Check.RUNNING -> Amber
        Diagnostics.Check.PENDING -> MistDim
    }
    val state = when (check) {
        Diagnostics.Check.OK -> "ONLINE"
        Diagnostics.Check.FAIL -> "FAILED"
        Diagnostics.Check.RUNNING -> "CHECKING"
        Diagnostics.Check.PENDING -> "PENDING"
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(9.dp))
        Text(label, color = Mist, fontFamily = Mono, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(state, color = color, fontFamily = Mono, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}
