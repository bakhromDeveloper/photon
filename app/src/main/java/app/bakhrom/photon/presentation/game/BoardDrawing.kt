package app.bakhrom.photon.presentation.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import app.bakhrom.photon.domain.model.BeamEnd
import app.bakhrom.photon.domain.model.BeamTrace
import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.presentation.theme.GameColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * The whole board is drawn on a single canvas: background aura, glass panel,
 * sockets, the beam with the energy packets flowing inside it, then the pieces.
 */
fun DrawScope.drawBoard(
    geometry: BoardGeometry,
    cells: List<Cell>,
    trace: BeamTrace,
    angles: List<Float>,
    pulse: Float,
    flow: Float,
    progress: Float,
    solved: Boolean
) {
    val litCells = trace.cells.toSet()
    val litPointers = trace.litPointers

    drawAura(geometry, progress, pulse)
    drawPanel(geometry, solved, pulse)

    cells.indices.forEach { index ->
        drawSocket(
            center = geometry.center(index),
            cell = geometry.cell,
            lit = index in litCells,
            block = cells[index].type == PieceType.BLOCK,
            pulse = pulse
        )
    }

    val beam = beamPoints(geometry, trace)
    drawBeam(beam, geometry.cell, pulse, solved)
    drawPackets(beam, geometry.cell, flow)

    cells.indices.forEach { index ->
        val piece = cells[index]
        val center = geometry.center(index)
        when (piece.type) {
            PieceType.POINTER -> drawPointer(
                center = center,
                cell = geometry.cell,
                angle = angles.getOrElse(index) { piece.dir.angleDegrees },
                lit = index in litPointers,
                pulse = pulse
            )

            PieceType.BLOCK -> drawBlock(center, geometry.cell)
            PieceType.EMPTY -> Unit
        }
    }

    drawEmitter(geometry, pulse)
    drawBulb(geometry, trace.bulbLit, pulse)
}

// -------------------------------------------------------- background / panel

private fun DrawScope.drawAura(geometry: BoardGeometry, progress: Float, pulse: Float) {
    val radius = geometry.gridSize * 1.05f
    val strength = (0.05f + 0.16f * progress) * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                GameColors.Laser.copy(alpha = strength),
                GameColors.Laser.copy(alpha = strength * 0.35f),
                Color.Transparent
            ),
            center = geometry.boardCenter,
            radius = radius
        ),
        radius = radius,
        center = geometry.boardCenter
    )
}

private fun DrawScope.drawPanel(geometry: BoardGeometry, solved: Boolean, pulse: Float) {
    val topLeft = Offset(geometry.panelLeft, geometry.panelTop)
    val size = Size(geometry.panelSize, geometry.panelSize)
    val corner = CornerRadius(geometry.panelCorner, geometry.panelCorner)

    drawRoundRect(
        color = GameColors.Panel.copy(alpha = 0.72f),
        topLeft = topLeft,
        size = size,
        cornerRadius = corner
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                GameColors.PanelBorder,
                GameColors.PanelBorder.copy(alpha = 0.35f)
            ),
            startY = topLeft.y,
            endY = topLeft.y + size.height
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = corner,
        style = Stroke(width = geometry.cell * 0.022f)
    )

    // HUD-style corner brackets.
    val armLength = geometry.cell * 0.55f
    val inset = geometry.panelCorner * 0.55f
    val stroke = geometry.cell * 0.035f
    val color = if (solved) {
        GameColors.Laser.copy(alpha = 0.85f * pulse)
    } else {
        GameColors.Bracket.copy(alpha = 0.85f)
    }
    val left = geometry.panelLeft + inset
    val right = geometry.panelLeft + geometry.panelSize - inset
    val top = geometry.panelTop + inset
    val bottom = geometry.panelTop + geometry.panelSize - inset
    val corners = listOf(
        Triple(Offset(left, top), 1f, 1f),
        Triple(Offset(right, top), -1f, 1f),
        Triple(Offset(left, bottom), 1f, -1f),
        Triple(Offset(right, bottom), -1f, -1f)
    )
    corners.forEach { (point, sx, sy) ->
        drawLine(
            color = color,
            start = point,
            end = point + Offset(armLength * sx, 0f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = point,
            end = point + Offset(0f, armLength * sy),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

// ------------------------------------------------------------------ sockets

private fun DrawScope.drawSocket(
    center: Offset,
    cell: Float,
    lit: Boolean,
    block: Boolean,
    pulse: Float
) {
    val radius = cell * 0.42f

    if (lit) {
        val glow = cell * 0.92f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GameColors.Laser.copy(alpha = 0.26f * pulse),
                    GameColors.Laser.copy(alpha = 0.07f * pulse),
                    Color.Transparent
                ),
                center = center,
                radius = glow
            ),
            radius = glow,
            center = center
        )
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = if (block) {
                listOf(Color(0xFF161E2B), GameColors.SocketLo)
            } else {
                listOf(GameColors.SocketHi, GameColors.SocketLo)
            },
            center = center + Offset(-radius * 0.32f, -radius * 0.38f),
            radius = radius * 1.75f
        ),
        radius = radius,
        center = center
    )

    // Faint highlight arc at the top left - gives the socket some volume.
    drawArc(
        color = GameColors.SocketRim.copy(alpha = 0.9f),
        startAngle = 165f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = cell * 0.022f, cap = StrokeCap.Round)
    )

    if (lit && !block) {
        drawCircle(
            color = GameColors.Laser.copy(alpha = 0.10f),
            radius = radius,
            center = center
        )
        drawCircle(
            color = GameColors.Laser.copy(alpha = 0.45f * pulse),
            radius = radius,
            center = center,
            style = Stroke(width = cell * 0.022f)
        )
    }
}

