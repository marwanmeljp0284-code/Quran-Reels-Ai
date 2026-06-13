package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle as ComposeFontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BackgroundCategory
import com.example.model.FontStyle
import com.example.model.SubtitleStyle
import kotlin.math.cos
import kotlin.math.sin

// Simple particle helper
data class AmbientParticle(
    var x: Float,
    var y: Float,
    var speedY: Float,
    var speedX: Float,
    var size: Float,
    var maxAlpha: Float,
    var angle: Float = 0f,
    var angleSpeed: Float = 0.05f
)

@Composable
fun ReelRenderer(
    category: BackgroundCategory,
    arabicText: String,
    englishText: String,
    isPlaying: Boolean,
    vocalProgress: Float, // 0.0 to 1.0 representing active verse time
    speedMultiplier: Float, // 0.5f to 1.5f
    fontStyle: FontStyle,
    subtitleStyle: SubtitleStyle,
    customGlowColor: Color = Color(0xFFD4AF37),
    modifier: Modifier = Modifier
) {
    // Continuous time animation for smooth background loops
    val infiniteTransition = rememberInfiniteTransition(label = "backgroundLoop")
    val timeState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    // Adjust speed of the animation based on users speed control!
    val effectiveTime = if (isPlaying) timeState * speedMultiplier else timeState * 0.1f

    // Particles list cached to avoid allocations during draws
    val particles = remember(category) {
        List(35) {
            AmbientParticle(
                x = (10..90).random() / 100f,
                y = (10..95).random() / 100f,
                speedY = -(1..3).random() / 1000f,
                speedX = (-10..10).random() / 4000f,
                size = (4..12).random().toFloat(),
                maxAlpha = (40..90).random() / 100f
            )
        }
    }

    // Map FontStyle to standard Android families safely and beautifully
    val textFontFamily = when (fontStyle) {
        FontStyle.CLASSIC_CALLIGRAPHY -> FontFamily.Serif
        FontStyle.MODERN_MINIMALIST -> FontFamily.SansSerif
        FontStyle.GEOMETRIC_BOLD -> FontFamily.Default
        FontStyle.MONOSPACE_NASKH -> FontFamily.Monospace
    }

    val textFontWeight = when (fontStyle) {
        FontStyle.GEOMETRIC_BOLD -> FontWeight.Black
        else -> FontWeight.Bold
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black)
            .testTag("reel_viewport_container")
    ) {
        // Nature Background Simulation Drawing
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("reel_canvas_layer")
        ) {
            val width = size.width
            val height = size.height

            // Render different natural scenery elements procedurally
            when (category) {
                BackgroundCategory.MOUNTAINS -> {
                    drawMountainsBackground(width, height, effectiveTime, particles)
                }
                BackgroundCategory.WATERFALLS -> {
                    drawWaterfallsBackground(width, height, effectiveTime, particles)
                }
                BackgroundCategory.OCEAN -> {
                    drawOceanBackground(width, height, effectiveTime, particles)
                }
                BackgroundCategory.SUNSET -> {
                    drawSunsetBackground(width, height, effectiveTime, particles)
                }
                BackgroundCategory.RAIN -> {
                    drawRainBackground(width, height, effectiveTime, particles)
                }
                BackgroundCategory.FOREST -> {
                    drawForestBackground(width, height, effectiveTime, particles)
                }
                BackgroundCategory.SKY_CLOUDS -> {
                    drawSkyCloudsBackground(width, height, effectiveTime, particles)
                }
            }

            // Always overlay luxury golden geometric frames as dynamic overlays
            drawDivineVignetteFrame(width, height)
        }

        // Subtitle text overlaid on top of canvas.
        // We do word highlighting or custom cinematic rendering based on SubtitleStyle!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Tag: Quran Reels AI Premium Creator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(100))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "✨ QURAN REELS AI",
                        style = TextStyle(
                            color = Color(0xFFD4AF37),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    )
                }
            }

            // Arabic Ayah (Big elegant text container in the center third)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background backplate glow for premium text visibility
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(180.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF041B10).copy(alpha = 0.7f),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.width * 0.6f
                            )
                        }
                )

                // Render animated Arabic Text
                ArabicAnimatedText(
                    text = arabicText,
                    vocalProgress = vocalProgress,
                    subtitleStyle = subtitleStyle,
                    fontFamily = textFontFamily,
                    fontWeight = textFontWeight,
                    glowColor = customGlowColor
                )
            }

            // English Translation and Footer info (bottom third)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                    .padding(top = 16.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // English translation with custom style matching
                Text(
                    text = englishText,
                    style = TextStyle(
                        color = Color(0xFFF9F6F0),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("reel_english_subtitle")
                )

                // Beautiful divider element in gold
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.5.dp)
                        .background(Color(0xFFD4AF37))
                )
            }
        }
    }
}

