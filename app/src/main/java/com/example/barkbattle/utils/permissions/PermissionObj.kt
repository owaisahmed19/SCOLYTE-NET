package com.example.barkbattle.utils.permissions

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat


object PermissionObj {


    fun hasLocationPermission(context: Context): Boolean =
        hasPermissions(
            context,
            *LOCATION_PERMISSION
        )


    fun hasPermissions(context: Context, vararg permissions: String): Boolean {
        if (permissions.isNotEmpty()) {
            for (permission in permissions) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        permission
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return false
                }
            }
        }
        return true
    }
}