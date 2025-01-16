package com.elhady.lafyuu.feature.profile.presentation.model

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.feature.profile.domain.models.User

@Immutable
data class UserUiModel(
    val fullName: String,
    val email: String,
    val avatarUrl: String?
)

fun User.toUiModel() = UserUiModel(
    fullName = fullName,
    email = email,
    avatarUrl = profilePicture?.takeIf { it.isNotBlank() }
)