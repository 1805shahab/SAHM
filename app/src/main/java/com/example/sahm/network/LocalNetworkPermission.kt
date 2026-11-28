package com.example.sahm.network

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

// Android 17 requires a runtime permission for the local XAMPP server.
// This uses the basic checkSelfPermission/requestPermissions approach.
object LocalNetworkPermission {
    const val PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
    const val REQUEST_CODE = 1001

    fun isGranted(context: Context): Boolean {
        return Build.VERSION.SDK_INT < 37 ||
            context.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED
    }

    fun request(activity: Activity) {
        if (Build.VERSION.SDK_INT >= 37 && !isGranted(activity)) {
            activity.requestPermissions(arrayOf(PERMISSION), REQUEST_CODE)
        }
    }
}
