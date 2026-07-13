package com.virginactive.mobile.ui.screens.booking

import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.domain.model.BookingStatus
import com.virginactive.mobile.ui.components.classIcon
import com.virginactive.mobile.ui.theme.MediumGray
import com.virginactive.mobile.ui.theme.Red
import com.virginactive.mobile.ui.theme.StatusGreen
import com.virginactive.mobile.ui.theme.StatusOrange
import com.virginactive.mobile.ui.theme.SurfaceGray
import com.virginactive.mobile.ui.theme.White
import com.virginactive.mobile.util.CalendarHelper
import com.virginactive.mobile.util.DateTimeUtils
import com.virginactive.mobile.util.ReminderHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmationScreen(
    booking: Booking,
    onDone: () -> Unit,
) {
    val calendarHelper = remember { CalendarHelper() }
    val reminderHelper = remember { ReminderHelper() }
    val instance = booking.classInstance
    val isBooked = booking.status == BookingStatus.booked

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Confirmed") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White),
            )
        },
        containerColor = SurfaceGray,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = if (isBooked) Icons.Default.CheckCircle else Icons.Default.HourglassEmpty,
                contentDescription = null,
                tint = if (isBooked) StatusGreen else StatusOrange,
                modifier = Modifier.size(64.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isBooked) "You're booked in!" else "Added to waitlist",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            if (booking.waitlistPosition != null) {
                Text(
                    text = "Position ${booking.waitlistPosition} on the waitlist",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MediumGray,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = classIcon(instance.type.name),
                            contentDescription = null,
                            tint = Red,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            instance.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    DetailRow(Icons.Default.Person, instance.trainer)
                    DetailRow(
                        Icons.Default.Schedule,
                        DateTimeUtils.formatDateTime(instance.startsAt)
                    )
                    DetailRow(Icons.Default.ConfirmationNumber, "Ref: ${booking.bookingId}")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (isBooked) {
                OutlinedButton(
                    onClick = {
                        calendarHelper.addToCalendar(
                            title = instance.title,
                            location = "Virgin Active",
                            description = "Trainer: ${instance.trainer}\nBooking: ${booking.bookingId}",
                            startsAtIso = instance.startsAt,
                            endsAtIso = instance.endsAt,
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add to Calendar")
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { reminderHelper.setReminder(instance.title, instance.startsAt) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set Reminder")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Red),
            ) {
                Text("Done", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DetailRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MediumGray)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MediumGray)
    }
}