/**
 * Animated implementation of Arabic Ayah to highlight current progress elegantly
 */
@Composable
fun ArabicAnimatedText(
    text: String,
    vocalProgress: Float,
    subtitleStyle: SubtitleStyle,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    glowColor: Color
) {
    // Break arabic words to highlight word-by-word
    val words = text.split(" ")
    val activeWordCount = (words.size * vocalProgress).toInt().coerceIn(0, words.size)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (subtitleStyle) {
            SubtitleStyle.WORD_EXPLOSION -> {
                // Active word is highlighted in blazing gold, other words fading cream
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Show all words, highlight active word using rich flow layout style
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            words.forEachIndexed { index, word ->
                                val isWordActive = index == (activeWordCount - 1).coerceAtLeast(0)
                                val scale = if (isWordActive) 1.25f else 1.00f
                                    val color = if (isWordActive) glowColor else Color(0xDDAEAEB6)

                                    Text(
                                        text = "$word ",
                                        style = TextStyle(
                                            fontSize = (28 * scale).sp,
                                            fontWeight = if (isWordActive) FontWeight.ExtraBold else fontWeight,
                                            fontFamily = fontFamily,
                                            textAlign = TextAlign.Center,
                                            color = color,
                                            shadow = if (isWordActive) Shadow(
                                                color = glowColor.copy(alpha = 0.8f),
                                                blurRadius = 15f
                                            ) else null
                                        ),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                            }
                        }
                    }
                }
            }

            SubtitleStyle.TYPOGRAPHY_FADE -> {
                // Beautiful overall text rendering with gentle breathing glow based on timing progress
                val alphaMultiplier = 0.7f + 0.3f * sin(vocalProgress * Math.PI.toFloat())
                Text(
                    text = text,
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = fontWeight,
                        fontFamily = fontFamily,
                        lineHeight = 48.sp,
                        textAlign = TextAlign.Center,
                        color = Color(0xFFF9F6F0).copy(alpha = alphaMultiplier),
                        shadow = Shadow(
                            color = glowColor.copy(alpha = 0.5f),
                            blurRadius = 12f
                        )
                    )
                )
            }

            SubtitleStyle.ZOOM_BOUNCE -> {
                // Scale is directly tied to the current progress pulse
                val pulseScale = 0.95f + 0.12f * sin(vocalProgress * Math.PI.toFloat() * 2f)
                Text(
                    text = text,
                    style = TextStyle(
                        fontSize = (30 * pulseScale).sp,
                        fontWeight = fontWeight,
                        fontFamily = fontFamily,
                        lineHeight = 44.sp,
                        textAlign = TextAlign.Center,
                        color = glowColor,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(3f, 3f),
                            blurRadius = 6f
                        )
                    )
                )
            }

            SubtitleStyle.TRADITIONAL_SCROLL -> {
                // Elegant plain centered text styled in luxury serif italic
                Text(
                    text = text,
                    style = TextStyle(
                        fontSize = 28.sp,
                        fontStyle = ComposeFontStyle.Italic,
                        fontWeight = fontWeight,
                        fontFamily = fontFamily,
                        lineHeight = 44.sp,
                        textAlign = TextAlign.Center,
                        color = Color(0xFFFDFBF7),
                        shadow = Shadow(
                            color = Color(0xFFAA7C11),
                            blurRadius = 4f
                        )
                    )
                )
            }
        }
    }
}

// Draw natural scenery elements inside Compose Canvas:

