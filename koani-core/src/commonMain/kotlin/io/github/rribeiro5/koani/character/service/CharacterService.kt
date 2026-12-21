package io.github.rribeiro5.koani.character.service

import io.github.rribeiro5.koani.character.dto.CharacterResponse

internal interface CharacterService {
    suspend fun getCharacterDetails(
        characterId: Int,
        fields: List<String>?,
    ): CharacterResponse
}
