package com.example.sahm

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.ui.EditProfileController
import com.example.sahm.navigation.ScreenLayouts
import android.util.Base64
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sahm.ui.ProfilePhotos
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ProfilePhotoTest {
    private fun checkRows(view: View) {
        if (view !is ViewGroup) return
        for (index in 0 until view.childCount) {
            val child = view.getChildAt(index)
            if (child is Button && view is LinearLayout && view.orientation == LinearLayout.HORIZONTAL) {
                assertTrue("Button ${child.text}: bottom ${child.bottom}, row ${view.height}", child.bottom <= view.height)
                assertTrue("Button extends above its row", child.top >= 0)
            }
            checkRows(child)
        }
    }

    @Test
    fun resizesRotatesAndRejectsInvalidPhotos() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val intent = Intent(instrumentation.targetContext, MainActivity::class.java)
            .putExtra("screen", "signup").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(intent)
        val file = File(activity.cacheDir, "photo-preparation-test.jpg")
        try {
            val image = Bitmap.createBitmap(1600, 800, Bitmap.Config.ARGB_8888)
            image.eraseColor(android.graphics.Color.BLUE)
            file.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            ExifInterface(file.absolutePath).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, "6")
                saveAttributes()
            }
            val encoded = ProfilePhotos.prepare(activity, Uri.fromFile(file))
            assertFalse(encoded.contains("\n"))
            val bytes = Base64.decode(encoded, Base64.NO_WRAP)
            assertTrue(bytes.size <= 262144)
            val result = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            assertTrue(result.width in 1..512)
            assertEquals(result.width, result.height)
            instrumentation.runOnMainSync {
                val form = activity.layoutInflater.inflate(R.layout.screen_edit_profile, null)
                val database = SahmDatabaseHelper(activity)
                val controller = EditProfileController(activity, form, database, false)
                val state = Bundle().apply {
                    putBoolean("profile_loaded", true)
                    putString("pending_photo", "")
                    putString("profile_full_name", "Course Test")
                }
                controller.restoreState(state)
                controller.activityResult(410, android.app.Activity.RESULT_OK, Intent().setData(Uri.fromFile(file)))
                assertNotNull(form.findViewById<ImageView>(R.id.profile_photo).drawable)
                assertEquals("Course Test", form.findViewById<EditText>(R.id.name_input).text.toString())
                controller.activityResult(410, android.app.Activity.RESULT_CANCELED, null)
                assertNotNull(form.findViewById<ImageView>(R.id.profile_photo).drawable)
                controller.refresh()
                assertEquals("Course Test", form.findViewById<EditText>(R.id.name_input).text.toString())
                controller.destroy()
                val market = activity.layoutInflater.inflate(R.layout.screen_markets, null)
                val marketController = com.example.sahm.ui.MarketController(activity, market, database, "markets")
                marketController.bind()
                marketController.refresh()
                assertTrue(market.findViewById<View>(R.id.all_button).isSelected)
                assertTrue(market.findViewById<View>(R.id.gainers_button).isSelected)
                market.findViewById<View>(R.id.banks_button).performClick()
                assertTrue(market.findViewById<View>(R.id.banks_button).isSelected)
                assertFalse(market.findViewById<View>(R.id.all_button).isSelected)
                marketController.destroy()
                database.close()
                for (layout in ScreenLayouts.layouts.values) {
                    val screen = activity.layoutInflater.inflate(layout, null)
                    val width = (400 * activity.resources.displayMetrics.density).toInt()
                    screen.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
                    screen.layout(0, 0, screen.measuredWidth, screen.measuredHeight)
                    checkRows(screen)
                }
            }
            file.writeText("This is not an image")
            var rejected = false
            try {
                ProfilePhotos.prepare(activity, Uri.fromFile(file))
            } catch (error: IllegalArgumentException) {
                rejected = true
            }
            assertTrue(rejected)
        } finally {
            file.delete()
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
