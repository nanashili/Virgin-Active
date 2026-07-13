package com.virginactive.mobile

import android.content.Context

// Needed this so calendar intents work from shared code. Not my proudest moment but it works.
object AndroidContextHolder {
    var context: Context? = null
}