private fun DrawScope.drawBlock(center: Offset, cell: Float) {
    val plate = cell * 0.26f
    drawCircle(
        color = Color(0xFF0E1621),
        radius = plate * 1.45f,
        center = center
    )
    drawCircle(
        color = GameColors.Muted.copy(alpha = 0.55f),
        radius = plate * 1.45f,
        center = center,
        style = Stroke(width = cell * 0.028f)
    )
    val width = cell * 0.05f
    drawLine(
        color = GameColors.Muted,
        start = center + Offset(-plate * 0.7f, -plate * 0.7f),
        end = center + Offset(plate * 0.7f, plate * 0.7f),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = GameColors.Muted,
        start = center + Offset(plate * 0.7f, -plate * 0.7f),
        end = center + Offset(-plate * 0.7f, plate * 0.7f),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

// ------------------------------------------------------------------ pointer

private fun DrawScope.drawPointer(
    center: Offset,
    cell: Float,
    angle: Float,
    lit: Boolean,
    pulse: Float
) {
    val r = cell * 0.28f
    val path = Path().apply {
        moveTo(center.x + r * 1.02f, center.y)
        lineTo(center.x - r * 0.78f, center.y - r * 0.92f)
        lineTo(center.x - r * 0.30f, center.y)
        lineTo(center.x - r * 0.78f, center.y + r * 0.92f)
        close()
    }
    val stroke = if (lit) GameColors.Laser else GameColors.Idle
    rotate(degrees = angle, pivot = center) {
        if (lit) {
            drawPath(
                path = path,
                color = GameColors.Laser.copy(alpha = 0.30f * pulse),
                style = Stroke(
                    width = cell * 0.18f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            drawPath(path = path, color = GameColors.Laser.copy(alpha = 0.22f))
        } else {
            drawPath(path = path, color = Color(0xFF141C28))
        }
        drawPath(
            path = path,
            color = stroke,
            style = Stroke(
                width = cell * 0.052f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        drawCircle(
            color = if (lit) GameColors.Core else GameColors.IdleBright,
            radius = cell * 0.05f,
            center = center
        )
    }
}

// --------------------------------------------------------------------- beam

private fun beamPoints(geometry: BoardGeometry, trace: BeamTrace): List<Offset> {
    val points = ArrayList<Offset>(trace.cells.size + 2)
    points += geometry.emitterCenter
    trace.cells.forEach { points += geometry.center(it) }
    val last = points.last()
    when (trace.end) {
        BeamEnd.BULB -> points += geometry.bulbCenter
        BeamEnd.ESCAPE -> points += last + geometry.step(trace.endDir, geometry.cell * 0.58f)
        BeamEnd.BLOCKED -> points += last + geometry.step(trace.endDir, geometry.cell * 0.48f)
        BeamEnd.LOOP -> Unit
    }
    return points
}

private fun DrawScope.drawBeam(points: List<Offset>, cell: Float, pulse: Float, solved: Boolean) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    val boost = if (solved) 1.25f else 1f
    val layers = listOf(
        0.52f to 0.05f,
        0.34f to 0.09f,
        0.21f to 0.15f,
        0.12f to 0.28f
    )
    layers.forEach { (widthFactor, alpha) ->
        drawPath(
            path = path,
            color = GameColors.Laser.copy(alpha = (alpha * pulse * boost).coerceAtMost(1f)),
            style = Stroke(
                width = cell * widthFactor,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
    drawPath(
        path = path,
        color = GameColors.Laser.copy(alpha = 0.95f),
        style = Stroke(width = cell * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = path,
        color = GameColors.Core,
        style = Stroke(width = cell * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/** Bright packets flowing along the beam from the emitter to its end. */
private fun DrawScope.drawPackets(points: List<Offset>, cell: Float, flow: Float) {
    if (points.size < 2) return
    val total = polylineLength(points)
    if (total <= 0f) return
    val count = ((total / (cell * 1.7f)).toInt()).coerceIn(2, 14)
    for (i in 0 until count) {
        val t = ((flow + i.toFloat() / count) % 1f) * total
        val position = sampleAlong(points, t) ?: continue
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GameColors.Core.copy(alpha = 0.55f),
                    GameColors.Laser.copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = position,
                radius = cell * 0.26f
            ),
            radius = cell * 0.26f,
            center = position
        )
        drawCircle(color = GameColors.Core, radius = cell * 0.035f, center = position)
    }
}

private fun polylineLength(points: List<Offset>): Float {
    var total = 0f
    for (i in 0 until points.lastIndex) total += (points[i + 1] - points[i]).getDistance()
    return total
}

private fun sampleAlong(points: List<Offset>, distance: Float): Offset? {
    var remaining = distance
    for (i in 0 until points.lastIndex) {
        val a = points[i]
        val b = points[i + 1]
        val length = (b - a).getDistance()
        if (length <= 0.0001f) continue
        if (remaining <= length) return a + (b - a) * (remaining / length)
        remaining -= length
    }
    return points.lastOrNull()
}

// --------------------------------------------------------- emitter / bulb

private fun DrawScope.drawEmitter(geometry: BoardGeometry, pulse: Float) {
    val center = geometry.emitterCenter
    val radius = geometry.emitterRadius
    val expand = (pulse - 0.78f) / 0.22f

    // Expanding ring.
    drawCircle(
        color = GameColors.Laser.copy(alpha = 0.28f * (1f - expand)),
        radius = radius * (1f + 0.45f * expand),
        center = center,
        style = Stroke(width = radius * 0.06f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(GameColors.Laser.copy(alpha = 0.30f * pulse), Color.Transparent),
            center = center,
            radius = radius * 1.7f
        ),
        radius = radius * 1.7f,
        center = center
    )

    drawCircle(color = GameColors.Panel, radius = radius, center = center)
    drawCircle(
        color = GameColors.Bracket,
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.08f)
    )
    drawCircle(
        color = GameColors.Bracket.copy(alpha = 0.5f),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = radius * 0.05f)
    )
    drawCircle(
        color = GameColors.Laser.copy(alpha = 0.30f),
        radius = radius * 0.42f,
        center = center
    )
    drawCircle(color = GameColors.Core, radius = radius * 0.20f, center = center)
}

private fun DrawScope.drawBulb(geometry: BoardGeometry, lit: Boolean, pulse: Float) {
    val center = geometry.bulbCenter
    val radius = geometry.bulbRadius
    val tint = if (lit) GameColors.Laser else GameColors.Idle

    if (lit) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GameColors.Laser.copy(alpha = 0.42f * pulse),
                    GameColors.Laser.copy(alpha = 0.12f * pulse),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 2.4f
            ),
            radius = radius * 2.4f,
            center = center
        )
        // Rays.
        repeat(8) { i ->
            val angle = (i * 45f + 22.5f) * (Math.PI / 180f).toFloat()
            val dir = Offset(cos(angle), sin(angle))
            drawLine(
                color = GameColors.Laser.copy(alpha = 0.75f * pulse),
                start = center + dir * (radius * 0.92f),
                end = center + dir * (radius * (1.10f + 0.16f * pulse)),
                strokeWidth = radius * 0.07f,
                cap = StrokeCap.Round
            )
        }
    }

    drawCircle(color = GameColors.Panel, radius = radius * 0.86f, center = center)
    drawCircle(
        color = if (lit) GameColors.Laser.copy(alpha = 0.65f) else GameColors.PanelBorder,
        radius = radius * 0.86f,
        center = center,
        style = Stroke(width = radius * 0.07f)
    )

    val glassCenter = center - Offset(0f, radius * 0.12f)
    val glassRadius = radius * 0.34f
    if (lit) {
        drawCircle(
            color = GameColors.Laser.copy(alpha = 0.55f),
            radius = glassRadius,
            center = glassCenter
        )
    }
    drawCircle(
        color = tint,
        radius = glassRadius,
        center = glassCenter,
        style = Stroke(width = radius * 0.075f)
    )
    // Base.
    val neck = glassRadius * 0.55f
    drawLine(
        color = tint,
        start = glassCenter + Offset(-neck, glassRadius * 1.05f),
        end = glassCenter + Offset(neck, glassRadius * 1.05f),
        strokeWidth = radius * 0.075f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = tint,
        start = glassCenter + Offset(-neck * 0.6f, glassRadius * 1.42f),
        end = glassCenter + Offset(neck * 0.6f, glassRadius * 1.42f),
        strokeWidth = radius * 0.065f,
        cap = StrokeCap.Round
    )
    // Filament - a zigzag spiral.
    val filament = Path().apply {
        moveTo(glassCenter.x - glassRadius * 0.44f, glassCenter.y + glassRadius * 0.30f)
        lineTo(glassCenter.x - glassRadius * 0.22f, glassCenter.y - glassRadius * 0.34f)
        lineTo(glassCenter.x, glassCenter.y + glassRadius * 0.22f)
        lineTo(glassCenter.x + glassRadius * 0.22f, glassCenter.y - glassRadius * 0.34f)
        lineTo(glassCenter.x + glassRadius * 0.44f, glassCenter.y + glassRadius * 0.30f)
    }
    drawPath(
        path = filament,
        color = if (lit) GameColors.Core else tint.copy(alpha = 0.65f),
        style = Stroke(
            width = radius * 0.045f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
