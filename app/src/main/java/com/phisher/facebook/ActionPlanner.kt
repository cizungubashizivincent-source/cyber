package com.phisher.facebook

import com.phisher.facebook.models.EngagementAction
import com.phisher.facebook.models.FakeAccount
import java.time.LocalDateTime
import kotlin.random.Random

object ActionPlanner {

    private val COMMENTS = listOf(
        "Super post ! 👏",
        "Trop bien, j'adore !",
        "Merci pour le partage !",
        "C'est exactement ce qu'il me fallait",
        "Bravo pour ce contenu !",
        "Très inspirant, merci !",
        "J'aime beaucoup cette page",
        "Content d'être abonné !",
        "Excellent article, à suivre !",
        "Merci pour ces infos utiles",
        "Très bon contenu, j'adore",
        "C'est super, continuez comme ça !",
        "J'adore votre page, toujours aussi top",
        "Merci pour ce partage, très utile !",
        "Trop hâte de voir la suite !",
        "Excellent, vraiment bien fait",
        "J'aime beaucoup, merci !",
        "Très inspirant, continuez !",
        "Merci pour ce contenu de qualité",
        "C'est super, j'adore cette page",
        "Bravo, très bon post !",
        "Merci pour le partage, très utile",
        "J'aime beaucoup, à suivre !",
        "Très bon article, merci !",
        "Excellent contenu, j'adore",
        "Merci pour ces infos, très utile",
        "C'est super, continuez comme ça",
        "J'adore votre page, toujours top",
        "Merci pour ce partage, très bon",
        "Trop bien, j'adore !",
        "Excellent, vraiment inspirant",
        "Merci pour ce contenu, très utile",
        "J'aime beaucoup, bravo !",
        "Très bon post, merci !",
        "C'est super, j'adore cette page",
        "Bravo pour ce contenu, très bien",
        "Merci pour le partage, très utile",
        "J'adore, continuez comme ça !",
        "Excellent article, à suivre !",
        "Très inspirant, merci beaucoup",
        "Merci pour ce contenu de qualité",
        "C'est super, j'adore !",
        "Bravo, très bon post !",
        "Merci pour ces infos, très utile",
        "J'aime beaucoup, bravo !",
        "Très bon article, merci !",
        "Excellent contenu, j'adore",
        "Merci pour ce partage, très bon",
        "C'est super, continuez comme ça",
        "J'adore votre page, toujours top",
        "Merci pour ce contenu, très utile",
        "Trop bien, j'adore !",
        "Excellent, vraiment inspirant",
        "Merci pour ce contenu, très utile",
        "J'aime beaucoup, bravo !",
        "Très bon post, merci !",
        "C'est super, j'adore cette page",
        "Bravo pour ce contenu, très bien",
        "Merci pour le partage, très utile",
        "J'adore, continuez comme ça !",
        "Excellent article, à suivre !",
        "Très inspirant, merci beaucoup",
        "Merci pour ce contenu de qualité",
        "C'est super, j'adore !",
        "Bravo, très bon post !",
        "Merci pour ces infos, très utile",
        "J'aime beaucoup, bravo !",
        "Très bon article, merci !",
        "Excellent contenu, j'adore",
        "Merci pour ce partage, très bon",
        "C'est super, continuez comme ça",
        "J'adore votre page, toujours top",
        "Merci pour ce contenu, très utile",
        "Trop bien, j'adore !",
        "Excellent, vraiment inspirant",
        "Merci pour ce contenu, très utile",
        "J'aime beaucoup, bravo !",
        "Très bon post, merci !",
        "C'est super, j'adore cette page",
        "Bravo pour ce contenu, très bien",
        "Merci pour le partage, très utile",
        "J'adore, continuez comme ça !",
        "Excellent article, à suivre !",
        "Très inspirant, merci beaucoup",
        "Merci pour ce contenu de qualité",
        "C'est super, j'adore !",
        "Bravo, très bon post !"
    )

    // Planifie 1 like + 1 commentaire + 1 abonnement par compte,
    // sur 7 jours, heures aléatoires (anti-détection)
    fun planActions(accounts: List<FakeAccount>, targetUrl: String): List<EngagementAction> {
        val actions = mutableListOf<EngagementAction>()
        val now = LocalDateTime.now()

        for (account in accounts) {
            // 1 like — heure aléatoire dans les 7 prochains jours
            val likeTime = now.plusDays(Random.nextInt(0, 7).toLong())
                .plusHours(Random.nextInt(6, 23).toLong())
                .plusMinutes(Random.nextInt(0, 60).toLong())
            actions.add(
                EngagementAction(
                    accountId = account.id ?: 0L,
                    actionType = "like",
                    targetUrl = targetUrl,
                    scheduledAt = likeTime.toString()
                )
            )

            // 1 commentaire — heure aléatoire différente
            val commentTime = now.plusDays(Random.nextInt(0, 7).toLong())
                .plusHours(Random.nextInt(6, 23).toLong())
                .plusMinutes(Random.nextInt(0, 60).toLong())
            val comment = COMMENTS.random()
            actions.add(
                EngagementAction(
                    accountId = account.id ?: 0L,
                    actionType = "comment",
                    targetUrl = targetUrl,
                    commentText = comment,
                    scheduledAt = commentTime.toString()
                )
            )

            // 1 abonnement — heure aléatoire différente
            val subscribeTime = now.plusDays(Random.nextInt(0, 7).toLong())
                .plusHours(Random.nextInt(6, 23).toLong())
                .plusMinutes(Random.nextInt(0, 60).toLong())
            actions.add(
                EngagementAction(
                    accountId = account.id ?: 0L,
                    actionType = "subscribe",
                    targetUrl = targetUrl,
                    scheduledAt = subscribeTime.toString()
                )
            )
        }

        // Mélanger pour que ce soit aléatoire
        return actions.shuffled()
    }
}
