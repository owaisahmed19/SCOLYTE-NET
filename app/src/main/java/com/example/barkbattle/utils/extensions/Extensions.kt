package com.example.barkbattle.utils.extensions

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import com.example.barkbattle.R
import com.example.barkbattle.utils.commons.CLICK_DELAY
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import java.io.FileOutputStream
import java.util.Locale


fun MaterialToolbar.setScolytNetTitle() {
    val fullTitle = "S C O L Y T N E T"
    val spannableString = SpannableString(fullTitle)

    val darkGreenColor = ContextCompat.getColor(context, R.color.scolyt_dark_green)
    val goldColor = ContextCompat.getColor(context, R.color.scolyt_gold)

    // Make all text bold
    spannableString.setSpan(
        StyleSpan(Typeface.BOLD),
        0,
        fullTitle.length,
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
    )

    // Green part
    spannableString.setSpan(
        ForegroundColorSpan(darkGreenColor),
        0,
        11, // "S C O L Y"
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
    )

    // Gold part
    spannableString.setSpan(
        ForegroundColorSpan(goldColor),
        11,
        fullTitle.length, // "T N E T"
        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
    )

    title = spannableString
}

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun View.setVisibilityGone() {
    visibility = View.GONE
}

fun View.setVisibilityVisible() {
    visibility = View.VISIBLE
}

fun View.setVisibilityInVisible() {
    visibility = View.INVISIBLE
}


fun <T> MutableLiveData<T>.notifyObserver() {
    this.value = this.value
}


fun View.setClickListener(delay: Long = CLICK_DELAY, onClick: (View) -> Unit) {

    var isClickEnabled = true
    setOnClickListener {
        if (isClickEnabled) {
            isClickEnabled = false
            onClick(it)
            postDelayed({ isClickEnabled = true }, delay)
        }
    }
}

fun View.setViewBGColor(color: String) {
    setBackgroundColor(Color.parseColor(color))
}

fun Activity.setStatusBarColor(statusBarColorRes: Int = R.color.white) {
    val window = this.window
    window.statusBarColor = ContextCompat.getColor(this, statusBarColorRes)
    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
}

@SuppressLint("UnsanitizedFilenameFromContentProvider")
fun Uri.toFile(context: Context): File? {
    val contentResolver = context.contentResolver

    // Get file name from the URI
    var fileName: String? = null
    contentResolver.query(this, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            fileName = cursor.getString(nameIndex)
        }
    }

    // If file name is null, use a default
    if (fileName == null) {
        fileName = "temp_upload_${System.currentTimeMillis()}.jpg"
    }

    return try {
        // Create a temporary file in the app's cache directory
        val file = File(context.cacheDir, fileName)
        val inputStream = contentResolver.openInputStream(this)
        val outputStream = FileOutputStream(file)

        // Copy data from the URI to the temporary file
        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun Activity.setFragmentLocalization(languageCode: String) {
    val locale = Locale(languageCode)
    val resources = baseContext.resources
    val conf = resources.configuration
    conf.setLocale(locale)
    resources.updateConfiguration(conf, resources.displayMetrics)
}

fun Activity.setActivityLocalization(languageCode: String) {
    val locale = Locale(languageCode)
    val resources = baseContext.resources
    val conf = resources.configuration
    conf.setLocale(locale)
    resources.updateConfiguration(conf, resources.displayMetrics)
}

fun Fragment.activityContext(callback: (Activity) -> Unit) {
    activity?.takeIf { isAdded && !isDetached }?.activityIsAlive(callback)
}

fun Activity.activityIsAlive(callback: (Activity) -> Unit) {
    if (!isFinishing && !isDestroyed) callback(this)
}