private fun DrawScope.drawMountainsBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // 1. Sky Gradient: Divine Dusk
    val skyBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF030C16), Color(0xFF072418), Color(0xFF10462F))
    )
    drawRect(brush = skyBrush)

    // 2. Far Mountains Layer (Slow speed)
    val farPath = Path().apply {
        moveTo(0f, height * 0.75f)
        for (x in 0..width.toInt() step 20) {
            val y = height * 0.65f + 40f * sin((x + time * 0.2f) * 0.005f) + 15f * cos((x * 0.015f))
            lineTo(x.toFloat(), y)
        }
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
    drawPath(path = farPath, color = Color(0xFF032215))

    // 3. Medium Mountains Layer (Medium speed)
    val midPath = Path().apply {
        moveTo(0f, height * 0.85f)
        for (x in 0..width.toInt() step 20) {
            val y = height * 0.74f + 30f * sin((x - time * 0.5f) * 0.012f) + 10f * cos(x * 0.02f)
            lineTo(x.toFloat(), y)
        }
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
    drawPath(path = midPath, color = Color(0xFF02170D))

    // 4. Draw Rising Divine Golden Particles
    particles.forEach { p ->
        p.y += p.speedY * 0.5f
        p.x += p.speedX * 0.2f
        if (p.y < 0) p.y = 1f
        if (p.x < 0 || p.x > 1) p.x = (10..90).random() / 100f

        val posX = p.x * width
        val posY = p.y * height
        drawCircle(
            color = Color(0xFFD4AF37).copy(alpha = p.maxAlpha * 0.6f),
            radius = p.size * 0.5f,
            center = Offset(posX, posY)
        )
    }
}

private fun DrawScope.drawWaterfallsBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // Dark deep-forest vignette
    val backBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF02120A), Color(0xFF062215), Color(0xFF020E08))
    )
    drawRect(brush = backBrush)

    // Mountainside cliffs on Left & Right halves
    val valleyPathL = Path().apply {
        moveTo(0f, 0f)
        lineTo(width * 0.3f, 0f)
        lineTo(width * 0.2f, height)
        lineTo(0f, height)
        close()
    }
    drawPath(path = valleyPathL, color = Color(0xFF03140C))

    val valleyPathR = Path().apply {
        moveTo(width, 0f)
        lineTo(width * 0.7f, 0f)
        lineTo(width * 0.8f, height)
        lineTo(width, height)
        close()
    }
    drawPath(path = valleyPathR, color = Color(0xFF03140C))

    // Beautiful vertical flowing waterfall streams in center
    val streamWidth = width * 0.35f
    val streamStart = width * 0.325f
    val streamCount = 5
    for (i in 0 until streamCount) {
        val streamX = streamStart + (streamWidth / streamCount) * i + (5f * sin(time * 0.1f + i))
        val alphaFlow = 0.3f + 0.3f * sin(time * 0.2f + i)

        // Draw flowing thread
        drawLine(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE0F7FA).copy(alpha = 0.0f), Color(0xFFB2EBF2).copy(alpha = alphaFlow + 0.2f), Color(0xFFE0F7FA).copy(alpha = 0.1f))
            ),
            start = Offset(streamX, 0f),
            end = Offset(streamX + (10f * sin(time * 0.05f)), height),
            strokeWidth = 6f
        )
    }

    // Mist foam rising from waterfall bottom
    particles.forEachIndexed { i, p ->
        // Fast upward speed representing water splash mist
        p.y += p.speedY * 1.5f
        p.x += p.speedX * 0.8f
        if (p.y < 0.6) p.y = 1f // reset near bottom 40%
        if (p.x < 0.25f || p.x > 0.75f) p.x = 0.35f + (0.3f * (i % 10) / 10f)

        drawCircle(
            color = Color(0xFFE0F7FA).copy(alpha = p.maxAlpha * 0.4f),
            radius = p.size * 1.3f,
            center = Offset(p.x * width, p.y * height)
        )
    }
}

