package com.example.disasterreliefmanagementsystem.utils

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.tasks.CancellationTokenSource


fun isLocationPermissionGranted(activity: Activity): Boolean {
    val fine = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

/**
 * 📌 Show rationale dialog before requesting permission
 */
fun showLocationRationaleDialog(
    activity: Activity,
    onRequest: () -> Unit
) {
    AlertDialog.Builder(activity)
        .setTitle("Location Permission Needed")
        .setMessage(
            "This app uses your location to display nearby emergency resources during disasters. " +
                    "Please allow location access to enable this feature."
        )
        .setPositiveButton("Allow") { _, _ -> onRequest() }
        .setNegativeButton("Not Now", null)
        .show()
}

/**
 * ❌ Simple denied message
 */
fun showLocationDeniedDialog(activity: Activity) {
    AlertDialog.Builder(activity)
        .setTitle("Permission Denied")
        .setMessage(
            "Without location access, we can't show nearby resources. " +
                    "You can enable it later from Settings."
        )
        .setPositiveButton("OK", null)
        .show()
}

/**
 * 🚫 Permanently denied → open Settings
 */
fun showLocationPermanentlyDeniedDialog(activity: Activity) {
    AlertDialog.Builder(activity)
        .setTitle("Permission Permanently Denied")
        .setMessage(
            "You've permanently denied location permission. To enable it, open your App Settings and allow Location."
        )
        .setPositiveButton("Open Settings") { _, _ ->
            openAppSettings(activity)
        }
        .setNegativeButton("Cancel", null)
        .show()
}
