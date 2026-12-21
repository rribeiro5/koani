package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.anime.Anime
import io.github.rribeiro5.koani.anime.AnimeCharacter
import io.github.rribeiro5.koani.anime.AnimeField
import io.github.rribeiro5.koani.character.CharacterField
import io.github.rribeiro5.koani.anime.AnimeRankingType
import io.github.rribeiro5.koani.anime.RankedAnime
import io.github.rribeiro5.koani.anime.Season
import io.github.rribeiro5.koani.anime.SeasonalAnimeSort
import io.github.rribeiro5.koani.anime.UserAnimeListItem
import io.github.rribeiro5.koani.anime.UserAnimeListSortOption
import io.github.rribeiro5.koani.anime.UserAnimeListStatus
import io.github.rribeiro5.koani.anime.UserAnimeListStatusType
import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Searches for anime based on a query.
 *
 * @param query The search query string.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing a [PaginatedList] of [Anime].
 * @see [KoaniClient.Anime.getAnimeList]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_get">Get anime list</a>
 */
public suspend fun KoaniClient.Anime.getAnimeListWithResult(
    query: String? = null,
    limit: Int? = null,
    offset: Int? = null,
    fields: List<AnimeField>? = null,
): Result<PaginatedList<Anime>> = suspendResultOf {
    getAnimeList(query = query, limit = limit, offset = offset, fields = fields)
}

/**
 * Retrieves details for a specific anime.
 *
 * @param animeId The unique identifier of the anime.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing the [Anime] details.
 * @see [KoaniClient.Anime.getAnimeDetails]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_anime_id_get">Get anime details</a>
 */
public suspend fun KoaniClient.Anime.getAnimeDetailsWithResult(
    animeId: Int,
    fields: List<AnimeField>? = null,
): Result<Anime> = suspendResultOf {
    getAnimeDetails(animeId = animeId, fields = fields)
}

/**
 * Retrieves the list of characters for a specific anime as a [Result].
 *
 * **Note:** This API is experimental because the anime characters endpoint (`GET anime/{anime_id}/characters`)
 * is undocumented on MyAnimeList and may change without notice.
 *
 * @param animeId The unique identifier of the anime.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the character response.
 * @return A [Result] containing a [PaginatedList] of [AnimeCharacter] items.
 * @see [KoaniClient.Anime.getAnimeCharacters]
 */
@ExperimentalKoaniApi
public suspend fun KoaniClient.Anime.getAnimeCharactersWithResult(
    animeId: Int,
    limit: Int? = null,
    offset: Int? = null,
    fields: List<CharacterField>? = null,
): Result<PaginatedList<AnimeCharacter>> = suspendResultOf {
    getAnimeCharacters(
        animeId = animeId,
        limit = limit,
        offset = offset,
        fields = fields
    )
}

/**
 * Retrieves anime ranking.
 *
 * @param rankingType The type of ranking to retrieve.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing a [PaginatedList] of [RankedAnime].
 * @see [KoaniClient.Anime.getAnimeRanking]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_ranking_get">Get anime ranking</a>
 */
public suspend fun KoaniClient.Anime.getAnimeRankingWithResult(
    rankingType: AnimeRankingType,
    limit: Int? = null,
    offset: Int? = null,
    fields: List<AnimeField>? = null,
): Result<PaginatedList<RankedAnime>> = suspendResultOf {
    getAnimeRanking(
        rankingType = rankingType,
        limit = limit,
        offset = offset,
        fields = fields,
    )
}

/**
 * Retrieves seasonal anime.
 *
 * @param year The year of the season.
 * @param season The season.
 * @param sort The sorting option.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing a [PaginatedList] of [Anime].
 * @see [KoaniClient.Anime.getSeasonalAnime]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_season_year_season_get">Get seasonal anime</a>
 */
