package com.example.sahm.data

import com.android.volley.Request
import com.example.sahm.network.ApiClient

class OutboxSync(private val api: ApiClient, private val store: TradeOutbox) {
    fun sync(userId: Int, finished: (String) -> Unit, failed: (String, Int) -> Unit) {
        val pending = store.load(userId)

        fun sendNext(index: Int) {
            if (index >= pending.size) {
                finished("${pending.size} pending trades synchronized.")
                return
            }
            val trade = pending[index]
            val parameters = mutableMapOf<String, String>()
            for (key in trade.payload.keys()) parameters[key] = trade.payload.get(key).toString()
            api.send(Request.Method.POST, "trades.php", parameters, {
                store.delete(trade.id, userId)
                sendNext(index + 1)
            }, { message, code ->
                store.markError(trade.id, userId, message)
                failed(message + " The remaining trades stay saved on this device.", code)
            })
        }

        sendNext(0)
    }
}
