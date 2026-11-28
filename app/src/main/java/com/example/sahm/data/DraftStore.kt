package com.example.sahm.data

import android.content.ContentValues
import org.json.JSONObject

class DraftStore(private val helper: SahmDatabaseHelper) {
    fun save(userId: Int, draft: JSONObject) {
        val values = ContentValues()
        values.put("user_id", userId)
        values.put("payload", draft.toString())
        val db = helper.writableDatabase
        if (db.update(DatabaseContract.DRAFTS, values, "user_id = ?", arrayOf(userId.toString())) == 0) {
            db.insertOrThrow(DatabaseContract.DRAFTS, null, values)
        }
    }

    fun load(userId: Int): JSONObject? {
        val cursor = helper.readableDatabase.query(DatabaseContract.DRAFTS, arrayOf("payload"),
            "user_id = ?", arrayOf(userId.toString()), null, null, null)
        try {
            return if (cursor.moveToFirst()) JSONObject(cursor.getString(0)) else null
        } finally {
            cursor.close()
        }
    }

    fun delete(userId: Int) {
        helper.writableDatabase.delete(DatabaseContract.DRAFTS, "user_id = ?", arrayOf(userId.toString()))
    }
}
