package com.example.sahm.models

import org.json.JSONObject

data class PendingTrade(val id: Long, val payload: JSONObject, val error: String)
