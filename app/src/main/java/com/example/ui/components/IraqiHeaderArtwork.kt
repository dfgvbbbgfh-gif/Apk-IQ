package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IraqGreen
import com.example.ui.theme.IraqRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IraqiDiyalaHeroBackground(
    cityLabel: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Sky gradient (rich Iraqi twilight blue-emerald or bright morning azure)
            val skyColors = if (isDark) {
                listOf(
                    Color(0xFF0A2444),
                    Color(0xFF154770),
                    Color(0xFF1F638A),
                    Color(0xFF12362C)
                )
            } else {
                listOf(
                    Color(0xFF19598D),
                    Color(0xFF3E87B8),
                    Color(0xFF83B9D9),
                    Color(0xFFD6B985)
                )
            }
            drawRect(
                brush = Brush.verticalGradient(colors = skyColors),
                size = size
            )

            // Soft golden horizon sun glow behind the mosque
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x66F6D576),
                        Color(0x22E6C15A),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.52f),
                    radius = w * 0.52f
                ),
                center = Offset(w * 0.50f, h * 0.52f),
                radius = w * 0.52f
            )

            // Subtle twinkling stars in upper night sky (dark mode)
            if (isDark) {
                val starOffsets = listOf(
                    Offset(0.12f, 0.14f), Offset(0.24f, 0.08f), Offset(0.38f, 0.18f),
                    Offset(0.62f, 0.12f), Offset(0.75f, 0.09f), Offset(0.88f, 0.19f),
                    Offset(0.47f, 0.06f), Offset(0.19f, 0.25f)
                )
                starOffsets.forEachIndexed { idx, rel ->
                    drawCircle(
                        color = Color(0xAAFFF5D6),
                        radius = if (idx % 2 == 0) 2.2f else 1.5f,
                        center = Offset(w * rel.x, h * rel.y)
                    )
                }
            }

            // 2. Diyala River & Banks in lower section
            val horizonY = h * 0.62f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF194B3A), Color(0xFF0B2720))
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY)
            )

            // Diyala River flowing across right/center
            val riverPath = Path().apply {
                moveTo(w * 0.25f, h)
                cubicTo(w * 0.42f, h * 0.80f, w * 0.56f, h * 0.72f, w * 0.74f, horizonY)
                lineTo(w, horizonY)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = riverPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2B6F99),
                        Color(0xFF154569),
                        Color(0xFF0A2438)
                    ),
                    startY = horizonY,
                    endY = h
                )
            )

            // Shimmering river reflections
            for (i in 0..7) {
                val ry = horizonY + (h - horizonY) * (0.14f + i * 0.10f)
                val rxStart = w * (0.58f - i * 0.03f)
                drawLine(
                    color = Color(0x55F6D576),
                    start = Offset(rxStart, ry),
                    end = Offset(rxStart + w * 0.16f, ry),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }

            // 3. Arched Diyala Bridge spanning the river (left-to-right in visual space, right side of scene)
            drawDiyalaBridge(w, h, horizonY)

            // 4. Iraqi Mosque with Turquoise Dome & Minaret (on the left bank)
            drawIraqiMosque(w, h, horizonY)

            // 5. Date Palms along the Diyala banks
            drawDatePalm(Offset(w * 0.08f, horizonY + h * 0.08f), h * 0.30f, leanX = -w * 0.015f)
            drawDatePalm(Offset(w * 0.15f, horizonY + h * 0.11f), h * 0.22f, leanX = w * 0.01f)
            drawDatePalm(Offset(w * 0.91f, horizonY + h * 0.05f), h * 0.24f, leanX = -w * 0.012f)

            // 6. Waving Iraqi Flag on top right (visible in visual top-right/left depending on RTL, placed cleanly)
            drawWavingIraqiFlag(
                poleBase = Offset(w * 0.27f, horizonY + h * 0.02f),
                poleTop = Offset(w * 0.23f, h * 0.10f),
                flagWidth = w * 0.20f,
                flagHeight = h * 0.21f,
                textMeasurer = textMeasurer
            )

            // 7. Heritage "بعقوبة" wooden sign on river bank
            drawCitySign(
                center = Offset(w * 0.87f, h * 0.72f),
                label = cityLabel,
                textMeasurer = textMeasurer
            )

            // Bottom subtle dark vignette for seamless card blending
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(if (isDark) 0xCC071D26 else 0x550B2F25)
                    ),
                    startY = h * 0.65f,
                    endY = h
                ),
                size = size
            )
        }
    }
}

