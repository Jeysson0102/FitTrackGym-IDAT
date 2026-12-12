package com.jeyssonperez.fittrackgym.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WgerExerciseListDto(
    @SerializedName("results") val results: List<WgerExerciseInfoDto> = emptyList()
)

data class WgerExerciseInfoDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("category") val category: WgerCategoryDto? = null,
    @SerializedName("translations") val translations: List<WgerTranslationDto> = emptyList()
)

data class WgerCategoryDto(
    @SerializedName("name") val name: String? = null
)

data class WgerTranslationDto(
    @SerializedName("language") val language: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null
)
