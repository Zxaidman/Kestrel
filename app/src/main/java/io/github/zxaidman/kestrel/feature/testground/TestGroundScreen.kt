package io.github.zxaidman.kestrel.feature.testground

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zxaidman.kestrel.core.diagnostics.ControlReading
import io.github.zxaidman.kestrel.core.diagnostics.PadDirection
import io.github.zxaidman.kestrel.core.diagnostics.ProofBoard
import io.github.zxaidman.kestrel.core.input.ControlForm
import io.github.zxaidman.kestrel.core.input.GamepadControl
import io.github.zxaidman.kestrel.ui.components.KCollapsibleCard
import io.github.zxaidman.kestrel.ui.components.KTag
import io.github.zxaidman.kestrel.ui.components.KTagTone
import io.github.zxaidman.kestrel.ui.theme.CARD_CORNER
import io.github.zxaidman.kestrel.ui.theme.KButton
import io.github.zxaidman.kestrel.ui.theme.KOutlinedButton
import io.github.zxaidman.kestrel.ui.theme.KestrelSignalColors
import io.github.zxaidman.kestrel.ui.theme.LocalKestrelSignals

/**
 * Interactive contoured gamepad test ground.
 *
 * **Nothing here creates input.** It observes the events the platform delivers to this window,
 * rendering every button, trigger, 8-way D-pad direction, and dual analog stick live on an
 * ergonomic controller silhouette, backed by theme-safe [LocalKestrelSignals] (`BUG-55` fixed).
 */
@Composable
public fun TestGroundScreen(
    state: TestGroundState,
    onClose: () -> Unit,
    showDoneButton: Boolean = true,
) {
    val board = state.board
    val signals = LocalKestrelSignals.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Test Ground",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Press every control on your virtual or physical pad to prove it end-to-end.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            KOutlinedButton(onClick = state::clear) {
                Text("Reset")
            }
        }

        // Progress Summary Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(CARD_CORNER),
            color = signals.surface1,
            border = BorderStroke(1.dp, signals.border),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${board.provenCount} / ${board.total} proven",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = if (board.provenCount == board.total) signals.provenText else MaterialTheme.colorScheme.onSurface,
                    )
                    KTag(
                        text = if (board.unproven.isEmpty()) "All proven ✓" else "${board.unproven.size} remaining",
                        tone = if (board.unproven.isEmpty()) KTagTone.PROVEN else KTagTone.PARTIAL,
                    )
                }
                LinearProgressIndicator(
                    progress = { (board.provenCount.toFloat() / board.total.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = signals.proven,
                    trackColor = signals.surface3,
                )
                Text(
                    text = "from ${state.source} · ${state.events} events",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Ergonomic Controller Silhouette
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(CARD_CORNER),
            color = signals.surface1,
            border = BorderStroke(1.dp, signals.border),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Live Analog L2 / R2 Trigger Pull Bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TriggerMiniBar(
                        reading = board.reading(GamepadControl.LEFT_TRIGGER),
                        signals = signals,
                        modifier = Modifier.weight(1f),
                    )
                    TriggerMiniBar(
                        reading = board.reading(GamepadControl.RIGHT_TRIGGER),
                        signals = signals,
                        modifier = Modifier.weight(1f),
                    )
                }

                ControllerSilhouette(
                    board = board,
                    signals = signals,
                    onSurface = MaterialTheme.colorScheme.onSurface,
                    onSurfaceMuted = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().aspectRatio(360f / 252f),
                )
            }
        }

        // Collapsible Detailed Breakdown
        val provenButtons = GamepadControl.entries.count { it.form == ControlForm.BUTTON && board.reading(it).proven }
        val totalButtons = GamepadControl.entries.count { it.form == ControlForm.BUTTON }
        val dpadReading = board.reading(GamepadControl.DPAD)

        KCollapsibleCard(
            title = "Proof Breakdown",
            tagText = "$provenButtons / $totalButtons · ${dpadReading.directions.size} / 8 D-pad",
            tagTone = if (board.unproven.isEmpty()) KTagTone.PROVEN else KTagTone.NEUTRAL,
            initiallyExpanded = false,
        ) {
            Grid(GamepadControl.entries.filter { it.form == ControlForm.BUTTON }) { control ->
                Tile(board.reading(control), signals)
            }

            if (board.unproven.isNotEmpty()) {
                Text(
                    text = "Remaining: " + board.unproven.joinToString(", ") { it.defaultLabel },
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = signals.partialText,
                )
            }
        }

        if (showDoneButton) {
            KButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                Text("Done")
            }
        }
    }
}