private fun DrawScope.drawDiyalaBridge(w: Float, h: Float, horizonY: Float) {
    val bridgeY = horizonY + h * 0.015f
    val bridgeStart = w * 0.56f
    val bridgeEnd = w * 0.99f
    val deckHeight = h * 0.032f

    // Bridge deck
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFD8C296), Color(0xFFB59B6D))
        ),
        topLeft = Offset(bridgeStart, bridgeY),
        size = Size(bridgeEnd - bridgeStart, deckHeight)
    )

    // 4 Classic Iraqi concrete/stone arches
    val spanWidth = (bridgeEnd - bridgeStart) / 4f
    for (i in 0 until 4) {
        val sx = bridgeStart + i * spanWidth
        val archPath = Path().apply {
            moveTo(sx, bridgeY + deckHeight)
            lineTo(sx, bridgeY + deckHeight + h * 0.09f)
            lineTo(sx + spanWidth * 0.18f, bridgeY + deckHeight + h * 0.09f)
            quadraticTo(
                sx + spanWidth * 0.5f,
                bridgeY + deckHeight + h * 0.005f,
                sx + spanWidth * 0.82f,
                bridgeY + deckHeight + h * 0.09f
            )
            lineTo(sx + spanWidth, bridgeY + deckHeight + h * 0.09f)
            lineTo(sx + spanWidth, bridgeY + deckHeight)
            close()
        }
        drawPath(path = archPath, color = Color(0xFFC5AC7D))

        // Tiny golden bridge streetlamps
        drawLine(
            color = Color(0xFFE6C15A),
            start = Offset(sx + spanWidth * 0.5f, bridgeY),
            end = Offset(sx + spanWidth * 0.5f, bridgeY - h * 0.025f),
            strokeWidth = 2f
        )
        drawCircle(
            color = Color(0xFFFFE599),
            radius = 3.5f,
            center = Offset(sx + spanWidth * 0.5f, bridgeY - h * 0.027f)
        )
    }
}

private fun DrawScope.drawIraqiMosque(w: Float, h: Float, horizonY: Float) {
    val baseLeft = w * 0.11f
    val baseWidth = w * 0.30f
    val baseTop = horizonY - h * 0.14f
    val baseBottom = horizonY + h * 0.08f

    // Tall Minaret with balcony & turquoise cap
    val minX = baseLeft + baseWidth * 0.84f
    val minW = baseWidth * 0.14f
    val minTop = h * 0.21f
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFEBD6A7), Color(0xFFBFA16B))),
        topLeft = Offset(minX, minTop),
        size = Size(minW, baseBottom - minTop)
    )
    // Turquoise ceramic tile band on minaret
    drawRect(
        color = Color(0xFF1A9CB0),
        topLeft = Offset(minX - 2f, minTop + h * 0.08f),
        size = Size(minW + 4f, h * 0.028f)
    )
    // Minaret balcony
    drawRoundRect(
        color = Color(0xFFE6C15A),
        topLeft = Offset(minX - minW * 0.25f, minTop + h * 0.06f),
        size = Size(minW * 1.5f, h * 0.018f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Minaret pointed dome + crescent
    val minDome = Path().apply {
        moveTo(minX, minTop)
        quadraticTo(minX + minW / 2f, minTop - h * 0.065f, minX + minW, minTop)
        close()
    }
    drawPath(minDome, color = Color(0xFF1AA3B8))
    drawCircle(
        color = Color(0xFFF6D576),
        radius = 4.5f,
        center = Offset(minX + minW / 2f, minTop - h * 0.068f)
    )

    // Main Turquoise Iraqi Onion Dome
    val domeCenterX = baseLeft + baseWidth * 0.44f
    val domeRadius = baseWidth * 0.26f
    val domePath = Path().apply {
        moveTo(domeCenterX - domeRadius, baseTop + h * 0.01f)
        cubicTo(
            domeCenterX - domeRadius * 1.05f,
            baseTop - domeRadius * 0.95f,
            domeCenterX - domeRadius * 0.20f,
            baseTop - domeRadius * 1.15f,
            domeCenterX,
            baseTop - domeRadius * 1.32f
        )
        cubicTo(
            domeCenterX + domeRadius * 0.20f,
            baseTop - domeRadius * 1.15f,
            domeCenterX + domeRadius * 1.05f,
            baseTop - domeRadius * 0.95f,
            domeCenterX + domeRadius,
            baseTop + h * 0.01f
        )
        close()
    }
    drawPath(
        path = domePath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF2AC2D6), Color(0xFF137C91), Color(0xFF0B4F61)),
            center = Offset(domeCenterX - domeRadius * 0.25f, baseTop - domeRadius * 0.65f),
            radius = domeRadius * 1.5f
        )
    )
    // Golden dome finial
    drawLine(
        color = Color(0xFFF6D576),
        start = Offset(domeCenterX, baseTop - domeRadius * 1.30f),
        end = Offset(domeCenterX, baseTop - domeRadius * 1.62f),
        strokeWidth = 3f
    )
    drawCircle(
        color = Color(0xFFF6D576),
        radius = 5f,
        center = Offset(domeCenterX, baseTop - domeRadius * 1.65f)
    )

    // Mosque Sandstone Facade
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF0DCB1), Color(0xFFC8A972))),
        topLeft = Offset(baseLeft, baseTop),
        size = Size(baseWidth * 0.85f, baseBottom - baseTop),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // Turquoise Kufic frieze strip
    drawRect(
        color = Color(0xFF17899C),
        topLeft = Offset(baseLeft, baseTop),
        size = Size(baseWidth * 0.85f, h * 0.024f)
    )

    // Central arched iwan entrance
    val iwanW = baseWidth * 0.26f
    val iwanX = domeCenterX - iwanW / 2f
    val iwanTop = baseTop + h * 0.045f
    val iwanPath = Path().apply {
        moveTo(iwanX, baseBottom)
        lineTo(iwanX, iwanTop + iwanW * 0.45f)
        quadraticTo(domeCenterX, iwanTop - iwanW * 0.1f, iwanX + iwanW, iwanTop + iwanW * 0.45f)
        lineTo(iwanX + iwanW, baseBottom)
        close()
    }
    drawPath(iwanPath, color = Color(0xFF0E2936))
    drawPath(iwanPath, color = Color(0xFFE6C15A), style = Stroke(width = 2.5f))

    // Warm golden glow inside doorway
    drawCircle(
        color = Color(0x77FFE082),
        radius = iwanW * 0.35f,
        center = Offset(domeCenterX, baseBottom - h * 0.04f)
    )
}

