package io.github.rribeiro5.koani.industry.service

import io.github.rribeiro5.koani.industry.dto.PersonResponse

internal interface IndustryService {
    suspend fun getPersonDetails(
        personId: Int,
        fields: List<String>?,
    ): PersonResponse
}