private fun DrawScope.drawOceanBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // Water gradient deep blue teal
    val oceanBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF001B2B), Color(0xFF00223E), Color(0xFF033F53))
    )
    drawRect(brush = oceanBrush)

    // Play with sunbeams slicing down
    for (i in 0..3) {
        val rayStartX = width * (0.2f + i * 0.25f) + (20f * sin(time * 0.01f + i))
        val rayPath = Path().apply {
            moveTo(rayStartX, 0f)
            lineTo(rayStartX + 60f, 0f)
            lineTo(rayStartX + 180f, height)
            lineTo(rayStartX + 40f, height)
            close()
        }
        drawPath(
            path = rayPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color(0xFFE0F7FA).copy(alpha = 0.04f), Color.Transparent)
            )
        )
    }

    // Interactive sea waves undulating
    val wavePath1 = Path().apply {
        moveTo(0f, height * 0.82f)
        for (x in 0..width.toInt() step 15) {
            val y = height * 0.82f + 16f * sin((x + time * 0.6f) * 0.015f)
            lineTo(x.toFloat(), y)
        }
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
    drawPath(path = wavePath1, color = Color(0xFF011C2B).copy(alpha = 0.7f))

    val wavePath2 = Path().apply {
        moveTo(0f, height * 0.87f)
        for (x in 0..width.toInt() step 15) {
            val y = height * 0.87f + 12f * cos((x - time * 0.4f) * 0.02f)
            lineTo(x.toFloat(), y)
        }
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
    drawPath(path = wavePath2, color = Color(0xFF00111F))

    // Water sub-bubbles drifting up
    particles.forEach { p ->
        p.y += p.speedY * 0.6f
        p.x += p.speedX * 0.5f
        if (p.y < 0.1) p.y = 0.95f
        if (p.x < 0 || p.x > 1) p.x = (5..95).random() / 100f

        val posX = p.x * width
        val posY = p.y * height
        // Draw bubble hollow ring
        drawCircle(
            color = Color(0xFFB2EBF2).copy(alpha = p.maxAlpha * 0.35f),
            radius = p.size * 0.7f,
            center = Offset(posX, posY),
            style = Stroke(width = 1.5f)
        )
    }
}

private fun DrawScope.drawSunsetBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // Epic Sunset: Dark deep purple, crimson-rose, amber gold
    val sunsetBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF050512), Color(0xFF2E081B), Color(0xFF6B1D2F), Color(0xFFC46A27), Color(0xFFE5A642))
    )
    drawRect(brush = sunsetBrush)

    // Center Golden Glowing Sun Orb
    val sunCenterY = height * 0.5f + (30f * sin(time * 0.005f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF7C2), Color(0xFFFFA726).copy(alpha = 0.5f), Color.Transparent)
        ),
        radius = width * 0.45f,
        center = Offset(width * 0.5f, sunCenterY)
    )

    drawCircle(
        color = Color(0xFFFFF9C4),
        radius = width * 0.16f,
        center = Offset(width * 0.5f, sunCenterY)
    )

    // Golden Sunset sparks floating slow in spiral motion
    particles.forEachIndexed { i, p ->
        p.angle += p.angleSpeed
        p.y += p.speedY * 0.3f
        val horizontalWave = 20f * sin(p.angle + i)

        if (p.y < 0) p.y = 1f

        val posX = p.x * width + horizontalWave
        val posY = p.y * height

        drawCircle(
            color = Color(0xFFFFD54F).copy(alpha = p.maxAlpha * 0.8f),
            radius = p.size * 0.4f,
            center = Offset(posX, posY)
        )
    }
}

private fun DrawScope.drawRainBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // Atmospheric dark storm charcoal background
    val rainBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0A0C0E), Color(0xFF14191C), Color(0xFF0B1412))
    )
    drawRect(brush = rainBrush)

    // Diagonal rain streaks falling fast
    val rainCount = 40
    for (i in 0..rainCount) {
        val yOffset = (time * 12f + i * (height / rainCount)) % height
        val xOffset = (i * (width / rainCount) - (time * 2f)) % width
        val finalX = if (xOffset < 0) xOffset + width else xOffset

        drawLine(
            color = Color(0xFFB0BEC5).copy(alpha = 0.4f),
            start = Offset(finalX, yOffset),
            end = Offset(finalX - 10f, yOffset + 35f),
            strokeWidth = 1.5f
        )
    }

    // Concentric rain ripple rings on ground (visual aesthetic comfort)
    for (i in 0..4) {
        val rx = width * (0.15f + i * 0.2f) + (10f * sin(time * 0.05f + i))
        val ry = height * (0.85f + 0.03f * i)
        val maxRadius = 30f + 25f * ((time * 0.05f + i) % 3f)
        val scaleAlpha = (1f - (maxRadius / 105f)).coerceIn(0f, 1f)

        drawOval(
            color = Color(0xFFCFD8DC).copy(alpha = scaleAlpha * 0.25f),
            topLeft = Offset(rx - maxRadius, ry - maxRadius * 0.4f),
            size = Size(maxRadius * 2, maxRadius * 0.8f),
            style = Stroke(width = 1f)
        )
    }
}

