package com.phisher.facebook

import com.phisher.facebook.models.FakeAccount
import kotlin.random.Random

object FakeAccountGenerator {

    private val FIRST_NAMES = listOf(
        "Lucas", "Hugo", "Nathan", "Enzo", "Louis", "Jules", "Gabriel", "Raphaël",
        "Arthur", "Paul", "Jules", "Théo", "Adam", "Sacha", "Noah", "Léo",
        "Clara", "Emma", "Léa", "Chloé", "Manon", "Camille", "Jade", "Inès",
        "Louise", "Sarah", "Nina", "Zoé", "Alice", "Juliette", "Margaux", "Lina",
        "Marius", "Louis", "Gabriel", "Jules", "Raphaël", "Arthur", "Paul", "Jules",
        "Hugo", "Nathan", "Enzo", "Louis", "Jules", "Gabriel", "Raphaël", "Arthur"
    )

    private val LAST_NAMES = listOf(
        "Martin", "Bernard", "Dubois", "Thomas", "Robert", "Richard", "Petit", "Durand",
        "Leroy", "Moreau", "Simon", "Laurent", "Lefebvre", "Michel", "Garcia", "David",
        "Bertrand", "Roux", "Vincent", "Fournier", "Morel", "Girard", "Andrieu", "Mercier",
        "Blanc", "Guérin", "Boyer", "Chevalier", "François", "Lambert", "Renard", "Nguyen",
        "Fleury", "Aubert", "Perrin", "Clément", "Morin", "Henry", "Roussel", "Masson",
        "Gauthier", "Colin", "Fontaine", "Chevallier", "Dupont", "Lemaire", "Lambert", "Faure"
    )

    private val TIMEZONES = listOf(
        "Europe/Paris", "Europe/London", "Europe/Berlin", "Europe/Madrid",
        "America/New_York", "America/Chicago", "America/Los_Angeles",
        "Asia/Tokyo", "Asia/Seoul", "Asia/Shanghai",
        "Australia/Sydney", "Africa/Cairo", "Africa/Lagos"
    )

    private val LANGUAGES = listOf("fr", "en", "es", "de", "pt", "it", "nl")

    // Prénoms féminins → portraits women, sinon men
    private val FEMALE_NAMES = setOf(
        "Clara", "Emma", "Léa", "Chloé", "Manon", "Camille", "Jade", "Inès",
        "Louise", "Sarah", "Nina", "Zoé", "Alice", "Juliette", "Margaux", "Lina"
    )

    private const val BATCH_SIZE = 100

    fun generate(count: Int): List<FakeAccount> {
        val accounts = mutableListOf<FakeAccount>()
        val usedEmails = mutableSetOf<String>()

        repeat(count) {
            val firstName = FIRST_NAMES.random()
            val lastName = LAST_NAMES.random()
            val name = "$firstName $lastName"

            // Email unique avec suffixe aléatoire
            var email: String
            do {
                val randomSuffix = Random.nextInt(1000, 99999)
                email = "$firstName.$lastName$randomSuffix@gmail.com".lowercase()
            } while (usedEmails.contains(email))
            usedEmails.add(email)

            val password = generatePassword()
            val timezone = TIMEZONES.random()
            val language = LANGUAGES.random()

            accounts.add(
                FakeAccount(
                    name = name,
                    email = email,
                    password = password,
                    avatarUrl = generateAvatarUrl(firstName),
                    timezone = timezone,
                    language = language,
                    status = "pending"
                )
            )
        }

        return accounts
    }

    fun generateInBatches(count: Int, onBatch: (batch: List<FakeAccount>, batchIndex: Int, totalBatches: Int) -> Unit) {
        val all = generate(count)
        val totalBatches = (count + BATCH_SIZE - 1) / BATCH_SIZE
        for (i in 0 until totalBatches) {
            val start = i * BATCH_SIZE
            val end = minOf(start + BATCH_SIZE, count)
            val batch = all.subList(start, end)
            onBatch(batch, i + 1, totalBatches)
        }
    }

    private fun generatePassword(): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%"
        return (1..12).map { chars.random() }.joinToString("")
    }

    // Photos réalistes gratuites (randomuser.me) — homme ou femme selon le prénom
    private fun generateAvatarUrl(firstName: String): String {
        val folder = if (firstName in FEMALE_NAMES) "women" else "men"
        val index = Random.nextInt(1, 100)
        return "https://randomuser.me/api/portraits/$folder/$index.jpg"
    }
}
