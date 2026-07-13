package com.virginactive.mobile.util

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual fun openPhoneDialer(phoneNumber: String) {
    val digits = phoneNumber.filter { it.isDigit() || it == '+' }
    val url = NSURL.URLWithString("tel:$digits") ?: return
    UIApplication.sharedApplication.openURL(
        url,
        options = emptyMap<Any?, Any>(),
        completionHandler = null
    )
}
