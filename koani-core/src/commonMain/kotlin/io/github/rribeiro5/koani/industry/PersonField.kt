package io.github.rribeiro5.koani.industry

import io.github.rribeiro5.koani.ExperimentalKoaniApi

/**
 * Represents the optional fields that can be requested when retrieving industry person information.
 *
 * **Note:** This enum is experimental because the industry endpoints
 * are undocumented on MyAnimeList and may change without notice.
 */
@ExperimentalKoaniApi
public enum class PersonField(internal val fieldName: String) {
    /** Represents the id field in the API response. */
    ID("id"),

    /** Represents the first_name field in the API response. */
    FIRST_NAME("first_name"),

    /** Represents the last_name field in the API response. */
    LAST_NAME("last_name"),

    /** Represents the alternative_names field in the API response. */
    ALTERNATIVE_NAMES("alternative_names"),

    /** Represents the num_favorites field in the API response. */
    NUM_FAVORITES("num_favorites"),

    /** Represents the main_picture field in the API response. */
    MAIN_PICTURE("main_picture"),

    /** Represents the birthday field in the API response. */
    BIRTHDAY("birthday"),

    /** Represents the more field in the API response. */
    MORE("more")
}
