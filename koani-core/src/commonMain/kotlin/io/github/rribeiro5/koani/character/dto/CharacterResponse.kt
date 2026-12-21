package io.github.rribeiro5.koani.character.dto

import io.github.rribeiro5.koani.anime.dto.AnimeNodeResponse
import io.github.rribeiro5.koani.core.dto.PictureResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CharacterResponse(
    @SerialName("id")
    val id: Int,
    @SerialName("first_name")
    val firstName: String? = null,
    @SerialName("last_name")
    val lastName: String? = null,
    @SerialName("alternative_name")
    val alternativeName: String? = null,
    @SerialName("main_picture")
    val mainPicture: PictureResponse? = null,
    @SerialName("biography")
    val biography: String? = null,
    @SerialName("num_favorites")
    val numFavorites: Int? = null,
    @SerialName("animeography")
    val animeography: List<CharacterAnimeographyResponse>? = null,
    @SerialName("pictures")
    val pictures: List<PictureResponse>? = null,
)

@Serializable
internal data class CharacterAnimeographyResponse(
    @SerialName("node")
    val node: AnimeNodeResponse,
    @SerialName("role")
    val role: String? = null,
)
