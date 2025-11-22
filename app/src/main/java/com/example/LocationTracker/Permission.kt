package com.example.LocationTracker

import android.content.Context
import android.content.Intent
import android.provider.Settings


fun openGpsSettings(context: Context) {
    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    context.startActivity(intent)
}
