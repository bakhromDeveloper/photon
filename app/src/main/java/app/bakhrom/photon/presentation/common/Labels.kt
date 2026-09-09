package app.bakhrom.photon.presentation.common

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.presentation.strings.AppStrings

fun Difficulty.label(strings: AppStrings): String = when (this) {
    Difficulty.EASY -> strings.easy
    Difficulty.MEDIUM -> strings.medium
    Difficulty.HARD -> strings.hard
}

fun ThemeId.label(strings: AppStrings): String = when (this) {
    ThemeId.MIDNIGHT -> strings.themeMidnight
    ThemeId.OBSIDIAN -> strings.themeObsidian
    ThemeId.DEEP_SEA -> strings.themeDeepSea
    ThemeId.PLUM -> strings.themePlum
    ThemeId.EMBER -> strings.themeEmber
}

fun FeedbackTopic.label(strings: AppStrings): String = when (this) {
    FeedbackTopic.SUGGESTION -> strings.topicSuggestion
    FeedbackTopic.PROBLEM -> strings.topicProblem
    FeedbackTopic.OTHER -> strings.topicOther
}
