package com.example.sahm.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SahmDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, DatabaseContract.DATABASE_NAME, null, DatabaseContract.DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE cached_stocks (symbol TEXT PRIMARY KEY, name TEXT, " +
            "sector TEXT, price REAL, change_percent REAL, is_shariah INTEGER, " +
            "price_source TEXT NOT NULL DEFAULT 'sample', price_as_of TEXT NOT NULL DEFAULT '', " +
            "price_fetched_at INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE cached_watchlist (user_id INTEGER, symbol TEXT, " +
            "PRIMARY KEY (user_id, symbol))")
        db.execSQL("CREATE TABLE thesis_drafts (user_id INTEGER PRIMARY KEY, payload TEXT)")
        db.execSQL("CREATE TABLE pending_trades (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "user_id INTEGER, client_id TEXT UNIQUE, payload TEXT, last_error TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE cached_stocks ADD COLUMN price_source TEXT NOT NULL DEFAULT 'sample'")
            db.execSQL("ALTER TABLE cached_stocks ADD COLUMN price_as_of TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE cached_stocks ADD COLUMN price_fetched_at INTEGER NOT NULL DEFAULT 0")
        }
        // Drafts, pending trades and watchlists are kept during this upgrade.
    }
}
