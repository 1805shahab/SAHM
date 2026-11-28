package com.example.sahm.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import com.android.volley.Request
import com.example.sahm.R
import com.example.sahm.data.SahmDatabaseHelper

class EditProfileController(activity: Activity, view: View, database: SahmDatabaseHelper,
    private val setup: Boolean) : ScreenController(activity, view, database) {

    private var loaded = false
    private var pendingPhoto: String? = null
    private var busy = false
    private val fields = mapOf(R.id.name_input to "full_name", R.id.handle_input to "handle",
        R.id.bio_input to "bio", R.id.city_input to "city", R.id.style_input to "investing_style")

    override fun bind() {
        click(R.id.submit_button) { save() }
        click(R.id.photo_button) {
            if (!busy && loaded) {
                val picker = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "image/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                activity.startActivityForResult(Intent.createChooser(picker, "Choose profile photo"), 410)
            }
        }
        click(R.id.remove_photo_button) {
            if (!busy && loaded) {
                pendingPhoto = ""
                ProfilePhotos.show(view, "", UiTools.input(view, R.id.name_input))
                status("Photo will be removed when you save.")
            }
        }
    }

    override fun refresh() {
        if (loaded) return
        api.get("profile.php", success = { response ->
            val user = response.getJSONObject("data").getJSONObject("user")
            for ((id, key) in fields) {
                view.findViewById<EditText>(id).setText(user.optString(key))
            }
            loaded = true
            ProfilePhotos.load(api, view, session.userId(), user.getString("full_name"))
            status("Your photo and changes are saved when you tap Save profile.")
        }, failure = ::showError)
    }

    override fun activityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != 410 || resultCode != Activity.RESULT_OK) return
        val uri = data?.data ?: return
        try {
            pendingPhoto = ProfilePhotos.prepare(activity, uri)
            ProfilePhotos.show(view, pendingPhoto!!, UiTools.input(view, R.id.name_input))
            status("Photo selected. Save profile to upload it.")
        } catch (error: Exception) {
            status(error.message ?: "Choose another photo.")
        }
    }

    override fun saveState(state: Bundle) {
        state.putBoolean("profile_loaded", loaded)
        state.putString("pending_photo", pendingPhoto)
        for ((id, key) in fields) state.putString("profile_$key", UiTools.input(view, id))
    }

    override fun restoreState(state: Bundle?) {
        if (state == null || !state.getBoolean("profile_loaded")) return
        loaded = true
        pendingPhoto = state.getString("pending_photo")
        for ((id, key) in fields) view.findViewById<EditText>(id).setText(state.getString("profile_$key", ""))
        if (pendingPhoto != null) ProfilePhotos.show(view, pendingPhoto!!, UiTools.input(view, R.id.name_input))
        else ProfilePhotos.load(api, view, session.userId(), UiTools.input(view, R.id.name_input))
    }

    private fun finished() {
        navigation.open(if (setup) "home" else "profile", clearHistory = setup)
        activity.finish()
    }

    private fun failed(message: String, code: Int) {
        busy = false
        view.findViewById<View>(R.id.submit_button).isEnabled = true
        showError(message, code)
    }

    private fun save() {
        if (busy) return
        if (!loaded) { status("Wait for your profile to load, then save."); return }
        val values = mapOf(
            "full_name" to UiTools.input(view, R.id.name_input),
            "handle" to UiTools.input(view, R.id.handle_input),
            "bio" to UiTools.input(view, R.id.bio_input),
            "city" to UiTools.input(view, R.id.city_input),
            "investing_style" to UiTools.input(view, R.id.style_input)
        )
        busy = true
        view.findViewById<View>(R.id.submit_button).isEnabled = false
        status("Saving profile…")
        api.send(Request.Method.PUT, "profile.php", values, { response ->
            session.updateName(response.getJSONObject("data").getJSONObject("user").getString("full_name"))
            val photo = pendingPhoto
            if (photo == null) finished()
            else api.send(if (photo.isEmpty()) Request.Method.DELETE else Request.Method.POST,
                "profile_photo.php", if (photo.isEmpty()) emptyMap() else mapOf("image_base64" to photo),
                { finished() }, { message, code -> failed("Profile details saved. Photo: $message", code) })
        }, ::failed)
    }
}
