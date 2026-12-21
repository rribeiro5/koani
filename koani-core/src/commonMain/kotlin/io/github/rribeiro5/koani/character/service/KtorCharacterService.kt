package io.github.rribeiro5.koani.character.service

import io.github.rribeiro5.koani.character.dto.CharacterResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class KtorCharacterService(
    private val httpClient: HttpClient,
) : CharacterService {

    override suspend fun getCharacterDetails(
        characterId: Int,
        fields: List<String>?,
    ): CharacterResponse = httpClient.get("v2/characters/$characterId") {
        fields?.let { parameter("fields", it.joinToString(",")) }
    }.body()
}
