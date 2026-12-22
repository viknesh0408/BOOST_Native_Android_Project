package com.boost.classic.ui.components

import android.content.Context

data class ActorThemePack(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val icon: String,
    val actors: List<String>
)

data class LobbyPackOption(
    val key: String,
    val iconId: String,
    val titleEn: String,
    val titleTa: String,
    val actors: List<String>,
    val isCustom: Boolean = false,
    val customId: String? = null
)

object ActorThemePacks {
    val packs: List<ActorThemePack> = listOf(
        ActorThemePack(
            id = "kollywood",
            titleEn = "Actors",
            titleTa = "நடிகர்கள்",
            icon = "🎬",
            actors = listOf(
                "Ajith", "Vijay", "Rajinikanth", "Kamal",
                "Suriya", "Vikram", "Dhanush", "Karthi",
                "Vijay Sethupathi", "Sivakarthikeyan"
            )
        ),
        ActorThemePack(
            id = "actress",
            titleEn = "Actress",
            titleTa = "நடிகைகள்",
            icon = "💃",
            actors = listOf(
                "Nayanthara", "Trisha", "Samantha", "Sai Pallavi",
                "Keerthy Suresh", "Jyothika", "Tamannaah", "Shruti Haasan",
                "Anushka", "Kajal"
            )
        ),
        ActorThemePack(
            id = "cricket",
            titleEn = "Cricket",
            titleTa = "கிரிக்கெட்",
            icon = "🏏",
            actors = listOf(
                "Dhoni", "Kohli", "Sachin", "Rohit",
                "Jadeja", "Bumrah", "Dravid", "Raina",
                "Ashwin", "Sehwag"
            )
        ),
        ActorThemePack(
            id = "cartoons",
            titleEn = "Cartoons",
            titleTa = "கார்ட்டூன்",
            icon = "🧸",
            actors = listOf(
                "Doraemon", "Shinchan", "Chhota Bheem", "Ben 10",
                "Pikachu", "Tom", "Jerry", "Naruto",
                "Goku", "Mickey"
            )
        ),
        ActorThemePack(
            id = "fruits",
            titleEn = "Fruits",
            titleTa = "பழங்கள்",
            icon = "🍎",
            actors = listOf(
                "Apple", "Mango", "Banana", "Orange",
                "Grapes", "Pineapple", "Watermelon", "Strawberry",
                "Papaya", "Guava"
            )
        )
    )

    fun getOrderedLobbyPacks(context: Context): List<LobbyPackOption> {
        val custom = PlayerStatsPrefs.getCustomSlipPacks(context).map { saved ->
            LobbyPackOption(
                key = "saved_${saved.id}",
                iconId = "saved",
                titleEn = saved.name,
                titleTa = saved.name,
                actors = saved.actors,
                isCustom = true,
                customId = saved.id
            )
        }
        val builtIn = packs.map { pack ->
            LobbyPackOption(
                key = pack.id,
                iconId = pack.id,
                titleEn = pack.titleEn,
                titleTa = pack.titleTa,
                actors = pack.actors,
                isCustom = false
            )
        }
        val allByKey = (custom + builtIn).associateBy { it.key }
        val savedOrder = PlayerStatsPrefs.getCardPackOrder(context)
        val ordered = mutableListOf<LobbyPackOption>()
        savedOrder.forEach { key ->
            allByKey[key]?.let { ordered.add(it) }
        }
        // Append any newly added custom or built-in packs not yet in savedOrder
        (custom + builtIn).forEach { opt ->
            if (ordered.none { it.key == opt.key }) {
                ordered.add(opt)
            }
        }
        return ordered
    }
}
