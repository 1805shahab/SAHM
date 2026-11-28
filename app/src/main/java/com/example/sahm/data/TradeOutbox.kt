package com.example.sahm.data

import android.content.ContentValues
import com.example.sahm.models.PendingTrade
import org.json.JSONObject

class TradeOutbox(private val helper: SahmDatabaseHelper) {
    fun insert(userId: Int, payload: JSONObject): Long {
        val values = ContentValues()
        values.put("user_id", userId)
        values.put("client_id", payload.getString("client_id"))
        values.put("payload", payload.toString())
        values.put("last_error", "")
        return helper.writableDatabase.insertOrThrow(DatabaseContract.PENDING, null, values)
    }

    fun load(userId: Int): List<PendingTrade> {
        val items = ArrayList<PendingTrade>()
        val cursor = helper.readableDatabase.query(DatabaseContract.PENDING, null,
            "user_id = ?", arrayOf(userId.toString()), null, null, "id ASC")
        try {
            while (cursor.moveToNext()) {
                items.add(PendingTrade(cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    JSONObject(cursor.getString(cursor.getColumnIndexOrThrow("payload"))),
                    cursor.getString(cursor.getColumnIndexOrThrow("last_error"))))
            }
        } finally {
            cursor.close()
        }
        return items
    }

    fun markError(id: Long, userId: Int, error: String) {
        val values = ContentValues()
        values.put("last_error", error)
        helper.writableDatabase.update(DatabaseContract.PENDING, values,
            "id = ? AND user_id = ?", arrayOf(id.toString(), userId.toString()))
    }

    fun delete(id: Long, userId: Int) {
        helper.writableDatabase.delete(DatabaseContract.PENDING,
            "id = ? AND user_id = ?", arrayOf(id.toString(), userId.toString()))
    }
}
