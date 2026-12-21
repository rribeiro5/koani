package io.github.rribeiro5.koani.character

import io.github.rribeiro5.koani.ExperimentalKoaniApi

/**
 * Represents the optional fields that can be requested when retrieving character information.
 *
 * **Note:** This enum is experimental because the character details endpoint (`GET characters/{character_id}`)
 * is undocumented on MyAnimeList and may change without notice.
 */
@ExperimentalKoaniApi
public enum class CharacterField(internal val fieldName: String) {
    /** Represents the id field in the API response. */
    ID("id"),

    /** Represents the first_name field in the API response. */
    FIRST_NAME("first_name"),

    /** Represents the last_name field in the API response. */
    LAST_NAME("last_name"),

    /** Represents the alternative_name field in the API response. */
    ALTERNATIVE_NAME("alternative_name"),

    /** Represents the main_picture field in the API response. */
    MAIN_PICTURE("main_picture"),

    /** Represents the biography field in the API response. */
    BIOGRAPHY("biography"),

    /** Represents the num_favorites field in the API response. */
    NUM_FAVORITES("num_favorites"),

    /** Represents the animeography field in the API response. */
    ANIMEOGRAPHY("animeography"),

    /** Represents the pictures field in the API response. */
    PICTURES("pictures")
}
