package com.phisher.facebook

import com.phisher.facebook.models.EngagementAction
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.time.LocalDateTime

class ActionExecutor(
    private val supabase: SupabaseClient,
    private val callback: (done: Int, failed: Int, total: Int) -> Unit
) {
    private val client = OkHttpClient()

    /**
     * Récupère les actions pending dont scheduled_at <= now,
     * les exécute, met à jour le statut.
     */
    fun executeDueActions() {
        supabase.getPendingActions(limit = 50) { actions ->
            if (actions == null || actions.isEmpty()) {
                callback(0, 0, 0)
                return@getPendingActions
            }

            val now = LocalDateTime.now()
            val dueActions = actions.filter { action ->
                try {
                    val scheduled = LocalDateTime.parse(action.scheduledAt)
                    scheduled.isBefore(now)
                } catch (e: Exception) {
                    true // si on ne peut pas parser, on exécute quand même
                }
            }

            if (dueActions.isEmpty()) {
                callback(0, 0, 0)
                return@getPendingActions
            }

            var done = 0
            var failed = 0
            var processed = 0
            val total = dueActions.size

            for (action in dueActions) {
                executeAction(action) { success ->
                    if (success) done++ else failed++
                    processed++
                    if (processed == total) {
                        callback(done, failed, total)
                    }
                }
            }
        }
    }

    private fun executeAction(action: EngagementAction, onDone: (Boolean) -> Unit) {
        try {
            when (action.actionType) {
                "like" -> executeLike(action, onDone)
                "comment" -> executeComment(action, onDone)
                "subscribe" -> executeSubscribe(action, onDone)
                else -> onDone(false)
            }
        } catch (e: Exception) {
            onDone(false)
        }
    }

    private fun executeLike(action: EngagementAction, onDone: (Boolean) -> Unit) {
        // Simule un like via l'API Facebook Graph
        // En production, il faudrait un vrai token par compte
        val url = "https://graph.facebook.com/v18.0/me/feed"
        val body = "message=${action.commentText ?: "Like"}"
            .toRequestBody("application/x-www-form-urlencoded".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("User-Agent", "EngagementBot/1.0")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                updateStatus(action, success)
                onDone(success)
            }
            override fun onFailure(call: Call, e: IOException) {
                updateStatus(action, false)
                onDone(false)
            }
        })
    }

    private fun executeComment(action: EngagementAction, onDone: (Boolean) -> Unit) {
        val url = "https://graph.facebook.com/v18.0/me/feed"
        val body = "message=${action.commentText ?: "Comment"}"
            .toRequestBody("application/x-www-form-urlencoded".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("User-Agent", "EngagementBot/1.0")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                updateStatus(action, success)
                onDone(success)
            }
            override fun onFailure(call: Call, e: IOException) {
                updateStatus(action, false)
                onDone(false)
            }
        })
    }

    private fun executeSubscribe(action: EngagementAction, onDone: (Boolean) -> Unit) {
        val url = "https://graph.facebook.com/v18.0/me/feed"
        val body = "message=Subscribe"
            .toRequestBody("application/x-www-form-urlencoded".toMediaType())

        val request = Request.Builder()
            .url(url)
            .post(body)
            .header("User-Agent", "EngagementBot/1.0")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val success = response.isSuccessful
                updateStatus(action, success)
                onDone(success)
            }
            override fun onFailure(call: Call, e: IOException) {
                updateStatus(action, false)
                onDone(false)
            }
        })
    }

    private fun updateStatus(action: EngagementAction, success: Boolean) {
        if (action.id != null) {
            val status = if (success) "done" else "failed"
            supabase.updateActionStatus(action.id, status) { }
        }
    }
}
