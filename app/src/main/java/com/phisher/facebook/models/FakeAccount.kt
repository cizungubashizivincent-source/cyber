package com.phisher.facebook.models

data class FakeAccount(
    val id: Long? = null,
    val name: String,
    val email: String,
    val password: String,
    val avatarUrl: String? = null,
    val language: String = "fr",
    val timezone: String = "Europe/Paris",
    val status: String = "pending",
    val createdAt: String? = null,
    val activatedAt: String? = null
)
