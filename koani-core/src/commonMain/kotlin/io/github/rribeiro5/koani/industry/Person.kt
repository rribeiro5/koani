package io.github.rribeiro5.koani.industry

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.core.Picture
import kotlinx.datetime.LocalDate

/**
 * Represents an industry person in the MyAnimeList database.
 *
 * **Note:** This model is experimental because the person details endpoint is undocumented
 * on MyAnimeList and may change without notice.
 *
 * @property id The unique identifier for the person.
 * @property firstName The person's first name.
 * @property lastName The person's last name.
 * @property alternativeNames Alternative names for the person.
 * @property numFavorites The number of users who have favorited this person.
 * @property mainPicture The person's main picture.
 * @property birthday The person's birthday.
 * @property more Additional information about the person.
 */
@ExperimentalKoaniApi
public data class Person(
    val id: Int,
    val firstName: String? = null,
    val lastName: String? = null,
    val alternativeNames: List<String>? = null,
    val numFavorites: Int? = null,
    val mainPicture: Picture? = null,
    val birthday: LocalDate? = null,
    val more: String? = null,
)
