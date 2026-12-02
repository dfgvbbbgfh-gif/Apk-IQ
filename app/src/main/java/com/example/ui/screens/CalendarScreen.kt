package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.HijriCalendarHelper
import com.example.ui.theme.LocalAthanPalette

@Composable
fun CalendarScreen(
    dateSummary: HijriCalendarHelper.DateSummary,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    var displayYear by remember { mutableIntStateOf(dateSummary.hijriYear) }
    var displayMonth by remember { mutableIntStateOf(dateSummary.hijriMonth1Based) }

    val (startOffset, monthDays) = remember(displayYear, displayMonth) {
        HijriCalendarHelper.getHijriMonthDays(displayYear, displayMonth)
    }
    val monthName = HijriCalendarHelper.hijriMonthsArabic.getOrElse(displayMonth - 1) { "" }
    val monthEvents = remember(displayMonth) {
        HijriCalendarHelper.islamicEvents.filter { it.hijriMonth == displayMonth }
    }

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
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = palette.goldAccent,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "التقويم الهجري والمناسبات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.primaryText
                )
            }

            // Today Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.cardSurfaceAlt,
                border = BorderStroke(1.dp, palette.goldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dateSummary.hijriFullArabic,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldAccent
                    )
                    Text(
                        text = dateSummary.gregorianFullArabic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.secondaryText
                    )
                }
            }

            // Month Switcher + Calendar Grid
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.goldBorder.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (displayMonth == 1) {
                                    displayMonth = 12
                                    displayYear -= 1
                                } else {
                                    displayMonth -= 1
                                }
                            },
                            modifier = Modifier.testTag("hijri_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "الشهر السابق",
                                tint = palette.goldAccent
                            )
                        }

                        Text(
                            text = "$monthName $displayYear هـ",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.primaryText
                        )

                        IconButton(
                            onClick = {
                                if (displayMonth == 12) {
                                    displayMonth = 1
                                    displayYear += 1
                                } else {
                                    displayMonth += 1
                                }
                            },
                            modifier = Modifier.testTag("hijri_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "الشهر التالي",
                                tint = palette.goldAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val headers = listOf("سبت", "أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        headers.forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.goldAccent,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val totalCells = startOffset + monthDays.size
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val index = r * 7 + c - startOffset
                                if (index in monthDays.indices) {
                                    val cell = monthDays[index]
                                    val hasEvent = cell.events.isNotEmpty()
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    cell.isToday -> palette.emeraldAccent
                                                    hasEvent -> palette.goldAccent.copy(alpha = 0.20f)
                                                    else -> palette.cardSurfaceAlt.copy(alpha = 0.5f)
                                                }
                                            )
                                            .then(
                                                if (hasEvent || cell.isToday)
                                                    Modifier.border(1.dp, palette.goldBorder, RoundedCornerShape(10.dp))
                                                else Modifier
                                            )
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = cell.hijriDay.toString(),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (cell.isToday) Color.White else palette.primaryText
                                            )
                                            Text(
                                                text = "${cell.gregorianDay}/${cell.gregorianMonth}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (cell.isToday) Color.White.copy(alpha = 0.9f) else palette.secondaryText
                                            )
                                            if (hasEvent) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.goldAccent)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Events in this month or all annual events
            Text(
                text = if (monthEvents.isNotEmpty()) "مناسبات شهر $monthName" else "أبرز المناسبات الإسلامية السنوية",
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent
            )
            val displayedEvents = if (monthEvents.isNotEmpty()) monthEvents else HijriCalendarHelper.islamicEvents
            displayedEvents.forEach { ev ->
                val evMonthName = HijriCalendarHelper.hijriMonthsArabic.getOrElse(ev.hijriMonth - 1) { "" }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(0.8.dp, palette.goldBorder.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Event,
                            contentDescription = null,
                            tint = palette.goldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ev.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.primaryText
                            )
                            Text(
                                text = "${ev.hijriDay} $evMonthName • ${ev.description}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.secondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}