@Composable
private fun TriggerMiniBar(
    reading: ControlReading,
    signals: KestrelSignalColors,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = reading.control.defaultLabel,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "now %.2f · best %.2f".format(if (reading.active) reading.magnitude else 0.0, reading.magnitude),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { reading.magnitude.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = when {
                reading.proven -> signals.proven
                reading.seen -> signals.partial
                else -> signals.accent
            },
            trackColor = signals.surface3,
        )
    }
}

@Composable
private fun ControllerSilhouette(
    board: ProofBoard,
    signals: KestrelSignalColors,
    onSurface: Color,
    onSurfaceMuted: Color,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val sx = size.width / 360f
        val sy = size.height / 252f
        fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)
        val strokeW = 2.5f * sx

        // L2 & R2 Triggers above L1 / R1
        drawTriggerShape(
            reading = board.reading(GamepadControl.LEFT_TRIGGER),
            left = 62f * sx,
            top = 8f * sy,
            width = 46f * sx,
            height = 17f * sy,
            label = "L2",
            signals = signals,
            defaultText = onSurface,
            measurer = textMeasurer,
            scale = sx,
        )
        drawTriggerShape(
            reading = board.reading(GamepadControl.RIGHT_TRIGGER),
            left = 252f * sx,
            top = 8f * sy,
            width = 46f * sx,
            height = 17f * sy,
            label = "R2",
            signals = signals,
            defaultText = onSurface,
            measurer = textMeasurer,
            scale = sx,
        )

        // L1 & R1 Shoulder Bumpers
        drawButtonPill(
            reading = board.reading(GamepadControl.LEFT_BUMPER),
            left = 56f * sx,
            top = 28f * sy,
            width = 56f * sx,
            height = 16f * sy,
            label = "L1",
            signals = signals,
            defaultText = onSurface,
            measurer = textMeasurer,
            scale = sx,
        )
        drawButtonPill(
            reading = board.reading(GamepadControl.RIGHT_BUMPER),
            left = 248f * sx,
            top = 28f * sy,
            width = 56f * sx,
            height = 16f * sy,
            label = "R1",
            signals = signals,
            defaultText = onSurface,
            measurer = textMeasurer,
            scale = sx,
        )

        // Main Ergonomic Controller Body
        val body = Path().apply {
            moveTo(108f * sx, 40f * sy)
            lineTo(252f * sx, 40f * sy)
            cubicTo(282f * sx, 40f * sy, 308f * sx, 60f * sy, 318f * sx, 98f * sy)
            lineTo(336f * sx, 170f * sy)
            cubicTo(344f * sx, 204f * sy, 326f * sx, 234f * sy, 296f * sx, 234f * sy)
            cubicTo(272f * sx, 234f * sy, 256f * sx, 214f * sy, 242f * sx, 186f * sy)
            lineTo(228f * sx, 160f * sy)
            lineTo(132f * sx, 160f * sy)
            lineTo(118f * sx, 186f * sy)
            cubicTo(104f * sx, 214f * sy, 88f * sx, 234f * sy, 64f * sx, 234f * sy)
            cubicTo(34f * sx, 234f * sy, 16f * sx, 204f * sy, 24f * sx, 170f * sy)
            lineTo(42f * sx, 98f * sy)
            cubicTo(52f * sx, 60f * sy, 78f * sx, 40f * sy, 108f * sx, 40f * sy)
            close()
        }
        drawPath(body, color = signals.surface2)
        drawPath(body, color = signals.border, style = Stroke(width = strokeW, join = StrokeJoin.Round))

        // Grip Seam Lines
        val leftSeam = Path().apply {
            moveTo(24f * sx, 178f * sy)
            quadraticTo(55f * sx, 188f * sy, 86f * sx, 210f * sy)
        }
        val rightSeam = Path().apply {
            moveTo(336f * sx, 178f * sy)
            quadraticTo(305f * sx, 188f * sy, 274f * sx, 210f * sy)
        }
        drawPath(leftSeam, color = signals.border, style = Stroke(width = 1.8f * sx, cap = StrokeCap.Round))
        drawPath(rightSeam, color = signals.border, style = Stroke(width = 1.8f * sx, cap = StrokeCap.Round))

        // Left Cross D-Pad (8-Way)
        val dpad = board.reading(GamepadControl.DPAD)
        val dCx = 86f * sx
        val dCy = 104f * sy
        drawRoundRect(
            color = signals.surface1,
            topLeft = Offset(dCx - 12f * sx, dCy - 34f * sy),
            size = Size(24f * sx, 68f * sy),
            cornerRadius = CornerRadius(4f * sx, 4f * sx),
        )
        drawRoundRect(
            color = signals.surface1,
            topLeft = Offset(dCx - 34f * sx, dCy - 12f * sy),
            size = Size(68f * sx, 24f * sy),
            cornerRadius = CornerRadius(4f * sx, 4f * sx),
        )
        drawDpadArm(dCx, dCy - 21f * sy, 18f * sx, 18f * sy, PadDirection.UP in dpad.directions, signals)
        drawDpadArm(dCx, dCy + 21f * sy, 18f * sx, 18f * sy, PadDirection.DOWN in dpad.directions, signals)
        drawDpadArm(dCx - 21f * sx, dCy, 18f * sx, 18f * sy, PadDirection.LEFT in dpad.directions, signals)
        drawDpadArm(dCx + 21f * sx, dCy, 18f * sx, 18f * sy, PadDirection.RIGHT in dpad.directions, signals)
        drawDpadCorner(dCx - 20f * sx, dCy - 20f * sy, 5f * sx, PadDirection.UP_LEFT in dpad.directions, signals)
        drawDpadCorner(dCx + 20f * sx, dCy - 20f * sy, 5f * sx, PadDirection.UP_RIGHT in dpad.directions, signals)
        drawDpadCorner(dCx - 20f * sx, dCy + 20f * sy, 5f * sx, PadDirection.DOWN_LEFT in dpad.directions, signals)
        drawDpadCorner(dCx + 20f * sx, dCy + 20f * sy, 5f * sx, PadDirection.DOWN_RIGHT in dpad.directions, signals)

        // Center Menu Buttons: SEL & STR
        drawButtonPill(
            reading = board.reading(GamepadControl.SELECT),
            left = 140f * sx,
            top = 96f * sy,
            width = 24f * sx,
            height = 13f * sy,
            label = "SEL",
            signals = signals,
            defaultText = onSurfaceMuted,
            measurer = textMeasurer,
            scale = sx,
        )
        drawButtonPill(
            reading = board.reading(GamepadControl.START),
            left = 196f * sx,
            top = 96f * sy,
            width = 24f * sx,
            height = 13f * sy,
            label = "STR",
            signals = signals,
            defaultText = onSurfaceMuted,
            measurer = textMeasurer,
            scale = sx,
        )

        // Right ABXY Diamond
        val abxyCx = 274f * sx
        val abxyCy = 104f * sy
        val btnR = 11.5f * sx
        val d = 24f * sx
        drawCircleButton(board.reading(GamepadControl.Y), Offset(abxyCx, abxyCy - d), btnR, "Y", signals, onSurface, textMeasurer, sx)
        drawCircleButton(board.reading(GamepadControl.X), Offset(abxyCx - d, abxyCy), btnR, "X", signals, onSurface, textMeasurer, sx)
        drawCircleButton(board.reading(GamepadControl.B), Offset(abxyCx + d, abxyCy), btnR, "B", signals, onSurface, textMeasurer, sx)
        drawCircleButton(board.reading(GamepadControl.A), Offset(abxyCx, abxyCy + d), btnR, "A", signals, onSurface, textMeasurer, sx)

        // Symmetrical Analog Sticks (LS / RS) + L3 / R3 Pills
        drawStickWell(board.reading(GamepadControl.LEFT_STICK), pt(136f, 162f), 28f * sx, "LS", signals, onSurface, textMeasurer, sx)
        drawStickWell(board.reading(GamepadControl.RIGHT_STICK), pt(224f, 162f), 28f * sx, "RS", signals, onSurface, textMeasurer, sx)

        drawButtonPill(
            reading = board.reading(GamepadControl.LEFT_STICK_PRESS),
            left = 121f * sx,
            top = 200f * sy,
            width = 30f * sx,
            height = 14f * sy,
            label = "L3",
            signals = signals,
            defaultText = onSurface,
            measurer = textMeasurer,
            scale = sx,
        )
        drawButtonPill(
            reading = board.reading(GamepadControl.RIGHT_STICK_PRESS),
            left = 209f * sx,
            top = 200f * sy,
            width = 30f * sx,
            height = 14f * sy,
            label = "R3",
            signals = signals,
            defaultText = onSurface,
            measurer = textMeasurer,
            scale = sx,
        )
    }
}