private fun DrawScope.drawForestBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // Rich deep evergreen forest canopy gradient
    val forestBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF020F09), Color(0xFF042214), Color(0xFF021B10))
    )
    drawRect(brush = forestBrush)

    // Draw stylized luxury silhouettes of pine trees
    for (i in 0..5) {
        val treeBaseX = width * (0.15f + i * 0.2f) + (5f * sin(time * 0.02f + i))
        val treeHeight = height * 0.45f + 50f * cos(i.toFloat())

        // Draw multiple stacked pine triangles
        val treeSway = 15f * sin(time * 0.01f + i)
        val treePath = Path().apply {
            moveTo(treeBaseX + treeSway, height - treeHeight)
            lineTo(treeBaseX - 35f, height)
            lineTo(treeBaseX + 35f, height)
            close()
        }
        drawPath(path = treePath, color = Color(0xFF02100A))
    }

    // Emerald bio-luminescent forest spores winding in air
    particles.forEachIndexed { i, p ->
        p.angle += p.angleSpeed
        p.y += p.speedY * 0.35f
        val waveSwing = 35f * sin(p.angle * 0.6f + i)

        if (p.y < 0) p.y = 1f

        val finalX = p.x * width + waveSwing
        val finalY = p.y * height

        drawCircle(
            color = Color(0xFF4CAF50).copy(alpha = p.maxAlpha * 0.7f),
            radius = p.size * 0.5f,
            center = Offset(finalX, finalY)
        )
    }
}

private fun DrawScope.drawSkyCloudsBackground(
    width: Float,
    height: Float,
    time: Float,
    particles: List<AmbientParticle>
) {
    // Soft dawn sky (deep blue, warm peach-rose)
    val skyBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0C1033), Color(0xFF381F47), Color(0xFF703248), Color(0xFF9E504F))
    )
    drawRect(brush = skyBrush)

    // Layer clouds floating slow and majestic
    val cloudCount = 4
    for (i in 0 until cloudCount) {
        val cloudSpeed = 0.08f * (i + 1)
        val cloudX = ((time * cloudSpeed * 100f) + (i * width * 0.35f)) % (width + 300f) - 150f
        val cloudY = height * (0.2f + 0.1f * i)

        drawCircle(
            color = Color(0xFFFFF1F1).copy(alpha = 0.12f),
            radius = 110.dp.toPx(),
            center = Offset(cloudX, cloudY)
        )
        drawCircle(
            color = Color(0xFFFFECEC).copy(alpha = 0.08f),
            radius = 140.dp.toPx(),
            center = Offset(cloudX + 40.dp.toPx(), cloudY + 15.dp.toPx())
        )
    }

    // Celestial rising stars / sky sparkles
    particles.forEach { p ->
        p.y += p.speedY * 0.15f
        p.angle += p.angleSpeed
        val twinkleAlpha = p.maxAlpha * (0.5f + 0.5f * sin(p.angle))

        if (p.y < 0) p.y = 1f

        drawCircle(
            color = Color.White.copy(alpha = twinkleAlpha),
            radius = p.size * 0.3f,
            center = Offset(p.x * width, p.y * height)
        )
    }
}

private fun DrawScope.drawDivineVignetteFrame(width: Float, height: Float) {
    // Draw classic cinematic vignette frame edges
    val vignette = Brush.radialGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
        center = Offset(width / 2, height / 2),
        radius = height * 0.72f
    )
    drawRect(brush = vignette)

    // Luxury outer thin gold border lining
    val rimPadding = 12.dp.toPx()
    drawRect(
        color = Color(0xFFD4AF37).copy(alpha = 0.15f),
        topLeft = Offset(rimPadding, rimPadding),
        size = Size(width - rimPadding * 2, height - rimPadding * 2),
        style = Stroke(width = 1.dp.toPx())
    )
}
