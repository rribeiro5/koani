package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.forum.ForumCategory
import io.github.rribeiro5.koani.forum.ForumTopic
import io.github.rribeiro5.koani.forum.ForumTopicDetail
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class ForumResultExtensionsTest {

    @Test
    fun `getForumBoardsWithResult returns success`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val expected = listOf(mockk<ForumCategory>())
        coEvery { forum.getForumBoards() } returns expected

        assertSame(expected, forum.getForumBoardsWithResult().getOrThrow())

        coVerify(exactly = 1) { forum.getForumBoards() }
    }

    @Test
    fun `getForumBoardsWithResult returns delegate exception as failure`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { forum.getForumBoards() } throws exception

        val result = forum.getForumBoardsWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getForumBoardsWithResult propagates cancellation`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val exception = CancellationException("Cancelled")
        coEvery { forum.getForumBoards() } throws exception

        val thrown = assertFailsWith<CancellationException> { forum.getForumBoardsWithResult() }

        assertSame(exception, thrown)
    }

    @Test
    fun `getForumTopicsWithResult delegates all parameters`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val expected = mockk<PaginatedList<ForumTopic>>()
        coEvery {
            forum.getForumTopics(
                boardId = 1,
                subboardId = 2,
                query = "query",
                topicUserName = "topic-user",
                userName = "participant",
                limit = 3,
                offset = 6,
            )
        } returns expected

        assertSame(
            expected,
            forum.getForumTopicsWithResult(
                boardId = 1,
                subboardId = 2,
                query = "query",
                topicUserName = "topic-user",
                userName = "participant",
                limit = 3,
                offset = 6,
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            forum.getForumTopics(
                boardId = 1,
                subboardId = 2,
                query = "query",
                topicUserName = "topic-user",
                userName = "participant",
                limit = 3,
                offset = 6,
            )
        }
    }

    @Test
    fun `getForumTopicsWithResult returns delegate exception as failure`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { forum.getForumTopics() } throws exception

        val result = forum.getForumTopicsWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getForumTopicsWithResult propagates cancellation`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val exception = CancellationException("Cancelled")
        coEvery { forum.getForumTopics() } throws exception

        val thrown = assertFailsWith<CancellationException> { forum.getForumTopicsWithResult() }

        assertSame(exception, thrown)
    }

    @Test
    fun `getForumTopicDetailWithResult delegates all parameters`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val expected = mockk<ForumTopicDetail>()
        coEvery { forum.getForumTopicDetail(topicId = 42, limit = 5, offset = 10) } returns expected

        assertSame(
            expected,
            forum.getForumTopicDetailWithResult(topicId = 42, limit = 5, offset = 10).getOrThrow(),
        )

        coVerify(exactly = 1) { forum.getForumTopicDetail(topicId = 42, limit = 5, offset = 10) }
    }

    @Test
    fun `getForumTopicDetailWithResult returns delegate exception as failure`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { forum.getForumTopicDetail(topicId = 42) } throws exception

        val result = forum.getForumTopicDetailWithResult(topicId = 42)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getForumTopicDetailWithResult propagates cancellation`() = runTest {
        val forum = mockk<KoaniClient.Forum>()
        val exception = CancellationException("Cancelled")
        coEvery { forum.getForumTopicDetail(topicId = 42) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            forum.getForumTopicDetailWithResult(topicId = 42)
        }

        assertSame(exception, thrown)
    }
}
