package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.forum.ForumCategory
import io.github.rribeiro5.koani.forum.ForumTopic
import io.github.rribeiro5.koani.forum.ForumTopicDetail
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Retrieves the list of forum boards.
 *
 * @return A [Result] containing a list of [ForumCategory].
 * @see [KoaniClient.Forum.getForumBoards]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/forum_boards_get">Get forum boards</a>
 */
public suspend fun KoaniClient.Forum.getForumBoardsWithResult(): Result<List<ForumCategory>> =
    suspendResultOf { getForumBoards() }

/**
 * Searches for forum topics.
 *
 * @param boardId Filter by board ID.
 * @param subboardId Filter by subboard ID.
 * @param query Search query string.
 * @param topicUserName Filter by the username of the topic creator.
 * @param userName Filter by the username of a participant.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @return A [Result] containing a [PaginatedList] of [ForumTopic].
 * @see [KoaniClient.Forum.getForumTopics]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/forum_topics_get">Get forum topics</a>
 */
public suspend fun KoaniClient.Forum.getForumTopicsWithResult(
    boardId: Int? = null,
    subboardId: Int? = null,
    query: String? = null,
    topicUserName: String? = null,
    userName: String? = null,
    limit: Int? = null,
    offset: Int? = null,
): Result<PaginatedList<ForumTopic>> = suspendResultOf {
    getForumTopics(
        boardId = boardId,
        subboardId = subboardId,
        query = query,
        topicUserName = topicUserName,
        userName = userName,
        limit = limit,
        offset = offset,
    )
}

/**
 * Retrieves details for a specific forum topic, including its posts.
 *
 * @param topicId The unique identifier of the forum topic.
 * @param limit The maximum number of posts to return.
 * @param offset The number of posts to skip.
 * @return A [Result] containing the [ForumTopicDetail].
 * @see [KoaniClient.Forum.getForumTopicDetail]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/forum_topic_id_get">Get forum topic detail</a>
 */
public suspend fun KoaniClient.Forum.getForumTopicDetailWithResult(
    topicId: Int,
    limit: Int? = null,
    offset: Int? = null,
): Result<ForumTopicDetail> = suspendResultOf {
    getForumTopicDetail(topicId = topicId, limit = limit, offset = offset)
}
