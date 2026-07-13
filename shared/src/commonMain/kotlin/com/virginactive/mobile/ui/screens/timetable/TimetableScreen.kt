package com.virginactive.mobile.ui.screens.timetable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.ClassInstance
import com.virginactive.mobile.domain.model.ClassStatus
import com.virginactive.mobile.domain.model.UserBookingStatus
import com.virginactive.mobile.domain.model.hasEnded
import com.virginactive.mobile.domain.model.hasStarted
import com.virginactive.mobile.domain.model.unavailableLabel
import com.virginactive.mobile.presentation.viewmodel.TimetableViewModel
import com.virginactive.mobile.ui.components.EmptyScreen
import com.virginactive.mobile.ui.components.ErrorScreen
import com.virginactive.mobile.ui.components.LoadingScreen
import com.virginactive.mobile.ui.components.UnavailableClassBadge
import com.virginactive.mobile.ui.theme.MediumGray
import com.virginactive.mobile.ui.theme.Red
import com.virginactive.mobile.ui.theme.StatusGreen
import com.virginactive.mobile.ui.theme.StatusOrange
import com.virginactive.mobile.ui.theme.StatusRed
import com.virginactive.mobile.ui.theme.SurfaceGray
import com.virginactive.mobile.ui.theme.White
import com.virginactive.mobile.util.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: TimetableViewModel,
    onBack: () -> Unit,
    onClassDetail: (String, String) -> Unit,
    onBookingConfirmed: (Booking) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Timetable") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White),
            )
        },
    ) { padding ->
        when {
            uiState.isLoading && uiState.days.isEmpty() -> LoadingScreen(
                modifier = Modifier.padding(
                    padding
                )
            )

            uiState.error != null && uiState.days.isEmpty() -> ErrorScreen(
                message = uiState.error!!,
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )

            uiState.days.isEmpty() -> EmptyScreen(
                message = "No upcoming classes",
                modifier = Modifier.padding(padding)
            )

            else -> Column(modifier = Modifier.padding(padding)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(uiState.days) { index, day ->
                        FilterChip(
                            selected = index == uiState.selectedDayIndex,
                            onClick = { viewModel.selectDay(index) },
                            label = {
                                Text(
                                    if (index == 0) "Today" else DateTimeUtils.formatDayMonth(day.date),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Red,
                                selectedLabelColor = White
                            ),
                            shape = RoundedCornerShape(20.dp),
                        )
                    }
                }
                if (uiState.bookingError != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusRed.copy(alpha = 0.1f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                uiState.bookingError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusRed,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = viewModel::dismissBookingError) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                uiState.days.getOrNull(uiState.selectedDayIndex)?.let { day ->
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            Text(
                                text = if (uiState.selectedDayIndex == 0) "Today" else DateTimeUtils.formatFullDate(
                                    day.date
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                        items(day.classes, key = { it.classId }) { classInstance ->
                            TimetableClassRow(
                                classInstance = classInstance,
                                isBooking = uiState.bookingClassId == classInstance.classId,
                                onRowClick = {
                                    onClassDetail(
                                        classInstance.clubId,
                                        classInstance.classId
                                    )
                                },
                                onBookClick = {
                                    viewModel.bookClass(
                                        classInstance,
                                        onBookingConfirmed
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimetableClassRow(
    classInstance: ClassInstance,
    isBooking: Boolean,
    onRowClick: () -> Unit,
    onBookClick: () -> Unit,
) {
    val isUnavailable = classInstance.hasStarted() &&
            classInstance.userBookingStatus == UserBookingStatus.none &&
            classInstance.status != ClassStatus.cancelled
    val isEnded = classInstance.hasEnded()

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onRowClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnavailable) SurfaceGray else White,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnavailable) 0.dp else 1.dp),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier.width(60.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    DateTimeUtils.formatTime(classInstance.startsAt),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnavailable) MediumGray else Red,
                )
                Text("—", style = MaterialTheme.typography.bodySmall, color = MediumGray)
                Text(
                    DateTimeUtils.formatTime(classInstance.endsAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MediumGray,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    classInstance.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isUnavailable) MediumGray else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    classInstance.trainer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MediumGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                val (statusText, statusColor) = when {
                    classInstance.status == ClassStatus.cancelled -> "Cancelled" to StatusRed
                    classInstance.userBookingStatus == UserBookingStatus.booked -> "You're booked" to StatusGreen
                    classInstance.userBookingStatus == UserBookingStatus.waitlisted -> "On waitlist" to StatusOrange
                    isEnded -> "Class ended" to MediumGray
                    classInstance.hasStarted() -> "In progress" to MediumGray
                    classInstance.status == ClassStatus.available -> "${classInstance.available} spots left" to StatusGreen
                    classInstance.status == ClassStatus.full -> "Full — join waitlist" to StatusOrange
                    else -> "" to MediumGray
                }
                Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
                if (isUnavailable) {
                    Text(
                        "${DateTimeUtils.formatTime(classInstance.startsAt)} – ${
                            DateTimeUtils.formatTime(
                                classInstance.endsAt
                            )
                        }",
                        style = MaterialTheme.typography.labelSmall,
                        color = MediumGray,
                    )
                }
            }
            when {
                classInstance.status == ClassStatus.cancelled -> {}
                classInstance.userBookingStatus == UserBookingStatus.booked -> {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Booked",
                        tint = StatusGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }

                classInstance.userBookingStatus == UserBookingStatus.waitlisted -> {
                    Icon(
                        Icons.Default.HourglassEmpty,
                        contentDescription = "Waitlisted",
                        tint = StatusOrange,
                        modifier = Modifier.size(28.dp)
                    )
                }

                isUnavailable -> {
                    UnavailableClassBadge(
                        label = classInstance.unavailableLabel(),
                        ended = isEnded,
                    )
                }

                else -> {
                    Button(
                        onClick = onBookClick,
                        enabled = !isBooking,
                        colors = ButtonDefaults.buttonColors(containerColor = Red),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        if (isBooking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                if (classInstance.status == ClassStatus.full) "Waitlist" else "Book",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
