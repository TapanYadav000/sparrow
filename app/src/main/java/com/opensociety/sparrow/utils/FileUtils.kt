package com.opensociety.sparrow.utils

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import com.opensociety.sparrow.LoginActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.communitypost.CommunityPost
import java.io.File


object FileUtils {

    val name: String?
        get() {
            TODO()
        }

    fun getPath(context: Context, uri: Uri): String? {
        var cursor: Cursor? = null
        return try {
            val projection = arrayOf(MediaStore.Images.Media.DATA)
            cursor = context.contentResolver.query(uri, projection, null, null, null)
            val columnIndex = cursor!!.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            cursor.moveToFirst()
            cursor.getString(columnIndex)
        } finally {
            cursor?.close()
        }
    }

    fun getFile(context: Context, uri: Uri): File {
        val path = getPath(context, uri)
        return File(path!!)
    }

    fun copyUriToFile(context: Context, uri: Uri, destinationFile: File): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                destinationFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            true
        } catch (e: Exception) {
            Log.e("FileUtils", "Failed to copy URI to file: ${e.message}", e)
            false
        }
    }
    fun showGuestRegisterDialog(context: Context) {
        val dialog = AlertDialog.Builder(context)
            .setTitle("Registration Required")
            .setMessage("You need to register to use this feature.")
            .setCancelable(false)
            .setPositiveButton("Register Now") { dialogInterface, _ ->
                val intent = Intent(context, LoginActivity::class.java)
                context.startActivity(intent)
                dialogInterface.dismiss()
            }
            .setNegativeButton("Cancel") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(ContextCompat.getColor(context, R.color.sparrow))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(ContextCompat.getColor(context, R.color.black))
        }

        dialog.show()
    }




}