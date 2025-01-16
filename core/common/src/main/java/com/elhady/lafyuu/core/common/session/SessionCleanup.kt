package com.elhady.lafyuu.core.common.session

/** A feature that keeps per-user data registers one of these (Hilt @IntoSet) to be wiped on logout. */
interface SessionCleanup {
    suspend fun clear()
}