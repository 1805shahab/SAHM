package com.example.sahm.navigation

import android.app.Activity
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import com.example.sahm.MainActivity

class ScreenNavigator(private val activity: Activity) {
    fun open(screen: String, symbol: String = "", itemId: Int = 0, clearHistory: Boolean = false) {
        val intent = Intent(activity, MainActivity::class.java)
        intent.putExtra("screen", screen)
        intent.putExtra("symbol", symbol)
        intent.putExtra("item_id", itemId)
        if (clearHistory) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        activity.startActivity(intent)
    }

    fun wire(view: View) {
        val destination = view.tag as? String
        if (destination != null) {
            view.setOnClickListener {
                if (destination == "back") {
                    activity.finish()
                } else {
                    open(destination)
                }
            }
        }
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                wire(view.getChildAt(index))
            }
        }
    }
}
