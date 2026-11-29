package com.phisher.facebook.models

data class EngagementStats(
    val id: Long? = null,
    val date: String,
    val likesDone: Int = 0,
    val commentsDone: Int = 0,
    val subscribesDone: Int = 0,
    val failures: Int = 0
)
