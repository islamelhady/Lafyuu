package com.elhady.lafyuu.feature.auth.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

/** Runs [onValue] when [value] becomes non-null, then asks the ViewModel to clear it. */
@Composable
fun <T : Any> ConsumeOnce(value: T?, onConsumed: () -> Unit, onValue: (T) -> Unit) {
    val currentOnValue by rememberUpdatedState(onValue)
    val currentOnConsumed by rememberUpdatedState(onConsumed)
    LaunchedEffect(value) {
        if (value != null) {
            currentOnValue(value)
            currentOnConsumed()
        }
    }
}

@Composable
fun ConsumeFlag(flag: Boolean, onConsumed: () -> Unit, onFlag: () -> Unit) {
    ConsumeOnce(value = if (flag) Unit else null, onConsumed = onConsumed) { onFlag() }
}