public suspend fun KoaniClient.Anime.getSeasonalAnimeWithResult(
    year: Int,
    season: Season,
    sort: SeasonalAnimeSort? = null,
    limit: Int? = null,
    offset: Int? = null,
    fields: List<AnimeField>? = null,
): Result<PaginatedList<Anime>> = suspendResultOf {
    getSeasonalAnime(
        year = year,
        season = season,
        sort = sort,
        limit = limit,
        offset = offset,
        fields = fields,
    )
}

/**
 * Retrieves suggested anime for the user.
 *
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing a [PaginatedList] of [Anime].
 * @see [KoaniClient.Anime.getSuggestedAnime]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_suggestions_get">Get suggested anime</a>
 */
public suspend fun KoaniClient.Anime.getSuggestedAnimeWithResult(
    limit: Int? = null,
    offset: Int? = null,
    fields: List<AnimeField>? = null,
): Result<PaginatedList<Anime>> = suspendResultOf {
    getSuggestedAnime(limit = limit, offset = offset, fields = fields)
}

/**
 * Retrieves the anime list of a user.
 *
 * @param userName The username. Use "@me" for the authenticated user.
 * @param status The status of the anime list items.
 * @param sortOption The sorting option.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @return A [Result] containing a [PaginatedList] of [UserAnimeListItem].
 * @see [KoaniClient.Anime.getUserAnimeList]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/users_user_name_animelist_get">Get user anime list</a>
 */
public suspend fun KoaniClient.Anime.getUserAnimeListWithResult(
    userName: String = "@me",
    status: UserAnimeListStatusType? = null,
    sortOption: UserAnimeListSortOption? = null,
    limit: Int? = null,
    offset: Int? = null,
): Result<PaginatedList<UserAnimeListItem>> = suspendResultOf {
    getUserAnimeList(
        userName = userName,
        status = status,
        sortOption = sortOption,
        limit = limit,
        offset = offset,
    )
}

/**
 * Updates or adds an anime to the user's anime list.
 *
 * @param animeId The unique identifier of the anime.
 * @param status The status of the anime.
 * @param isRewatching Whether the user is rewatching the anime.
 * @param score The score given by the user (0-10).
 * @param numWatchedEpisodes The number of watched episodes.
 * @param priority The priority in the list.
 * @param numTimesRewatched The number of times rewatched.
 * @param rewatchValue The rewatch value.
 * @param tags The tags added by the user.
 * @param comments The comments added by the user.
 * @return A [Result] containing the updated [UserAnimeListStatus].
 * @see [KoaniClient.Anime.updateUserAnimeListStatus]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_anime_id_my_list_status_put">Update my anime list status</a>
 */
public suspend fun KoaniClient.Anime.updateUserAnimeListStatusWithResult(
    animeId: Int,
    status: UserAnimeListStatusType? = null,
    isRewatching: Boolean? = null,
    score: Int? = null,
    numWatchedEpisodes: Int? = null,
    priority: Int? = null,
    numTimesRewatched: Int? = null,
    rewatchValue: Int? = null,
    tags: List<String>? = null,
    comments: String? = null,
): Result<UserAnimeListStatus> = suspendResultOf {
    updateUserAnimeListStatus(
        animeId = animeId,
        status = status,
        isRewatching = isRewatching,
        score = score,
        numWatchedEpisodes = numWatchedEpisodes,
        priority = priority,
        numTimesRewatched = numTimesRewatched,
        rewatchValue = rewatchValue,
        tags = tags,
        comments = comments,
    )
}

/**
 * Removes an anime from the user's anime list.
 *
 * @param animeId The unique identifier of the anime.
 * @return A [Result] containing [Unit].
 * @see [KoaniClient.Anime.deleteUserAnimeListItem]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/anime_anime_id_my_list_status_delete">Delete my anime list item</a>
 */
public suspend fun KoaniClient.Anime.deleteUserAnimeListItemWithResult(
    animeId: Int,
): Result<Unit> = suspendResultOf {
    deleteUserAnimeListItem(animeId = animeId)
}
