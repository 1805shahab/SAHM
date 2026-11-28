package com.example.sahm.data

import android.content.ContentValues
import com.example.sahm.models.Stock
import org.json.JSONArray

class StockCache(private val helper: SahmDatabaseHelper) {
    fun save(items: JSONArray) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            for (index in 0 until items.length()) {
                val stock = Stock.fromJson(items.getJSONObject(index))
                val values = ContentValues()
                values.put("symbol", stock.symbol)
                values.put("name", stock.name)
                values.put("sector", stock.sector)
                values.put("price", stock.price)
                values.put("change_percent", stock.changePercent)
                values.put("is_shariah", stock.shariah)
                    values.put("price_source", stock.priceSource)
                    values.put("price_as_of", stock.priceAsOf)
                    values.put("price_fetched_at", stock.priceFetchedAt)
                val updated = db.update(DatabaseContract.STOCKS, values, "symbol = ?", arrayOf(stock.symbol))
                if (updated == 0) {
                    db.insertOrThrow(DatabaseContract.STOCKS, null, values)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun load(query: String = ""): JSONArray {
        val items = JSONArray()
        val cursor = helper.readableDatabase.query(DatabaseContract.STOCKS, null,
            "symbol LIKE ? OR name LIKE ?", arrayOf("%$query%", "%$query%"), null, null, "symbol ASC")
        try {
            while (cursor.moveToNext()) {
                items.put(Stock(
                    cursor.getString(cursor.getColumnIndexOrThrow("symbol")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("sector")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                    cursor.getDouble(cursor.getColumnIndexOrThrow("change_percent")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("is_shariah")),
                    cursor.getString(cursor.getColumnIndexOrThrow("price_source")),
                    cursor.getString(cursor.getColumnIndexOrThrow("price_as_of")),
                    cursor.getLong(cursor.getColumnIndexOrThrow("price_fetched_at"))
                ).toJson())
            }
        } finally {
            cursor.close()
        }
        return items
    }

    fun saveWatchlist(userId: Int, items: JSONArray) {
        save(items)
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(DatabaseContract.WATCHLIST, "user_id = ?", arrayOf(userId.toString()))
            for (index in 0 until items.length()) {
                val values = ContentValues()
                values.put("user_id", userId)
                values.put("symbol", items.getJSONObject(index).getString("symbol"))
                db.insertOrThrow(DatabaseContract.WATCHLIST, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadWatchlist(userId: Int): JSONArray {
        val symbols = ArrayList<String>()
        val cursor = helper.readableDatabase.query(DatabaseContract.WATCHLIST, arrayOf("symbol"),
            "user_id = ?", arrayOf(userId.toString()), null, null, "symbol ASC")
        try {
            while (cursor.moveToNext()) {
                symbols.add(cursor.getString(0))
            }
        } finally {
            cursor.close()
        }
        val items = JSONArray()
        val stocks = load()
        for (index in 0 until stocks.length()) {
            val stock = stocks.getJSONObject(index)
            if (symbols.contains(stock.getString("symbol"))) {
                items.put(stock)
            }
        }
        return items
    }
}
