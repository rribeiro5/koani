package io.github.rribeiro5.koani.user.service

import io.github.rribeiro5.koani.core.dto.PaginatedListResponse
import io.github.rribeiro5.koani.user.dto.UserResponse

internal interface UserService {
    suspend fun getUserDetails(
        userName: String,
        fields: List<String>? = null,
    ): UserResponse

    suspend fun getFriends(
        userName: String,
        limit: Int? = null,
        offset: Int? = null,
        fields: List<String>? = null,
    ): PaginatedListResponse<UserResponse>
}
