package com.virginactive.mobile.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.virginactive.mobile.domain.model.ClassCarouselItem
import com.virginactive.mobile.domain.model.GoalItem
import com.virginactive.mobile.domain.model.RewardItem
import com.virginactive.mobile.ui.theme.Black
import com.virginactive.mobile.ui.theme.BlueAccent
import com.virginactive.mobile.ui.theme.BorderGray
import com.virginactive.mobile.ui.theme.LightGray
import com.virginactive.mobile.ui.theme.MediumGray
import com.virginactive.mobile.ui.theme.Red
import com.virginactive.mobile.ui.theme.RedDark
import com.virginactive.mobile.ui.theme.RedLight
import com.virginactive.mobile.ui.theme.StatusGreen
import com.virginactive.mobile.ui.theme.StatusOrange
import com.virginactive.mobile.ui.theme.SurfaceGray
import com.virginactive.mobile.ui.theme.TealAccent
import com.virginactive.mobile.ui.theme.White
import com.virginactive.mobile.util.DateTimeUtils
import com.virginactive.mobile.util.openPhoneDialer

private val CarouselCardShape = RoundedCornerShape(16.dp)
private val CarouselCardWidth = 172.dp
private val CarouselCardHeight = 196.dp
private val CardHeaderHeight = 56.dp

