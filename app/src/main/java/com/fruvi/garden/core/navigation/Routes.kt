package com.fruvi.garden.core.navigation

import com.fruvi.garden.domain.model.GameMode

/** String routes for Navigation Compose. */
object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val PLAY = "play"
    const val SMOOTHIE = "smoothie"
    const val GARDEN = "garden"
    const val COLLECTION = "collection"
    const val SETTINGS = "settings"

    const val GAME = "game/{mode}?level={level}"
    fun game(mode: GameMode, level: Int = 0) = "game/${mode.name}?level=$level"

    const val RESULTS = "results/{summary}"
    fun results(summary: String) = "results/$summary"

    const val CHALLENGES = "challenges"

    const val SMOOTHIE_SELECT = "smoothie/select"
    const val SMOOTHIE_BLEND = "smoothie/blend/{ingredients}"
    fun smoothieBlend(ids: List<String>) = "smoothie/blend/${ids.joinToString(",")}"
    const val SMOOTHIE_RESULT = "smoothie/result/{ingredients}/{session}"
    fun smoothieResult(ids: List<String>, session: String) = "smoothie/result/${ids.joinToString(",")}/$session"
    const val RECIPE_BOOK = "smoothie/recipes"

    const val PLANT_DETAILS = "garden/plot/{index}"
    fun plantDetails(index: Int) = "garden/plot/$index"
    const val GARDEN_SHOP = "garden/shop"

    const val PROFILE = "profile"
    const val ACHIEVEMENTS = "achievements"
    const val MISSIONS = "missions"

    const val ENCYCLOPEDIA = "encyclopedia"
    const val FRUIT_DETAIL = "encyclopedia/{fruitId}"
    fun fruitDetail(id: String) = "encyclopedia/$id"

    const val LEARNING = "learning"
    const val LEARNING_GAME = "learning/{game}/{difficulty}"
    fun learningGame(game: String, difficulty: String) = "learning/$game/$difficulty"
    const val LEARNING_RESULT = "learning/result/{game}/{difficulty}/{correct}/{total}/{session}"
    fun learningResult(game: String, difficulty: String, correct: Int, total: Int, session: String) =
        "learning/result/$game/$difficulty/$correct/$total/$session"

    const val TWO_PLAYER = "twoplayer"
    const val TWO_PLAYER_GAME = "twoplayer/game"

    const val MUSIC = "music"
    const val PARENT = "parent"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"

    val tabs = listOf(HOME, PLAY, SMOOTHIE, GARDEN, COLLECTION, SETTINGS)
}
