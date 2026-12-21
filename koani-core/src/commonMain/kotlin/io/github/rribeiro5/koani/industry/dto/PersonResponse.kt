package io.github.rribeiro5.koani.industry.dto

import io.github.rribeiro5.koani.core.dto.PictureResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PersonResponse(
    @SerialName("id")
    val id: Int,
    @SerialName("first_name")
    val firstName: String? = null,
    @SerialName("last_name")
    val lastName: String? = null,
    @SerialName("alternative_names")
    val alternativeNames: List<String>? = null,
    @SerialName("num_favorites")
    val numFavorites: Int? = null,
    @SerialName("main_picture")
    val mainPicture: PictureResponse? = null,
    @SerialName("birthday")
    val birthday: String? = null,
    @SerialName("more")
    val more: String? = null,
)
