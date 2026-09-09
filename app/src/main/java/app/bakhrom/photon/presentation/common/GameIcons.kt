package app.bakhrom.photon.presentation.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.bakhrom.photon.presentation.theme.GameColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Aylanma strelka - "qaytadan boshlash". */
fun DrawScope.drawRestartIcon(color: Color) {
    val r = size.minDimension * 0.36f
    val center = Offset(size.width / 2f, size.height / 2f)
    val width = size.minDimension * 0.12f
    drawArc(
        color = color,
        startAngle = 60f,
        sweepAngle = 285f,
        useCenter = false,
        topLeft = Offset(center.x - r, center.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = width, cap = StrokeCap.Round)
    )
    val angle = (60f * PI / 180f).toFloat()
    val tip = center + Offset(cos(angle) * r, sin(angle) * r)
    val head = size.minDimension * 0.20f
    val path = Path().apply {
        moveTo(tip.x + head * 0.1f, tip.y - head * 0.55f)
        lineTo(tip.x + head * 0.75f, tip.y + head * 0.15f)
        lineTo(tip.x - head * 0.35f, tip.y + head * 0.45f)
        close()
    }
    drawPath(path, color)
}

/** Kichik lampochka - "maslahat". */
fun DrawScope.drawHintIcon(color: Color) {
    val center = Offset(size.width / 2f, size.height * 0.42f)
    val r = size.minDimension * 0.28f
    val width = size.minDimension * 0.11f
    drawCircle(color = color, radius = r, center = center, style = Stroke(width = width))
    drawLine(
        color = color,
        start = Offset(center.x - r * 0.55f, center.y + r * 1.25f),
        end = Offset(center.x + r * 0.55f, center.y + r * 1.25f),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(center.x - r * 0.32f, center.y + r * 1.75f),
        end = Offset(center.x + r * 0.32f, center.y + r * 1.75f),
        strokeWidth = width * 0.85f,
        cap = StrokeCap.Round
    )
}

/** Halqa ichidagi belgi - g'alaba kartochkasi uchun. */
fun DrawScope.drawSuccessCheck(ring: Color, mark: Color, pulse: Float) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.40f
    drawCircle(
        color = ring.copy(alpha = 0.16f * pulse),
        radius = r * 1.42f,
        center = center
    )
    drawCircle(
        color = ring,
        radius = r,
        center = center,
        style = Stroke(width = size.minDimension * 0.065f)
    )
    val path = Path().apply {
        moveTo(center.x - r * 0.42f, center.y + r * 0.03f)
        lineTo(center.x - r * 0.10f, center.y + r * 0.36f)
        lineTo(center.x + r * 0.46f, center.y - r * 0.34f)
    }
    drawPath(
        path = path,
        color = mark,
        style = Stroke(
            width = size.minDimension * 0.085f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

/** Chapga qaragan strelka - "orqaga". */
fun DrawScope.drawBackIcon(color: Color) {
    val width = size.minDimension * 0.13f
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.30f
    val path = Path().apply {
        moveTo(cx + r * 0.55f, cy - r)
        lineTo(cx - r * 0.55f, cy)
        lineTo(cx + r * 0.55f, cy + r)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/** Qulf - yopiq bosqichlar uchun. */
fun DrawScope.drawLockIcon(color: Color) {
    val w = size.width
    val h = size.height
    val bodyWidth = w * 0.62f
    val bodyHeight = h * 0.46f
    val left = (w - bodyWidth) / 2f
    val top = h * 0.44f
    drawRoundRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(bodyWidth, bodyHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.10f, w * 0.10f)
    )
    val shackle = w * 0.36f
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w / 2f - shackle / 2f, top - shackle * 0.62f),
        size = Size(shackle, shackle),
        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
    )
}

/** Vaqt - soat siferblati. */
fun DrawScope.drawClockIcon(color: Color) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.38f
    val width = size.minDimension * 0.11f
    drawCircle(color = color, radius = r, center = center, style = Stroke(width = width))
    drawLine(
        color = color,
        start = center,
        end = center + Offset(0f, -r * 0.55f),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = center,
        end = center + Offset(r * 0.40f, 0f),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

/** Vaqt tugaganda ko'rsatiladigan halqadagi kres. */
fun DrawScope.drawFailMark(ring: Color, mark: Color, pulse: Float) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.40f
    drawCircle(color = ring.copy(alpha = 0.16f * pulse), radius = r * 1.42f, center = center)
    drawCircle(
        color = ring,
        radius = r,
        center = center,
        style = Stroke(width = size.minDimension * 0.065f)
    )
    val arm = r * 0.42f
    val width = size.minDimension * 0.085f
    drawLine(
        color = mark,
        start = center + Offset(-arm, -arm),
        end = center + Offset(arm, arm),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = mark,
        start = center + Offset(arm, -arm),
        end = center + Offset(-arm, arm),
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

/**
 * Ilova logotipi: emitterdan chiqib, burchakda buriladigan va uchi bilan
 * tugaydigan nur - launcher ikonkasi bilan bir xil kompozitsiya.
 */
fun DrawScope.drawLogo(beam: Color, core: Color, glow: Color) {
    val u = size.minDimension
    val cx = size.width / 2f
    val cy = size.height / 2f
    fun p(x: Float, y: Float) = Offset(cx + x * u, cy + y * u)

    val start = p(-0.20f, -0.32f)
    val corner = p(-0.20f, 0.12f)
    val elbowEnd = p(0.12f, 0.12f)
    val tip = p(0.40f, 0.12f)

    val beamPath = Path().apply {
        moveTo(start.x, start.y)
        lineTo(corner.x, corner.y)
        lineTo(elbowEnd.x, elbowEnd.y)
    }
    drawPath(
        path = beamPath,
        color = glow,
        style = Stroke(width = u * 0.26f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = beamPath,
        color = beam.copy(alpha = 0.55f),
        style = Stroke(width = u * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = beamPath,
        color = core,
        style = Stroke(width = u * 0.042f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    val head = Path().apply {
        moveTo(tip.x, tip.y)
        val backTop = p(0.11f, -0.06f)
        val notch = p(0.17f, 0.12f)
        val backBottom = p(0.11f, 0.30f)
        lineTo(backTop.x, backTop.y)
        lineTo(notch.x, notch.y)
        lineTo(backBottom.x, backBottom.y)
        close()
    }
    drawPath(head, glow, style = Stroke(width = u * 0.16f, join = StrokeJoin.Round))
    drawPath(head, beam)

    drawCircle(
        color = beam,
        radius = u * 0.075f,
        center = start,
        style = Stroke(width = u * 0.04f)
    )
    drawCircle(color = core, radius = u * 0.035f, center = corner)
}

/** Besh burchakli yulduz; [filled] bo'lmasa faqat konturi chiziladi. */
fun DrawScope.drawStar(color: Color, filled: Boolean) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outer = size.minDimension * 0.46f
    val inner = outer * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = (-90f + i * 36f) * (PI / 180f).toFloat()
        val point = center + Offset(cos(angle) * radius, sin(angle) * radius)
        if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    if (filled) {
        drawPath(path, color)
    } else {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = size.minDimension * 0.09f, join = StrokeJoin.Round)
        )
    }
}
