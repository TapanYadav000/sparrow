package com.opensociety.sparrow.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import android.widget.Toast
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PermissionHelper {

    // Request codes for different permissions
    const val REQUEST_CODE_INTERNET = 1001
    const val REQUEST_CODE_STORAGE = 1002
    const val REQUEST_CODE_CAMERA = 1003
    const val REQUEST_CODE_AUDIO = 1004
    const val REQUEST_CODE_NOTIFICATION = 1005
    const val REQUEST_CODE_BOOT = 1006

    // List of permissions to be checked
    private val permissions = listOf(
        Manifest.permission.INTERNET,
        Manifest.permission.ACCESS_NETWORK_STATE,
        Manifest.permission.ACCESS_WIFI_STATE,
        Manifest.permission.RECEIVE_BOOT_COMPLETED,
        Manifest.permission.WAKE_LOCK,
        Manifest.permission.VIBRATE,
        Manifest.permission.POST_NOTIFICATIONS,
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_AUDIO,
        Manifest.permission.CAMERA,
        Manifest.permission.MODIFY_AUDIO_SETTINGS,
        "com.google.android.c2dm.permission.RECEIVE", // FCM
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        "com.android.vending.BILLING" // Billing
    )

    @Provides
    fun providePermissionHelper(): PermissionHelper {
        return PermissionHelper
    }

    // Function to check if the storage permissions are granted
    fun hasStoragePermissions(activity: Activity): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
    }

    // Function to request storage permissions
    fun requestStoragePermission(activity: Activity) {
        if (!hasStoragePermissions(activity)) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                REQUEST_CODE_STORAGE
            )
        }
    }


    // Function to check and request necessary permissions
    fun checkAndRequestPermissions(activity: Activity) {
        val permissionsNeeded = permissions.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsNeeded.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                activity,
                permissionsNeeded.toTypedArray(),
                REQUEST_CODE_INTERNET
            )
        } else {
            Toast.makeText(activity, "All permissions granted!", Toast.LENGTH_SHORT).show()
        }
    }

    fun checkAndRequestPermissions(fragment: Fragment) {
        val permissionsNeeded = permissions.filter {
            ContextCompat.checkSelfPermission(
                fragment.requireContext(),
                it
            ) != PackageManager.PERMISSION_GRANTED
        }
        if (permissionsNeeded.isNotEmpty()) {
            fragment.requestPermissions(permissionsNeeded.toTypedArray(), REQUEST_CODE_STORAGE)
        } else {
            Toast.makeText(
                fragment.requireContext(),
                "All permissions granted!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Function to handle permission result
    fun onRequestPermissionsResult(requestCode: Int, grantResults: IntArray, activity: Activity) {
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(activity, "Permission granted!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(activity, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    fun onRequestPermissionsResult(requestCode: Int, grantResults: IntArray, fragment: Fragment) {
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(fragment.requireContext(), "Permission granted!", Toast.LENGTH_SHORT)
                .show()
        } else {
            Toast.makeText(fragment.requireContext(), "Permission denied", Toast.LENGTH_SHORT)
                .show()
        }
    }

    // Helper function to check if we should show a rationale for any permission
    fun shouldShowPermissionRationale(activity: Activity, permission: String): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    fun shouldShowPermissionRationale(fragment: Fragment, permission: String): Boolean {
        return fragment.shouldShowRequestPermissionRationale(permission)
    }
//    fun openAppSettings(context: Context) {
//        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
//            data = Uri.fromParts("package", context.packageName, null)
//        }
//        context.startActivity(intent)
//    }

}
