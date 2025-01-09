package com.elhady.lafyuu.feature.profile.data.mapper

import com.elhady.lafyuu.feature.profile.data.remote.model.UserInfoResponse
import com.elhady.lafyuu.feature.profile.domain.models.User

fun UserInfoResponse.toDomain() = User(
    userId = userId,
    email = email,
    fullName = fullName,
    profilePicture = profilePicture
)