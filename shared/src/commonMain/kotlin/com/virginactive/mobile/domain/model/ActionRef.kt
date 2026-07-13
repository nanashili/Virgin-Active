package com.virginactive.mobile.domain.model

sealed class ActionRef {
    data class OpenClass(val clubId: String, val classId: String) : ActionRef()
    data class OpenTimetable(val clubId: String) : ActionRef()
}
