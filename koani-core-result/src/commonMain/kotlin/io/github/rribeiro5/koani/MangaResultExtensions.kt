package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.manga.Manga
import io.github.rribeiro5.koani.manga.MangaField
import io.github.rribeiro5.koani.manga.MangaRankingType
import io.github.rribeiro5.koani.manga.RankedManga
import io.github.rribeiro5.koani.manga.UserMangaListItem
import io.github.rribeiro5.koani.manga.UserMangaListSortOption
import io.github.rribeiro5.koani.manga.UserMangaListStatus
import io.github.rribeiro5.koani.manga.UserMangaListStatusType
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Searches for manga based on a query.
 *
 * @param query The search query string.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing a [PaginatedList] of [Manga].
 * @see [KoaniClient.Manga.getMangaList]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/manga_get">Get manga list</a>
 */
public suspend fun KoaniClient.Manga.getMangaListWithResult(
    query: String? = null,
    limit: Int? = null,
    offset: Int? = null,
    fields: List<MangaField>? = null,
): Result<PaginatedList<Manga>> = suspendResultOf {
    getMangaList(query = query, limit = limit, offset = offset, fields = fields)
}

/**
 * Retrieves details for a specific manga.
 *
 * @param mangaId The unique identifier of the manga.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing the [Manga] details.
 * @see [KoaniClient.Manga.getMangaDetails]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/manga_manga_id_get">Get manga details</a>
 */
public suspend fun KoaniClient.Manga.getMangaDetailsWithResult(
    mangaId: Int,
    fields: List<MangaField>? = null,
): Result<Manga> = suspendResultOf {
    getMangaDetails(mangaId = mangaId, fields = fields)
}

/**
 * Retrieves manga ranking.
 *
 * @param rankingType The type of ranking to retrieve.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing a [PaginatedList] of [RankedManga].
 * @see [KoaniClient.Manga.getMangaRanking]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/manga_ranking_get">Get manga ranking</a>
 */
public suspend fun KoaniClient.Manga.getMangaRankingWithResult(
    rankingType: MangaRankingType,
    limit: Int? = null,
    offset: Int? = null,
    fields: List<MangaField>? = null,
): Result<PaginatedList<RankedManga>> = suspendResultOf {
    getMangaRanking(
        rankingType = rankingType,
        limit = limit,
        offset = offset,
        fields = fields,
    )
}

/**
 * Retrieves the manga list of a user.
 *
 * @param userName The username. Use "@me" for the authenticated user.
 * @param status The status of the manga list items.
 * @param sortOption The sorting option.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @return A [Result] containing a [PaginatedList] of [UserMangaListItem].
 * @see [KoaniClient.Manga.getUserMangaList]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/users_user_name_mangalist_get">Get user manga list</a>
 */
public suspend fun KoaniClient.Manga.getUserMangaListWithResult(
    userName: String = "@me",
    status: UserMangaListStatusType? = null,
    sortOption: UserMangaListSortOption? = null,
    limit: Int? = null,
    offset: Int? = null,
): Result<PaginatedList<UserMangaListItem>> = suspendResultOf {
    getUserMangaList(
        userName = userName,
        status = status,
        sortOption = sortOption,
        limit = limit,
        offset = offset,
    )
}

/**
 * Updates or adds a manga to the user's manga list.
 *
 * @param mangaId The unique identifier of the manga.
 * @param status The status of the manga.
 * @param isRereading Whether the user is rereading the manga.
 * @param score The score given by the user (0-10).
 * @param numVolumesRead The number of volumes read.
 * @param numChaptersRead The number of chapters read.
 * @param priority The priority in the list.
 * @param numTimesReread The number of times reread.
 * @param rereadValue The reread value.
 * @param tags The tags added by the user.
 * @param comments The comments added by the user.
 * @return A [Result] containing the updated [UserMangaListStatus].
 * @see [KoaniClient.Manga.updateUserMangaListStatus]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/manga_manga_id_my_list_status_put">Update my manga list status</a>
 */
public suspend fun KoaniClient.Manga.updateUserMangaListStatusWithResult(
    mangaId: Int,
    status: UserMangaListStatusType? = null,
    isRereading: Boolean? = null,
    score: Int? = null,
    numVolumesRead: Int? = null,
    numChaptersRead: Int? = null,
    priority: Int? = null,
    numTimesReread: Int? = null,
    rereadValue: Int? = null,
    tags: List<String>? = null,
    comments: String? = null,
): Result<UserMangaListStatus> = suspendResultOf {
    updateUserMangaListStatus(
        mangaId = mangaId,
        status = status,
        isRereading = isRereading,
        score = score,
        numVolumesRead = numVolumesRead,
        numChaptersRead = numChaptersRead,
        priority = priority,
        numTimesReread = numTimesReread,
        rereadValue = rereadValue,
        tags = tags,
        comments = comments,
    )
}

/**
 * Removes a manga from the user's manga list.
 *
 * @param mangaId The unique identifier of the manga.
 * @return A [Result] containing [Unit].
 * @see [KoaniClient.Manga.deleteUserMangaListItem]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/manga_manga_id_my_list_status_delete">Delete my manga list item</a>
 */
public suspend fun KoaniClient.Manga.deleteUserMangaListItemWithResult(
    mangaId: Int,
): Result<Unit> = suspendResultOf {
    deleteUserMangaListItem(mangaId = mangaId)
}
