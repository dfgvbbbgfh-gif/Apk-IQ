package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalAthanPalette

object AppRoutes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val QURAN = "quran"
    const val QIBLA = "qibla"
    const val MORE = "more"
    const val ADHKAR = "adhkar"
    const val TASBEEH = "tasbeeh"
    const val DUAS = "duas"
    const val SETTINGS = "settings"
}

private data class NavTabItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
    val isCenterHome: Boolean = false
)

@Composable
fun IraqiBottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    val tabs = listOf(
        NavTabItem(AppRoutes.CALENDAR, R.string.nav_calendar, Icons.Filled.CalendarMonth, "nav_calendar"),
        NavTabItem(AppRoutes.QURAN, R.string.nav_quran, Icons.Filled.MenuBook, "nav_quran"),
        NavTabItem(AppRoutes.HOME, R.string.nav_home, Icons.Filled.Mosque, "nav_home", isCenterHome = true),
        NavTabItem(AppRoutes.QIBLA, R.string.nav_qibla, Icons.Filled.Explore, "nav_qibla"),
        NavTabItem(AppRoutes.MORE, R.string.nav_more, Icons.Filled.MoreHoriz, "nav_more")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.navBarBackground)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = palette.goldBorder.copy(alpha = 0.55f)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = currentRoute == tab.route ||
                    (tab.route == AppRoutes.MORE && currentRoute in setOf(
                        AppRoutes.ADHKAR, AppRoutes.TASBEEH, AppRoutes.DUAS, AppRoutes.SETTINGS
                    ))

                if (tab.isCenterHome) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1.15f)
                            .offset(y = (-10).dp)
                            .testTag(tab.testTag)
                            .clickable { onNavigate(tab.route) }
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(8.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = if (isSelected) {
                                            listOf(Color(0xFF1BC464), Color(0xFF0B5D38))
                                        } else {
                                            listOf(Color(0xFF13483A), Color(0xFF09251E))
                                        }
                                    )
                                )
                                .border(2.dp, palette.goldBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = stringResource(tab.labelRes),
                                tint = palette.goldAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) Color(0xFF3CE37D) else Color(0xFFD6DDD9),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag(tab.testTag)
                            .clickable { onNavigate(tab.route) }
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = if (isSelected) palette.goldAccent else Color(0xFFB7C4BE),
                            modifier = Modifier.size(23.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSelected) palette.goldAccent else Color(0xFFB7C4BE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