private fun DrawScope.drawDatePalm(base: Offset, height: Float, leanX: Float) {
    val top = Offset(base.x + leanX, base.y - height)
    val trunkPath = Path().apply {
        moveTo(base.x - 4f, base.y)
        quadraticTo(base.x + leanX * 0.4f, base.y - height * 0.5f, top.x - 2f, top.y)
        lineTo(top.x + 2f, top.y)
        quadraticTo(base.x + leanX * 0.4f + 5f, base.y - height * 0.5f, base.x + 5f, base.y)
        close()
    }
    drawPath(trunkPath, color = Color(0xFF5D4029))

    // Lush palm fronds
    val frondAngles = listOf(-155.0, -125.0, -90.0, -45.0, -15.0, 20.0, 150.0)
    val frondLen = height * 0.34f
    frondAngles.forEach { deg ->
        val rad = deg * PI / 180.0
        val endX = top.x + (cos(rad) * frondLen).toFloat()
        val endY = top.y + (sin(rad) * frondLen * 0.72f).toFloat() + frondLen * 0.18f
        val ctrlX = top.x + (cos(rad) * frondLen * 0.55f).toFloat()
        val ctrlY = top.y + (sin(rad) * frondLen * 0.55f).toFloat() - frondLen * 0.12f
        val frondPath = Path().apply {
            moveTo(top.x, top.y)
            quadraticTo(ctrlX, ctrlY, endX, endY)
        }
        drawPath(
            path = frondPath,
            color = Color(0xFF1F6E3D),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawWavingIraqiFlag(
    poleBase: Offset,
    poleTop: Offset,
    flagWidth: Float,
    flagHeight: Float,
    textMeasurer: TextMeasurer
) {
    // Flagpole
    drawLine(
        color = Color(0xFFE0D2B2),
        start = poleBase,
        end = poleTop,
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = Color(0xFFF6D576),
        radius = 4f,
        center = poleTop
    )

    // 3 wavy bands (Red, White, Black)
    val bandH = flagHeight / 3f
    val bands = listOf(IraqRed, Color(0xFFFAFAFA), Color(0xFF121212))
    bands.forEachIndexed { idx, color ->
        val y0 = poleTop.y + idx * bandH
        val y1 = y0 + bandH
        val path = Path().apply {
            moveTo(poleTop.x, y0)
            cubicTo(
                poleTop.x + flagWidth * 0.35f, y0 - 6f,
                poleTop.x + flagWidth * 0.65f, y0 + 8f,
                poleTop.x + flagWidth, y0 - 3f
            )
            lineTo(poleTop.x + flagWidth, y1 - 3f)
            cubicTo(
                poleTop.x + flagWidth * 0.65f, y1 + 8f,
                poleTop.x + flagWidth * 0.35f, y1 - 6f,
                poleTop.x, y1
            )
            close()
        }
        drawPath(path = path, color = color)
    }

    // Green "الله أكبر" centered in white band
    val textResult = textMeasurer.measure(
        text = "الله أكبر",
        style = TextStyle(
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = IraqGreen
        )
    )
    drawText(
        textLayoutResult = textResult,
        topLeft = Offset(
            poleTop.x + flagWidth * 0.5f - textResult.size.width / 2f,
            poleTop.y + flagHeight * 0.5f - textResult.size.height / 2f
        )
    )
}

private fun DrawScope.drawCitySign(
    center: Offset,
    label: String,
    textMeasurer: TextMeasurer
) {
    val signW = 92f
    val signH = 44f
    val topLeft = Offset(center.x - signW / 2f, center.y - signH / 2f)

    // Wooden posts
    drawLine(
        color = Color(0xFF4A311D),
        start = Offset(center.x - signW * 0.28f, center.y + signH / 2f),
        end = Offset(center.x - signW * 0.28f, center.y + signH * 0.95f),
        strokeWidth = 5f
    )
    drawLine(
        color = Color(0xFF4A311D),
        start = Offset(center.x + signW * 0.28f, center.y + signH / 2f),
        end = Offset(center.x + signW * 0.28f, center.y + signH * 0.95f),
        strokeWidth = 5f
    )

    drawRoundRect(
        color = Color(0xFF6E4A2E),
        topLeft = topLeft,
        size = Size(signW, signH),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFFE6C15A),
        topLeft = topLeft,
        size = Size(signW, signH),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 1.6f)
    )

    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            color = Color(0xFFFDF6E3)
        )
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(
            center.x - measured.size.width / 2f,
            center.y - measured.size.height / 2f
        )
    )
}

