package com.example.sahm.ui

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.example.sahm.R
import com.example.sahm.network.ApiClient
import java.io.ByteArrayOutputStream

object ProfilePhotos {
    fun prepare(activity: Activity, uri: Uri): String {
        val resolver = activity.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Choose a valid image." }
        val options = BitmapFactory.Options().apply { inSampleSize = 1 }
        while (bounds.outWidth / options.inSampleSize > 1024 || bounds.outHeight / options.inSampleSize > 1024) {
            options.inSampleSize *= 2
        }
        var bitmap = resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalArgumentException("This photo could not be opened.")
        val orientation = resolver.openInputStream(uri).use {
            if (it == null) 1 else ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
        }
        val matrix = Matrix()
        when (orientation) {
            2 -> matrix.setScale(-1f, 1f)
            3 -> matrix.setRotate(180f)
            4 -> matrix.setScale(1f, -1f)
            5 -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            6 -> matrix.setRotate(90f)
            7 -> { matrix.setRotate(270f); matrix.postScale(-1f, 1f) }
            8 -> matrix.setRotate(270f)
        }
        bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        val side = minOf(bitmap.width, bitmap.height)
        val square = Bitmap.createBitmap(bitmap, (bitmap.width - side) / 2, (bitmap.height - side) / 2, side, side)
        val resized = Bitmap.createScaledBitmap(square, minOf(side, 512), minOf(side, 512), true)
        val output = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 80, output)
        require(output.size() <= 262144) { "Choose a smaller photo." }
        return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    }

    fun show(view: View, encoded: String, name: String = "") {
        val image = view.findViewById<ImageView>(R.id.profile_photo) ?: return
        val initials = view.findViewById<TextView>(R.id.photo_initials)
        if (name.isNotBlank()) {
            initials?.text = name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1) }.uppercase()
        }
        val bytes = if (encoded.isEmpty()) null else Base64.decode(encoded, Base64.DEFAULT)
        val bitmap = if (bytes == null) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        image.setImageBitmap(bitmap)
        image.visibility = if (bitmap == null) View.INVISIBLE else View.VISIBLE
        initials?.visibility = if (bitmap == null) View.VISIBLE else View.INVISIBLE
    }

    fun load(api: ApiClient, view: View, userId: Int, name: String) {
        show(view, "", name)
        api.get("profile_photo.php", mapOf("id" to userId.toString()), { response ->
            show(view, response.getJSONObject("data").optString("image_base64"), name)
        }, { _, _ -> /* Initials remain visible when offline. */ })
    }
}
