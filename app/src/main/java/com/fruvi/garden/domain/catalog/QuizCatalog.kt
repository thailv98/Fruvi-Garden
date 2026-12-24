package com.fruvi.garden.domain.catalog

import androidx.annotation.StringRes
import com.fruvi.garden.R

/** Hand-written quiz questions; each has exactly one correct fruit answer. */
data class QuizQuestion(val id: String, @StringRes val textRes: Int, val answerFruitId: String)

object QuizCatalog {
    val all: List<QuizQuestion> = listOf(
        QuizQuestion("q1", R.string.quiz_q1, "strawberry"),
        QuizQuestion("q2", R.string.quiz_q2, "banana"),
        QuizQuestion("q3", R.string.quiz_q3, "pineapple"),
        QuizQuestion("q4", R.string.quiz_q4, "watermelon"),
        QuizQuestion("q5", R.string.quiz_q5, "lemon"),
        QuizQuestion("q6", R.string.quiz_q6, "grapes"),
        QuizQuestion("q7", R.string.quiz_q7, "coconut"),
        QuizQuestion("q8", R.string.quiz_q8, "kiwi"),
        QuizQuestion("q9", R.string.quiz_q9, "starfruit"),
        QuizQuestion("q10", R.string.quiz_q10, "dragonfruit"),
        QuizQuestion("q11", R.string.quiz_q11, "blueberry"),
        QuizQuestion("q12", R.string.quiz_q12, "cherry"),
        QuizQuestion("q13", R.string.quiz_q13, "peach"),
        QuizQuestion("q14", R.string.quiz_q14, "pear"),
        QuizQuestion("q15", R.string.quiz_q15, "avocado"),
        QuizQuestion("q16", R.string.quiz_q16, "pomegranate"),
        QuizQuestion("q17", R.string.quiz_q17, "lychee"),
        QuizQuestion("q18", R.string.quiz_q18, "orange"),
        QuizQuestion("q19", R.string.quiz_q19, "papaya"),
        QuizQuestion("q20", R.string.quiz_q20, "melon"),
        QuizQuestion("q21", R.string.quiz_q21, "fig"),
        QuizQuestion("q22", R.string.quiz_q22, "passionfruit"),
        QuizQuestion("q23", R.string.quiz_q23, "apple"),
        QuizQuestion("q24", R.string.quiz_q24, "grapefruit"),
        QuizQuestion("q25", R.string.quiz_q25, "apricot"),
        QuizQuestion("q26", R.string.quiz_q26, "plum"),
        QuizQuestion("q27", R.string.quiz_q27, "blackberry"),
        QuizQuestion("q28", R.string.quiz_q28, "raspberry"),
        QuizQuestion("q29", R.string.quiz_q29, "mango"),
        QuizQuestion("q30", R.string.quiz_q30, "guava"),
        QuizQuestion("q31", R.string.quiz_q31, "coconut"),
        QuizQuestion("q32", R.string.quiz_q32, "dragonfruit"),
    )
}