@Composable
fun ClassCard(item: ClassCarouselItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    CarouselCard(
        modifier = modifier.clickable(onClick = onClick),
        headerBrush = Brush.linearGradient(listOf(Red, RedDark)),
        headerIcon = classIcon(item.imageRef),
    ) {
        if (item.badge != null) {
            StatusChip(text = item.badge)
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = Black,
        )
        if (item.subtitle.isNotBlank()) {
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MediumGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        if (item.startsAt.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Red,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = DateTimeUtils.formatTime(item.startsAt),
                    style = MaterialTheme.typography.labelLarge,
                    color = Red,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun RewardCard(item: RewardItem, modifier: Modifier = Modifier) {
    CarouselCard(
        modifier = modifier,
        headerBrush = Brush.linearGradient(listOf(Red, RedLight)),
        headerIcon = Icons.Default.CardGiftcard,
    ) {
        if (item.badge != null) {
            StatusChip(text = item.badge, accent = Red)
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = Black,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MediumGray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GoalCard(item: GoalItem, modifier: Modifier = Modifier) {
    val (progress, current, total) = parseGoalProgress(item.subtitle)
    val animatedProgress by animateFloatAsState(progress, animationSpec = tween(800))

    CarouselCard(
        modifier = modifier,
        headerBrush = Brush.linearGradient(listOf(TealAccent, Color(0xFF26A69A))),
        headerIcon = Icons.Default.TrackChanges,
        headerOverlay = {
            if (current != null && total != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White.copy(alpha = 0.22f),
                ) {
                    Text(
                        text = "$current/$total",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = White,
                    )
                }
            }
        },
    ) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = Black,
        )
        if (item.subtitle.isNotBlank()) {
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MediumGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        if (progress > 0f) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = TealAccent,
                    trackColor = LightGray,
                )
                Text(
                    text = "${(progress * 100).toInt()}% complete",
                    style = MaterialTheme.typography.labelSmall,
                    color = TealAccent,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun CarouselCard(
    modifier: Modifier = Modifier,
    headerBrush: Brush,
    headerIcon: ImageVector,
    headerOverlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier
            .width(CarouselCardWidth)
            .height(CarouselCardHeight),
        shape = CarouselCardShape,
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CardHeaderHeight)
                    .background(headerBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = headerIcon,
                    contentDescription = null,
                    tint = White.copy(alpha = 0.9f),
                    modifier = Modifier.size(26.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    content = headerOverlay,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun StatusChip(text: String, accent: Color? = null) {
    // 'Booked', 'Waitlisted', 'On waitlist' — API doesn't pick one. I just look for keywords.
    val isBooked = text.contains("Booked", ignoreCase = true)
    val isWaitlist = text.contains("Waitlist", ignoreCase = true)
    val bg = when {
        isBooked -> StatusGreen.copy(alpha = 0.12f)
        isWaitlist -> StatusOrange.copy(alpha = 0.12f)
        accent != null -> accent.copy(alpha = 0.1f)
        else -> BlueAccent.copy(alpha = 0.1f)
    }
    val fg = when {
        isBooked -> StatusGreen
        isWaitlist -> StatusOrange
        accent != null -> accent
        else -> BlueAccent
    }
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
        )
    }
}

private fun parseGoalProgress(subtitle: String): Triple<Float, Int?, Int?> {
    val match = Regex("""(\d+)\s*of\s*(\d+)""").find(subtitle) ?: return Triple(0f, null, null)
    val (currentStr, totalStr) = match.destructured
    val current = currentStr.toIntOrNull() ?: return Triple(0f, null, null)
    val total = totalStr.toIntOrNull() ?: return Triple(0f, null, null)
    if (total == 0) return Triple(0f, null, null)
    return Triple(current.toFloat() / total, current, total)
}

fun classIcon(imageRef: String?): ImageVector = when (imageRef) {
    "spin" -> Icons.Default.FitnessCenter
    "yoga" -> Icons.Default.SelfImprovement
    "hiit" -> Icons.Default.FitnessCenter
    "pilates" -> Icons.Default.AccessibilityNew
    "swimming" -> Icons.Default.Pool
    "groupWorkout" -> Icons.Default.Group
    else -> Icons.Default.FitnessCenter
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    onViewAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MediumGray,
                )
            }
        }
        if (onViewAll != null) {
            TextButton(
                onClick = onViewAll,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) {
                Text(
                    "View all",
                    style = MaterialTheme.typography.labelLarge,
                    color = Red,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Red,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun GreetingHeader(title: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 12.dp),
    ) {
        val commaIndex = title.indexOf(',')
        if (commaIndex > 0) {
            Text(
                text = title.substring(0, commaIndex + 1),
                style = MaterialTheme.typography.titleMedium,
                color = MediumGray,
            )
            Text(
                text = title.substring(commaIndex + 1).trim(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Black,
            )
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Black,
            )
        }
    }
}

@Composable
fun HomeWelcomeSection(
    greetingTitle: String,
    heroTitle: String,
    heroSubtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(bottom = 20.dp)) {
        GreetingHeader(greetingTitle)
        HeroBanner(
            title = heroTitle,
            subtitle = heroSubtitle,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
fun CarouselEmptyState(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.EventNote,
                contentDescription = null,
                tint = MediumGray,
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MediumGray,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onAction) {
                    Text(actionLabel, color = Red, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun HeroBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val progress = remember(subtitle) { parseHeroProgress(subtitle) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Red, RedDark)))
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = White,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = White.copy(alpha = 0.92f),
                )
            }
            if (progress != null) {
                Spacer(modifier = Modifier.width(12.dp))
                HeroProgressRing(
                    current = progress.first,
                    total = progress.second,
                )
            }
        }
    }
}

@Composable
private fun HeroProgressRing(current: Int, total: Int, modifier: Modifier = Modifier) {
    val progress = current.toFloat() / total.coerceAtLeast(1)
    Box(
        modifier = modifier.size(76.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxSize(),
            color = White,
            trackColor = White.copy(alpha = 0.28f),
            strokeWidth = 6.dp,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$current/$total",
                style = MaterialTheme.typography.titleSmall,
                color = White,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "classes",
                style = MaterialTheme.typography.labelSmall,
                color = White.copy(alpha = 0.85f),
            )
        }
    }
}

private fun parseHeroProgress(subtitle: String): Pair<Int, Int>? {
    val attended = Regex("""attended (\d+)""", RegexOption.IGNORE_CASE)
        .find(subtitle)?.groupValues?.get(1)?.toIntOrNull()
    val remaining = Regex("""(\d+) more to hit""", RegexOption.IGNORE_CASE)
        .find(subtitle)?.groupValues?.get(1)?.toIntOrNull()
    if (attended != null && remaining != null) return attended to (attended + remaining)

    val ofMatch = Regex("""(\d+)\s+of\s+(\d+)""").find(subtitle) ?: return null
    val current = ofMatch.groupValues[1].toIntOrNull() ?: return null
    val total = ofMatch.groupValues[2].toIntOrNull() ?: return null
    return current to total
}

@Composable
fun MyClubCard(
    name: String,
    addressLine: String,
    openingHoursToday: String,
    phoneNumber: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Red.copy(alpha = 0.08f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Red,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Your home club",
                            style = MaterialTheme.typography.labelSmall,
                            color = Red,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Black,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceGray,
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    InfoRow(Icons.Default.Place, addressLine)
                    HorizontalDivider(
                        color = BorderGray.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    InfoRow(Icons.Default.Schedule, "Today: $openingHoursToday")
                    HorizontalDivider(
                        color = BorderGray.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    PhoneInfoRow(phoneNumber)
                }
            }
        }
    }
}

@Composable
private fun PhoneInfoRow(phoneNumber: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { openPhoneDialer(phoneNumber) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Phone,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Red
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = phoneNumber,
            style = MaterialTheme.typography.bodyMedium,
            color = Red,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MediumGray
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MediumGray)
    }
}
