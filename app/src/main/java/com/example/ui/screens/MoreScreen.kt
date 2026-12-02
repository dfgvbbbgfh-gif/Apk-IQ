package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppRoutes
import com.example.ui.theme.LocalAthanPalette

private data class MoreMenuOption(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

@Composable
fun MoreScreen(
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAthanPalette.current
    val options = listOf(
        MoreMenuOption(
            route = AppRoutes.ADHKAR,
            title = "الأذكار الصباحية والمسائية",
            subtitle = "أذكار المسلم اليومية مع عداد تفاعلي لكل ذكر",
            icon = Icons.Filled.WbSunny,
            accent = Color(0xFFF6D576),
            testTag = "more_adhkar_card"
        ),
        MoreMenuOption(
            route = AppRoutes.TASBEEH,
            title = "التسبيح الإلكتروني",
            subtitle = "مسبحة إلكترونية تفاعلية مع حفظ مجموع التسبيحات",
            icon = Icons.Filled.Fingerprint,
            accent = Color(0xFF1BC464),
            testTag = "more_tasbeeh_card"
        ),
        MoreMenuOption(
            route = AppRoutes.DUAS,
            title = "أدعية يومية",
            subtitle = "مجموعة مختارة من الأدعية المأثورة وأدعية العراق",
            icon = Icons.Filled.Favorite,
            accent = Color(0xFF42C4D8),
            testTag = "more_duas_card"
        ),
        MoreMenuOption(
            route = AppRoutes.SETTINGS,
            title = "إعدادات التطبيق",
            subtitle = "المدينة والمحافظة، طرق الحساب، أصوات الأذان، المظهر وحجم الخط",
            icon = Icons.Filled.Settings,
            accent = Color(0xFFE6C15A),
            testTag = "more_settings_card"
        )
    )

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
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = palette.goldAccent,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "الأقسام الإسلامية والإعدادات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.primaryText
                )
            }

            options.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.goldBorder.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(item.route) }
                        .testTag(item.testTag)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(item.accent.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.accent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.primaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.secondaryText
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = palette.goldAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.cardSurfaceAlt,
                border = BorderStroke(0.8.dp, palette.goldBorder.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "أذان العراق • يعمل بدون إنترنت",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.primaryText
                        )
                        Text(
                            text = "حساب فلكي دقيق لمواقيت الصلاة في بعقوبة وجميع محافظات العراق مع منبه يعمل في الخلفية.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.secondaryText
                        )
                    }
                }
            }
        }
    }
}
