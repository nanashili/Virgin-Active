package com.virginactive.mobile

// Emulator can't reach my Mac's localhost — 10.0.2.2 is the host.
actual fun getBaseUrl(): String = "http://10.0.2.2:8080/"
