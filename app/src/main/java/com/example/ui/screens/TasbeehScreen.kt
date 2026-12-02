package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AdhkarAndDuasData
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalAthanPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbeehScreen(
    tasbeehState: Triple<Int, Int, Int>,
    onIncrement: () -> Unit,
    onResetCurrent: () -> Unit,
    onSelectPhrase: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    val haptics = LocalHapticFeedback.current
    val (count, totalLifetime, phraseIndex) = tasbeehState
    val phrases = AdhkarAndDuasData.tasbeehPhrases
    val (phraseText, target) = phrases.getOrElse(phraseIndex) { phrases.first() }
    val progress = ((count % target).let { if (count > 0 && it == 0) target else it }).toFloat() / target.toFloat()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom))
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tasbeeh_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = palette.goldAccent
                        )
                    }
                    Text(
                        text = "التسبيح الإلكتروني",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.primaryText
                    )
                }

                IconButton(onClick = onResetCurrent, modifier = Modifier.testTag("tasbeeh_reset")) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "تصفير العداد",
                        tint = palette.goldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Dhikr Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.2.dp, palette.goldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = phraseText,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = palette.goldAccent,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الهدف: $target  •  المجموع الكلي: $totalLifetime",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Glowing Interactive Tasbeeh Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(230.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(palette.cardSurfaceAlt, palette.cardSurface)
                        )
                    )
                    .border(2.dp, palette.goldBorder.copy(alpha = 0.5f), CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onIncrement()
                    }
                    .testTag("tasbeeh_tap_button")
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    strokeWidth = 10.dp,
                    color = palette.emeraldAccent,
                    trackColor = palette.goldBorder.copy(alpha = 0.2f),
                    modifier = Modifier.size(214.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                        color = palette.primaryText
                    )
                    Text(
                        text = "اضغط للتسبيح",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.goldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "اختر صيغة التسبيح:",
                style = MaterialTheme.typography.titleMedium,
                color = palette.primaryText,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                phrases.forEachIndexed { idx, (text, _) ->
                    FilterChip(
                        selected = idx == phraseIndex,
                        onClick = { onSelectPhrase(idx) },
                        label = { Text(text, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }
    }
}
