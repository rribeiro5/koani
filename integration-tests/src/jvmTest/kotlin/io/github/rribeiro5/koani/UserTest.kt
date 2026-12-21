package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.user.UserField
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UserTest : BaseIntegrationTest() {

    @Test
    fun `get authenticated user details`() = runIntegrationTest(authenticated = true) { client ->
        val user = performRequest {
            client.user.getUserDetails()
        }

        assertNotNull(user)
        assertTrue(user.id > 0)
        assertTrue(user.name.isNotBlank())
    }

    @Test
    fun `get authenticated user details with all fields`() =
        runIntegrationTest(authenticated = true) { client ->
            val user = performRequest {
                client.user.getUserDetails(fields = UserField.entries)
            }

            assertNotNull(user)
            assertTrue(user.id > 0)
            assertTrue(user.name.isNotBlank())
            assertNotNull(user.animeStatistics)
        }

    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `get authenticated user friends`() = runIntegrationTest(authenticated = true) { client ->
        val friends = performRequest {
            client.user.getFriends(
                fields = listOf(UserField.ID, UserField.NAME, UserField.LOCATION, UserField.JOINED_AT),
            )
        }

        assertTrue(friends.data.isNotEmpty())
        assertTrue(friends.data.first().id != 0)
        assertTrue(friends.data.first().name.isNotBlank())
    }
}
