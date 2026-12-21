package io.github.rribeiro5.koani.character

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.anime.AnimeNode
import io.github.rribeiro5.koani.core.Picture

/**
 * Represents a character in the MyAnimeList database.
 *
 * **Note:** This model is experimental because character endpoints are undocumented
 * on MyAnimeList and may change without notice.
 *
 * @property id The unique identifier for the character.
 * @property firstName The first name of the character.
 * @property lastName The last name of the character.
 * @property alternativeName Alternative names or aliases for the character.
 * @property mainPicture The main picture of the character.
 * @property biography A brief biography or background information about the character.
 * @property numFavorites The number of users who have favorited this character.
 * @property animeography List of anime in which this character appears.
 * @property pictures Additional pictures of the character.
 */
@ExperimentalKoaniApi
public data class Character(
    val id: Int,
    val firstName: String? = null,
    val lastName: String? = null,
    val alternativeName: String? = null,
    val mainPicture: Picture? = null,
    val biography: String? = null,
    val numFavorites: Int? = null,
    val animeography: List<CharacterAnimeography>? = null,
    val pictures: List<Picture>? = null,
)

/**
 * Represents an anime in a character's animeography.
 *
 * **Note:** This model is experimental because character endpoints are undocumented
 * on MyAnimeList and may change without notice.
 *
 * @property node The associated anime node.
 * @property role The role of the character in this anime (e.g., Main, Supporting).
 */
@ExperimentalKoaniApi
public data class CharacterAnimeography(
    val node: AnimeNode,
    val role: String? = null,
)