private fun stateColors(reading: ControlReading, signals: KestrelSignalColors, defaultText: Color): Pair<Color, Color> = when {
    reading.active -> signals.held to signals.onHeld
    reading.proven -> signals.proven to signals.onProven
    reading.seen -> signals.partial to signals.onPartial
    else -> signals.surface3 to defaultText
}

private fun DrawScope.drawTriggerShape(
    reading: ControlReading,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    label: String,
    signals: KestrelSignalColors,
    defaultText: Color,
    measurer: TextMeasurer,
    scale: Float,
) {
    val (bg, fg) = stateColors(reading, signals, defaultText)
    drawRoundRect(
        color = bg,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(6f * scale, 6f * scale),
    )
    drawRoundRect(
        color = if (reading.proven || reading.active) Color.Transparent else signals.border,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(6f * scale, 6f * scale),
        style = Stroke(1.5f * scale),
    )
    val measured = measurer.measure(
        text = label,
        style = TextStyle(color = fg, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
    )
    drawText(
        measured,
        topLeft = Offset(left + (width - measured.size.width) / 2f, top + (height - measured.size.height) / 2f),
    )
}

private fun DrawScope.drawButtonPill(
    reading: ControlReading,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    label: String,
    signals: KestrelSignalColors,
    defaultText: Color,
    measurer: TextMeasurer,
    scale: Float,
) {
    val (bg, fg) = stateColors(reading, signals, defaultText)
    drawRoundRect(
        color = bg,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(height / 2f, height / 2f),
    )
    drawRoundRect(
        color = if (reading.proven || reading.active) Color.Transparent else signals.border,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(height / 2f, height / 2f),
        style = Stroke(1.5f * scale),
    )
    val measured = measurer.measure(
        text = label,
        style = TextStyle(color = fg, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
    )
    drawText(
        measured,
        topLeft = Offset(left + (width - measured.size.width) / 2f, top + (height - measured.size.height) / 2f),
    )
}

private fun DrawScope.drawCircleButton(
    reading: ControlReading,
    center: Offset,
    radius: Float,
    label: String,
    signals: KestrelSignalColors,
    defaultText: Color,
    measurer: TextMeasurer,
    scale: Float,
) {
    val (bg, fg) = stateColors(reading, signals, defaultText)
    drawCircle(color = bg, radius = radius, center = center)
    drawCircle(
        color = if (reading.proven || reading.active) Color.Transparent else signals.border,
        radius = radius,
        center = center,
        style = Stroke(1.8f * scale),
    )
    val measured = measurer.measure(
        text = label,
        style = TextStyle(color = fg, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
    )
    drawText(
        measured,
        topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f),
    )
}

private fun DrawScope.drawStickWell(
    reading: ControlReading,
    center: Offset,
    wellRadius: Float,
    label: String,
    signals: KestrelSignalColors,
    defaultText: Color,
    measurer: TextMeasurer,
    scale: Float,
) {
    drawCircle(color = signals.surface1, radius = wellRadius, center = center)
    drawCircle(
        color = if (reading.proven) signals.proven else signals.border,
        radius = wellRadius,
        center = center,
        style = Stroke(2f * scale),
    )
    val travel = wellRadius * 0.42f
    val knobCenter = Offset(
        x = center.x + reading.x.toFloat().coerceIn(-1f, 1f) * travel,
        y = center.y + reading.y.toFloat().coerceIn(-1f, 1f) * travel,
    )
    val (bg, fg) = stateColors(reading, signals, defaultText)
    val knobRadius = wellRadius * 0.56f
    drawCircle(color = bg, radius = knobRadius, center = knobCenter)
    drawCircle(
        color = if (reading.active || reading.proven) Color.Transparent else signals.accent,
        radius = knobRadius,
        center = knobCenter,
        style = Stroke(1.8f * scale),
    )
    val measured = measurer.measure(
        text = label,
        style = TextStyle(color = fg, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
    )
    drawText(
        measured,
        topLeft = Offset(knobCenter.x - measured.size.width / 2f, knobCenter.y - measured.size.height / 2f),
    )
}

private fun DrawScope.drawDpadArm(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    lit: Boolean,
    signals: KestrelSignalColors,
) {
    drawRoundRect(
        color = if (lit) signals.proven else signals.surface3,
        topLeft = Offset(cx - w / 2f, cy - h / 2f),
        size = Size(w, h),
        cornerRadius = CornerRadius(3f, 3f),
    )
}

private fun DrawScope.drawDpadCorner(
    cx: Float,
    cy: Float,
    r: Float,
    lit: Boolean,
    signals: KestrelSignalColors,
) {
    drawCircle(
        color = if (lit) signals.proven else signals.surface3,
        radius = r,
        center = Offset(cx, cy),
    )
}

@Composable
private fun <T> Grid(items: List<T>, perRow: Int = 4, cell: @Composable (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { Box(Modifier.weight(1f)) { cell(it) } }
                repeat(perRow - row.size) { Box(Modifier.weight(1f)) {} }
            }
        }
    }
}

@Composable
private fun Tile(reading: ControlReading, signals: KestrelSignalColors) {
    val (bg, fg) = when {
        reading.active -> signals.held to signals.onHeld
        reading.proven -> signals.proven to signals.onProven
        reading.seen -> signals.partial to signals.onPartial
        else -> signals.surface2 to MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = Modifier.fillMaxWidth().height(42.dp),
        color = bg,
        border = if (!reading.proven && !reading.active && !reading.seen) BorderStroke(1.dp, signals.border) else null,
        shape = RoundedCornerShape(10.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = reading.control.defaultLabel,
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}
