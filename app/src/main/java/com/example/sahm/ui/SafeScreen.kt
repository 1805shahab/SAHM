package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.example.sahm.R
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

// Modern Android draws behind system bars. Keep all controls inside the safe area.
object SafeScreen {
    fun apply(activity: Activity, root: View) {
        val navigation = root.findViewById<View>(R.id.bottom_navigation)
        val hasNavigation = navigation?.visibility == View.VISIBLE
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            if (hasNavigation) {
                navigation?.visibility = if (keyboard.bottom > bars.bottom) View.GONE else View.VISIBLE
            }
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }
}
