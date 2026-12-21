package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.character.Character
import io.github.rribeiro5.koani.character.CharacterField
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

@OptIn(ExperimentalKoaniApi::class)
class CharacterResultExtensionsTest {

    @Test
    fun `getCharacterDetailsWithResult delegates all parameters`() = runTest {
        val characterClient = mockk<KoaniClient.Character>()
        val fields = listOf(CharacterField.FIRST_NAME, CharacterField.BIOGRAPHY)
        val expected = mockk<Character>()
        coEvery { characterClient.getCharacterDetails(characterId = 66171, fields = fields) } returns expected

        assertSame(
            expected,
            characterClient.getCharacterDetailsWithResult(characterId = 66171, fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) {
            characterClient.getCharacterDetails(characterId = 66171, fields = fields)
        }
    }

    @Test
    fun `getCharacterDetailsWithResult returns delegate exception as failure`() = runTest {
        val characterClient = mockk<KoaniClient.Character>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { characterClient.getCharacterDetails(66171) } throws exception

        val result = characterClient.getCharacterDetailsWithResult(66171)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getCharacterDetailsWithResult propagates cancellation`() = runTest {
        val characterClient = mockk<KoaniClient.Character>()
        val exception = CancellationException("Cancelled")
        coEvery { characterClient.getCharacterDetails(66171) } throws exception

        val thrown = assertFailsWith<CancellationException> { characterClient.getCharacterDetailsWithResult(66171) }

        assertSame(exception, thrown)
    }
}
