package com.phisher.facebook.models

data class EngagementAction(
    val id: Long? = null,
    val accountId: Long,
    val actionType: String,   // like | comment | subscribe
    val targetUrl: String? = null,
    val commentText: String? = null,
    val scheduledAt: String? = null,
    val status: String = "pending",
    val executedAt: String? = null
)
