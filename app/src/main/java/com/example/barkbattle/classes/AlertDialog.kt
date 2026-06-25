package com.example.barkbattle.classes

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager

class AlertDialog {
    companion object {
        private var noteAlartDialogInstance: AlertDialog? = null
        var dialog: Dialog? = null

        fun getInstance(): AlertDialog? {
            Log.d("getInstance___", "getInstance: ")
            return if (noteAlartDialogInstance != null) noteAlartDialogInstance else {
                noteAlartDialogInstance = AlertDialog()
                noteAlartDialogInstance
            }
        }
    }

    fun setContentView(
        view: View?,
        isCancelable: Boolean,
        activity: Activity,
        widthf: Float=0.9f
    ): AlertDialog? {

        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(view!!)
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.setCancelable(isCancelable)
        val displayMetrics = DisplayMetrics()
        activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
        val width = displayMetrics.widthPixels
        dialog?.window?.setLayout(
            (width * widthf).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return noteAlartDialogInstance
    }

    fun showDialog() {
        Log.d("showDialog____", "showDialog:calle ")
        dialog?.let {
            if (!it.isShowing) dialog?.show()
        }
    }


    fun dismissDialog(activity: Activity) {
        dialog?.let {
            if (!activity.isFinishing && it.isShowing) {
                it.dismiss()
            }
        }
    }
}