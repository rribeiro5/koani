package io.github.rribeiro5.koani.character.mapper

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.anime.mapper.toDomain
import io.github.rribeiro5.koani.character.Character
import io.github.rribeiro5.koani.character.CharacterAnimeography
import io.github.rribeiro5.koani.character.dto.CharacterAnimeographyResponse
import io.github.rribeiro5.koani.character.dto.CharacterResponse
import io.github.rribeiro5.koani.core.mapper.toDomain

@OptIn(ExperimentalKoaniApi::class)
internal fun CharacterResponse.toDomain(): Character = Character(
    id = id,
    firstName = firstName,
    lastName = lastName,
    alternativeName = alternativeName,
    mainPicture = mainPicture?.toDomain(),
    biography = biography,
    numFavorites = numFavorites,
    animeography = animeography?.map { it.toDomain() },
    pictures = pictures?.map { it.toDomain() }
)

@OptIn(ExperimentalKoaniApi::class)
internal fun CharacterAnimeographyResponse.toDomain(): CharacterAnimeography = CharacterAnimeography(
    node = node.toDomain(),
    role = role
)
