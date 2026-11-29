package com.phisher.facebook

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.phisher.facebook.models.EngagementAction
import com.phisher.facebook.models.EngagementStats
import com.phisher.facebook.models.FakeAccount
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class SupabaseClient(
    private val baseUrl: String,
    private val anonKey: String
) {
    private val client = OkHttpClient()
    private val gson = Gson()

    // ── Fake Accounts ──────────────────────────────────────────

    fun insertAccounts(accounts: List<FakeAccount>, callback: (success: Boolean, error: String?) -> Unit) {
        val url = "$baseUrl/rest/v1/fake_accounts"
        val json = gson.toJson(accounts)
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=minimal")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                callback(response.isSuccessful, if (!response.isSuccessful) response.message else null)
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(false, e.message)
            }
        })
    }

    fun getAccountsByStatus(status: String, callback: (accounts: List<FakeAccount>?) -> Unit) {
        val url = "$baseUrl/rest/v1/fake_accounts?status=eq.$status&select=*"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val type = object : TypeToken<List<FakeAccount>>() {}.type
                    callback(gson.fromJson(response.body?.string(), type))
                } else {
                    callback(null)
                }
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }
        })
    }

    fun updateAccountStatus(accountId: Long, status: String, callback: (success: Boolean) -> Unit) {
        val url = "$baseUrl/rest/v1/fake_accounts?id=eq.$accountId"
        val json = gson.toJson(mapOf("status" to status))
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .method("PATCH", body)
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=minimal")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                callback(response.isSuccessful)
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(false)
            }
        })
    }

    fun countAccounts(callback: (count: Int) -> Unit) {
        val url = "$baseUrl/rest/v1/fake_accounts?select=id"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Prefer", "count=exact")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val countHeader = response.header("content-range")
                callback(parseCountFromHeader(countHeader))
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(0)
            }
        })
    }

    // ── Engagement Actions ─────────────────────────────────────

    fun insertActions(actions: List<EngagementAction>, callback: (success: Boolean, error: String?) -> Unit) {
        val url = "$baseUrl/rest/v1/engagement_actions"
        val json = gson.toJson(actions)
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=minimal")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                callback(response.isSuccessful, if (!response.isSuccessful) response.message else null)
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(false, e.message)
            }
        })
    }

    fun getPendingActions(limit: Int = 50, callback: (actions: List<EngagementAction>?) -> Unit) {
        val url = "$baseUrl/rest/v1/engagement_actions?status=eq.pending&select=*&order=scheduled_at.asc&limit=$limit"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val type = object : TypeToken<List<EngagementAction>>() {}.type
                    callback(gson.fromJson(response.body?.string(), type))
                } else {
                    callback(null)
                }
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }
        })
    }

    fun updateActionStatus(actionId: Long, status: String, callback: (success: Boolean) -> Unit) {
        val url = "$baseUrl/rest/v1/engagement_actions?id=eq.$actionId"
        val now = java.time.LocalDateTime.now().toString()
        val json = gson.toJson(mapOf(
            "status" to status,
            "executed_at" to now
        ))
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .method("PATCH", body)
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=minimal")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                callback(response.isSuccessful)
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(false)
            }
        })
    }

    fun countPendingActions(callback: (count: Int) -> Unit) {
        val url = "$baseUrl/rest/v1/engagement_actions?select=id&status=eq.pending"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Prefer", "count=exact")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val countHeader = response.header("content-range")
                callback(parseCountFromHeader(countHeader))
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(0)
            }
        })
    }

    // ── Engagement Stats ───────────────────────────────────────

    fun getTodayStats(callback: (stats: EngagementStats?) -> Unit) {
        val today = java.time.LocalDate.now().toString()
        val url = "$baseUrl/rest/v1/engagement_stats?date=eq.$today&select=*"
        val request = Request.Builder()
            .url(url)
            .get()
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (body != null && body.startsWith("[")) {
                        val type = object : TypeToken<List<EngagementStats>>() {}.type
                        val list: List<EngagementStats>? = gson.fromJson(body, type)
                        callback(list?.firstOrNull())
                    } else {
                        callback(null)
                    }
                } else {
                    callback(null)
                }
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(null)
            }
        })
    }

    fun upsertTodayStats(likes: Int, comments: Int, subscribes: Int, failures: Int, callback: (success: Boolean) -> Unit) {
        val today = java.time.LocalDate.now().toString()
        val url = "$baseUrl/rest/v1/engagement_stats"
        val json = gson.toJson(mapOf(
            "date" to today,
            "likes_done" to likes,
            "comments_done" to comments,
            "subscribes_done" to subscribes,
            "failures" to failures
        ))
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .method("POST", body)
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $anonKey")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=minimal,resolution=merge-duplicates")
            .header("On-Conflict", "date")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                callback(response.isSuccessful)
            }
            override fun onFailure(call: Call, e: IOException) {
                callback(false)
            }
        })
    }

    // ── Utils ──────────────────────────────────────────────────

    private fun parseCountFromHeader(header: String?): Int {
        return try {
            // Format: "0-99/1000"
            val parts = header?.split("/")
            parts?.lastOrNull()?.substringBeforeLast(")")?.toIntOrNull() ?: 0
        } catch (e: Exception) {
            0
        }
    }
}
