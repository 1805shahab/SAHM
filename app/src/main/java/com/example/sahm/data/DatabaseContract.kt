package com.example.sahm.data

// Table and column names are kept together, like MYDB in the SQLite lecture.
object DatabaseContract {
    const val DATABASE_NAME = "sahm_local.db"
    const val DATABASE_VERSION = 2
    const val STOCKS = "cached_stocks"
    const val WATCHLIST = "cached_watchlist"
    const val DRAFTS = "thesis_drafts"
    const val PENDING = "pending_trades"
    const val USER_ID = "user_id"
    const val SYMBOL = "symbol"
    const val PAYLOAD = "payload"
}
