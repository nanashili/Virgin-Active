package com.virginactive.mobile.ui.screens.classdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.hasEnded
import com.virginactive.mobile.domain.model.unavailableDescription
import com.virginactive.mobile.domain.model.unavailableLabel
import com.virginactive.mobile.presentation.viewmodel.ClassDetailViewModel
import com.virginactive.mobile.ui.components.ErrorScreen
import com.virginactive.mobile.ui.components.LoadingScreen
import com.virginactive.mobile.ui.components.UnavailableClassPanel
import com.virginactive.mobile.ui.components.classIcon
import com.virginactive.mobile.ui.theme.MediumGray
import com.virginactive.mobile.ui.theme.Red
import com.virginactive.mobile.ui.theme.RedDark
import com.virginactive.mobile.ui.theme.StatusGreen
import com.virginactive.mobile.ui.theme.StatusOrange
import com.virginactive.mobile.ui.theme.StatusRed
import com.virginactive.mobile.ui.theme.White
import com.virginactive.mobile.util.DateTimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDetailScreen(
    viewModel: ClassDetailViewModel,
    onBack: () -> Unit,
    onBookingConfirmed: (Booking) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Class Details") },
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
            uiState.isLoading -> LoadingScreen(modifier = Modifier.padding(padding))
            uiState.classInstance != null -> {
                val c = uiState.classInstance!!
                val within12h = DateTimeUtils.isWithin12Hours(c.startsAt)

                Column(
                    modifier = Modifier.fillMaxSize().padding(padding)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                            .background(Brush.linearGradient(listOf(Red, RedDark))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = classIcon(c.type.name),
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp),
                        )
                    }
                    Column(modifier = Modifier.padding(20.dp)) {
                        val (statusText, statusColor) = when {
                            viewModel.isBooked() -> "Booked" to StatusGreen
                            viewModel.isWaitlisted() -> "Waitlisted" to StatusOrange
                            c.hasEnded() -> "Class ended" to MediumGray
                            viewModel.hasStarted() -> "In progress" to MediumGray
                            viewModel.isFull() -> "Full" to StatusOrange
                            viewModel.isCancelled() -> "Cancelled" to StatusRed
                            else -> "Available" to StatusGreen
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = statusText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = statusColor,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            c.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Trainer: ${c.trainer}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Time: ${DateTimeUtils.formatDateTime(c.startsAt)}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (viewModel.hasStarted()) {
                            Text(
                                c.unavailableDescription(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MediumGray
                            )
                        } else {
                            Text(
                                "${c.available} of ${c.spots} spots available",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        if (uiState.infoMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = StatusGreen.copy(
                                        alpha = 0.1f
                                    )
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        uiState.infoMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StatusGreen,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        if (uiState.error != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = StatusRed.copy(
                                        alpha = 0.1f
                                    )
                                ),
                            ) {
                                Text(
                                    uiState.error!!,
                                    modifier = Modifier.padding(12.dp),
                                    color = StatusRed,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        if (!viewModel.isCancelled()) {
                            when {
                                viewModel.isBooked() -> {
                                    Button(
                                        onClick = viewModel::showCancelDialog,
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        enabled = !uiState.isBooking,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusRed),
                                    ) { Text("Cancel Booking") }
                                    if (uiState.showCancelDialog) {
                                        AlertDialog(
                                            onDismissRequest = viewModel::dismissCancelDialog,
                                            title = { Text("Cancel Booking") },
                                            text = {
                                                Text(
                                                    if (within12h) {
                                                        "This class starts within 12 hours. You may forfeit any cost associated with the booking. Proceed?"
                                                    } else {
                                                        "Cancel this booking?"
                                                    },
                                                )
                                            },
                                            confirmButton = {
                                                TextButton(
                                                    onClick = viewModel::cancelBooking,
                                                    colors = ButtonDefaults.textButtonColors(
                                                        contentColor = StatusRed
                                                    ),
                                                ) { Text("Cancel Booking") }
                                            },
                                            dismissButton = {
                                                TextButton(onClick = viewModel::dismissCancelDialog) {
                                                    Text(
                                                        "Keep"
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }

                                viewModel.isWaitlisted() -> Button(
                                    onClick = viewModel::cancelBooking,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    enabled = !uiState.isBooking,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusOrange),
                                ) {
                                    if (uiState.isBooking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Text("Leave Waitlist")
                                    }
                                }

                                viewModel.hasStarted() -> UnavailableClassPanel(
                                    title = c.unavailableLabel(),
                                    description = c.unavailableDescription(),
                                    ended = c.hasEnded(),
                                )

                                else -> Button(
                                    onClick = { viewModel.bookClass(onBookingConfirmed) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    enabled = !uiState.isBooking,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (viewModel.isFull()) StatusOrange else Red,
                                    ),
                                ) {
                                    if (uiState.isBooking) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Text(if (viewModel.isFull()) "Join Waitlist" else "Book This Class")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            uiState.error != null -> ErrorScreen(
                message = uiState.error!!,
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )
        }
    }
}
