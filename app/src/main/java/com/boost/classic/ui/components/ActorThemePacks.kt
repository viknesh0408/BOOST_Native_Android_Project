package com.boost.classic.ui.components

data class ActorThemePack(
    val id: String,
    val titleEn: String,
    val titleTa: String,
    val icon: String,
    val actors: List<String>
)

object ActorThemePacks {
    val packs: List<ActorThemePack> = listOf(
        ActorThemePack(
            id = "kollywood",
            titleEn = "Kollywood",
            titleTa = "கோலிவுட்",
            icon = "🎬",
            actors = listOf(
                "Ajith", "Vijay", "Rajinikanth", "Kamal",
                "Suriya", "Vikram", "Dhanush", "Karthi",
                "Vijay Sethupathi", "Sivakarthikeyan"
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
        )
    )
}