@Composable
fun PrayingSilhouetteArchCard(
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier.height(148.dp).fillMaxWidth()) {
        val w = size.width
        val h = size.height

        // Golden glowing arch frame
        val archPath = Path().apply {
            moveTo(w * 0.14f, h * 0.92f)
            lineTo(w * 0.14f, h * 0.42f)
            cubicTo(
                w * 0.14f, h * 0.14f,
                w * 0.45f, h * 0.04f,
                w * 0.50f, h * 0.02f
            )
            cubicTo(
                w * 0.55f, h * 0.04f,
                w * 0.86f, h * 0.14f,
                w * 0.86f, h * 0.42f
            )
            lineTo(w * 0.86f, h * 0.92f)
            close()
        }

        drawPath(
            path = archPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x55F6D576), Color(0x221F4B3B), Color(0x440A1E2B))
            )
        )
        drawPath(
            path = archPath,
            color = Color(0xFFE6C15A),
            style = Stroke(width = 2.6f)
        )

        // Subtle mosque domes inside arch background
        drawCircle(
            color = Color(0x33F6D576),
            radius = w * 0.18f,
            center = Offset(w * 0.50f, h * 0.48f)
        )

        // Kneeling praying person silhouette
        val personColor = Color(0xFF07131C)
        // Head
        drawCircle(
            color = personColor,
            radius = h * 0.065f,
            center = Offset(w * 0.48f, h * 0.34f)
        )
        // Torso & raised hands in Dua
        val bodyPath = Path().apply {
            moveTo(w * 0.42f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.42f)
            lineTo(w * 0.53f, h * 0.42f)
            lineTo(w * 0.61f, h * 0.38f) // raised arms
            lineTo(w * 0.63f, h * 0.42f)
            lineTo(w * 0.54f, h * 0.50f)
            lineTo(w * 0.54f, h * 0.72f)
            lineTo(w * 0.36f, h * 0.74f) // folded legs
            close()
        }
        drawPath(bodyPath, color = personColor)

        // Calligraphy "اللَّهُمَّ تَقَبَّلْ مِنَّا"
        val duaText = textMeasurer.measure(
            text = "اللَّهُمَّ تَقَبَّلْ مِنَّا",
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFFF6D576)
            )
        )
        drawText(
            textLayoutResult = duaText,
            topLeft = Offset(
                w * 0.50f - duaText.size.width / 2f,
                h * 0.77f
            )
        )
    }
}
