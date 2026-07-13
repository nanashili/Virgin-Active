package com.virginactive.mobile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.virginactive.mobile.di.AppContainer
import com.virginactive.mobile.domain.model.Booking
import com.virginactive.mobile.presentation.viewmodel.ClassDetailViewModel
import com.virginactive.mobile.presentation.viewmodel.HomeViewModel
import com.virginactive.mobile.presentation.viewmodel.LoginViewModel
import com.virginactive.mobile.presentation.viewmodel.TimetableViewModel
import com.virginactive.mobile.ui.screens.booking.BookingConfirmationScreen
import com.virginactive.mobile.ui.screens.classdetail.ClassDetailScreen
import com.virginactive.mobile.ui.screens.home.HomeScreen
import com.virginactive.mobile.ui.screens.login.LoginScreen
import com.virginactive.mobile.ui.screens.timetable.TimetableScreen
import com.virginactive.mobile.ui.theme.VirginActiveTheme

enum class Screen { Login, Home, ClassDetail, Timetable, BookingConfirmation }

@Composable
fun App() {
    val container = remember { AppContainer() }
    var screen by remember { mutableStateOf(Screen.Login) }
    var classDetailClubId by remember { mutableStateOf("") }
    var classDetailClassId by remember { mutableStateOf("") }
    var timetableClubId by remember { mutableStateOf("") }
    var confirmedBooking by remember { mutableStateOf<Booking?>(null) }
    var sessionNonce by remember { mutableIntStateOf(0) }

    VirginActiveTheme {
        when (screen) {
            Screen.Login -> {
                val vm: LoginViewModel = viewModel { LoginViewModel(container.repository) }
                LoginScreen(
                    viewModel = vm,
                    onSuccess = { screen = Screen.Home },
                )
            }

            Screen.Home -> {
                val vm: HomeViewModel = viewModel(key = "home-$sessionNonce") {
                    HomeViewModel(container.repository, container.bookingStatusStore)
                }
                HomeScreen(
                    viewModel = vm,
                    onLogout = {
                        container.logout()
                        sessionNonce++
                        screen = Screen.Login
                    },
                    onTimetable = { timetableClubId = it; screen = Screen.Timetable },
                    onClassDetail = { cid, clid ->
                        classDetailClubId = cid
                        classDetailClassId = clid
                        screen = Screen.ClassDetail
                    },
                )
            }

            Screen.ClassDetail -> {
                val vm: ClassDetailViewModel = viewModel(
                    key = "$classDetailClubId/$classDetailClassId/$sessionNonce",
                ) {
                    ClassDetailViewModel(
                        container.repository,
                        classDetailClubId,
                        classDetailClassId,
                        container.bookingStatusStore,
                    )
                }
                ClassDetailScreen(
                    viewModel = vm,
                    onBack = { screen = Screen.Home },
                    onBookingConfirmed = { booking ->
                        confirmedBooking = booking
                        screen = Screen.BookingConfirmation
                    },
                )
            }

            Screen.Timetable -> {
                val vm: TimetableViewModel = viewModel(key = "$timetableClubId/$sessionNonce") {
                    TimetableViewModel(
                        container.repository,
                        timetableClubId,
                        container.bookingStatusStore
                    )
                }
                TimetableScreen(
                    viewModel = vm,
                    onBack = { screen = Screen.Home },
                    onClassDetail = { cid, clid ->
                        classDetailClubId = cid
                        classDetailClassId = clid
                        screen = Screen.ClassDetail
                    },
                    onBookingConfirmed = { booking ->
                        confirmedBooking = booking
                        screen = Screen.BookingConfirmation
                    },
                )
            }

            Screen.BookingConfirmation -> confirmedBooking?.let { booking ->
                BookingConfirmationScreen(
                    booking = booking,
                    onDone = { confirmedBooking = null; screen = Screen.Home },
                )
            }
        }
    }
}
