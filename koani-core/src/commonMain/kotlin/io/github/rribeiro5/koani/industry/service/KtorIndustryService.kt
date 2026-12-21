package io.github.rribeiro5.koani.industry.service

import io.github.rribeiro5.koani.industry.dto.PersonResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class KtorIndustryService(
    private val httpClient: HttpClient,
) : IndustryService {

    override suspend fun getPersonDetails(
        personId: Int,
        fields: List<String>?,
    ): PersonResponse = httpClient.get("v2/people/$personId") {
        fields?.let { parameter("fields", it.joinToString(",")) }
    }.body()
}
