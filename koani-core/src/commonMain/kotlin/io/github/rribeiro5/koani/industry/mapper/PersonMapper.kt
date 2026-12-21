package io.github.rribeiro5.koani.industry.mapper

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.core.mapper.toDate
import io.github.rribeiro5.koani.core.mapper.toDomain
import io.github.rribeiro5.koani.industry.Person
import io.github.rribeiro5.koani.industry.dto.PersonResponse

@OptIn(ExperimentalKoaniApi::class)
internal fun PersonResponse.toDomain(): Person = Person(
    id = id,
    firstName = firstName,
    lastName = lastName,
    alternativeNames = alternativeNames,
    numFavorites = numFavorites,
    mainPicture = mainPicture?.toDomain(),
    birthday = birthday?.toDate(),
    more = more,
)
