package com.noctuasilens.centinela.ui.ranks.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaPalette

/**
 * Emblema geométrico de Centinela que evoluciona en presencia, detalle y autoridad
 * desde Polluelo (1 pluma lateral por lado) hasta Gran Búho (5 plumas laterales por lado).
 */
@Composable
fun RankEmblem(
    rank: UserRank,
    isActive: Boolean,
    size: Dp = 48.dp,
    forceBrandCyan: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    // Adapta el color del escudo y trazos al tema activo (salvo en la tarjeta de marca exportable)
    val primaryStroke = when {
        !isActive -> colors.textMuted
        forceBrandCyan -> NoctuaPalette.EmeraldPrimary
        else -> colors.emblemPrimaryStroke
    }
    val brightStroke = when {
        isActive -> Color(0xFFF1F5F9)
        colors.isDark -> colors.textMuted.copy(alpha = 0.78f)
        else -> colors.textSecondary
    }
    val midStroke = when {
        isActive -> colors.textSecondary
        else -> colors.textMuted.copy(alpha = 0.55f)
    }
    val deepFill = when {
        !isActive -> colors.surfaceElevated
        forceBrandCyan -> Color(0xFF0D1B16)
        else -> colors.emblemFill
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val level = rank.levelNumber.coerceIn(1, 5)

        val strokeFine = w * 0.022f
        val strokeBase = w * 0.032f
        val strokeBold = w * 0.040f

        // Aura sutil de fondo para rangos activos
        if (isActive) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryStroke.copy(alpha = if (level >= 4) 0.22f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.50f
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
        }

        // 0. Plumas laterales progresivas: 1 por lado en Polluelo hasta 5 por lado en Gran Búho
        val featherFill = primaryStroke.copy(alpha = if (isActive) 0.18f else 0.10f)
        val startY = 0.32f
        val stepY = 0.095f
        for (i in 0 until level) {
            val baseY = h * (startY + i * stepY)
            val tipY = baseY - h * 0.055f
            val lengthFactor = 0.145f - (i * 0.008f)

            // Pluma izquierda
            val leftAttachX = w * (0.205f + i * 0.008f)
            val leftTipX = leftAttachX - w * lengthFactor
            val leftFeather = Path().apply {
                moveTo(leftAttachX, baseY)
                quadraticBezierTo(leftTipX + w * 0.04f, baseY - h * 0.04f, leftTipX, tipY)
                quadraticBezierTo(leftTipX + w * 0.03f, baseY + h * 0.035f, leftAttachX + w * 0.01f, baseY + h * 0.045f)
                close()
            }
            drawPath(path = leftFeather, color = featherFill)
            drawPath(
                path = leftFeather,
                color = primaryStroke,
                style = Stroke(width = strokeFine, join = StrokeJoin.Miter)
            )

            // Pluma derecha (simétrica)
            val rightAttachX = w * (0.795f - i * 0.008f)
            val rightTipX = rightAttachX + w * lengthFactor
            val rightFeather = Path().apply {
                moveTo(rightAttachX, baseY)
                quadraticBezierTo(rightTipX - w * 0.04f, baseY - h * 0.04f, rightTipX, tipY)
                quadraticBezierTo(rightTipX - w * 0.03f, baseY + h * 0.035f, rightAttachX - w * 0.01f, baseY + h * 0.045f)
                close()
            }
            drawPath(path = rightFeather, color = featherFill)
            drawPath(
                path = rightFeather,
                color = primaryStroke,
                style = Stroke(width = strokeFine, join = StrokeJoin.Miter)
            )
        }

        // 1. Escudo anguloso principal
        val outerShield = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.80f, h * 0.21f)
            lineTo(w * 0.79f, h * 0.50f)
            cubicTo(
                w * 0.78f, h * 0.69f,
                w * 0.65f, h * 0.83f,
                w * 0.50f, h * 0.91f
            )
            cubicTo(
                w * 0.35f, h * 0.83f,
                w * 0.22f, h * 0.69f,
                w * 0.21f, h * 0.50f
            )
            lineTo(w * 0.20f, h * 0.21f)
            close()
        }

        drawPath(path = outerShield, color = deepFill)
        drawPath(
            path = outerShield,
            color = primaryStroke,
            style = Stroke(
                width = if (level >= 4) strokeBold else strokeBase,
                join = StrokeJoin.Miter
            )
        )

        // Doble marco interior del escudo (Nivel 2+)
        if (level >= 2) {
            val innerShield = Path().apply {
                moveTo(w * 0.50f, h * 0.15f)
                lineTo(w * 0.75f, h * 0.245f)
                lineTo(w * 0.74f, h * 0.50f)
                cubicTo(
                    w * 0.73f, h * 0.66f,
                    w * 0.62f, h * 0.78f,
                    w * 0.50f, h * 0.85f
                )
                cubicTo(
                    w * 0.38f, h * 0.78f,
                    w * 0.27f, h * 0.66f,
                    w * 0.26f, h * 0.50f
                )
                lineTo(w * 0.25f, h * 0.245f)
                close()
            }
            drawPath(
                path = innerShield,
                color = if (level >= 4) primaryStroke.copy(alpha = 0.75f) else midStroke,
                style = Stroke(width = strokeFine, join = StrokeJoin.Miter)
            )
        }

        // 2. Silueta de cabeza y ojos penetrantes
        val headArc = Path().apply {
            moveTo(w * 0.31f, h * 0.36f)
            quadraticBezierTo(w * 0.50f, h * 0.24f, w * 0.69f, h * 0.36f)
        }
        drawPath(
            path = headArc,
            color = brightStroke,
            style = Stroke(width = strokeFine, cap = StrokeCap.Round)
        )

        val eyeY = h * 0.42f
        val leftEye = Offset(w * 0.40f, eyeY)
        val rightEye = Offset(w * 0.60f, eyeY)
        val outerEyeR = w * 0.078f
        val innerEyeR = w * 0.045f

        drawCircle(
            color = brightStroke,
            radius = outerEyeR,
            center = leftEye,
            style = Stroke(width = strokeBase * 0.85f)
        )
        drawCircle(
            color = brightStroke,
            radius = outerEyeR,
            center = rightEye,
            style = Stroke(width = strokeBase * 0.85f)
        )

        drawCircle(
            color = primaryStroke,
            radius = innerEyeR,
            center = leftEye,
            style = Stroke(width = strokeFine * 1.1f)
        )
        drawCircle(
            color = primaryStroke,
            radius = innerEyeR,
            center = rightEye,
            style = Stroke(width = strokeFine * 1.1f)
        )

        drawCircle(color = brightStroke, radius = w * 0.022f, center = leftEye)
        drawCircle(color = brightStroke, radius = w * 0.022f, center = rightEye)

        // Pico afilado en diamante
        val beak = Path().apply {
            moveTo(w * 0.50f, h * 0.45f)
            lineTo(w * 0.46f, h * 0.51f)
            lineTo(w * 0.50f, h * 0.58f)
            lineTo(w * 0.54f, h * 0.51f)
            close()
        }
        drawPath(path = beak, color = brightStroke)

        // 3. Cejas / penachos imponentes (Nivel 2+)
        if (level >= 2) {
            val brows = Path().apply {
                moveTo(w * 0.22f, h * 0.23f)
                lineTo(w * 0.47f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.35f)
                lineTo(w * 0.53f, h * 0.38f)
                lineTo(w * 0.78f, h * 0.23f)
            }
            drawPath(
                path = brows,
                color = brightStroke,
                style = Stroke(width = strokeBase * 0.9f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )
            val innerBrows = Path().apply {
                moveTo(w * 0.25f, h * 0.255f)
                lineTo(w * 0.45f, h * 0.365f)
                moveTo(w * 0.75f, h * 0.255f)
                lineTo(w * 0.55f, h * 0.365f)
            }
            drawPath(
                path = innerBrows,
                color = primaryStroke,
                style = Stroke(width = strokeFine, cap = StrokeCap.Round)
            )
        }

        // 4. Alas envolventes interiores (Nivel 3+)
        if (level >= 3) {
            val leftWing = Path().apply {
                moveTo(w * 0.23f, h * 0.47f)
                quadraticBezierTo(w * 0.30f, h * 0.65f, w * 0.49f, h * 0.79f)
                quadraticBezierTo(w * 0.40f, h * 0.63f, w * 0.33f, h * 0.53f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(w * 0.77f, h * 0.47f)
                quadraticBezierTo(w * 0.70f, h * 0.65f, w * 0.51f, h * 0.79f)
                quadraticBezierTo(w * 0.60f, h * 0.63f, w * 0.67f, h * 0.53f)
                close()
            }
            drawPath(path = leftWing, color = primaryStroke.copy(alpha = 0.16f))
            drawPath(path = rightWing, color = primaryStroke.copy(alpha = 0.16f))
            drawPath(
                path = leftWing,
                color = brightStroke,
                style = Stroke(width = strokeFine * 1.15f, join = StrokeJoin.Miter)
            )
            drawPath(
                path = rightWing,
                color = brightStroke,
                style = Stroke(width = strokeFine * 1.15f, join = StrokeJoin.Miter)
            )
        }

        // 5. Nervaduras de plumas interiores (Nivel 4+)
        if (level >= 4) {
            val featherRibs = Path().apply {
                moveTo(w * 0.28f, h * 0.57f)
                lineTo(w * 0.39f, h * 0.63f)
                moveTo(w * 0.31f, h * 0.64f)
                lineTo(w * 0.43f, h * 0.70f)
                moveTo(w * 0.72f, h * 0.57f)
                lineTo(w * 0.61f, h * 0.63f)
                moveTo(w * 0.69f, h * 0.64f)
                lineTo(w * 0.57f, h * 0.70f)
            }
            drawPath(
                path = featherRibs,
                color = primaryStroke,
                style = Stroke(width = strokeFine, cap = StrokeCap.Round)
            )
        }

        // 6. Corona de sabiduría (Nivel 5: Gran Búho)
        if (level >= 5) {
            val crown = Path().apply {
                moveTo(w * 0.39f, h * 0.16f)
                lineTo(w * 0.44f, h * 0.085f)
                lineTo(w * 0.50f, h * 0.13f)
                lineTo(w * 0.56f, h * 0.085f)
                lineTo(w * 0.61f, h * 0.16f)
            }
            drawPath(
                path = crown,
                color = primaryStroke,
                style = Stroke(width = strokeBase * 0.9f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )
            drawLine(
                color = primaryStroke,
                start = Offset(w * 0.50f, h * 0.60f),
                end = Offset(w * 0.50f, h * 0.83f),
                strokeWidth = strokeFine * 1.1f,
                cap = StrokeCap.Round
            )
        }
    }
}
