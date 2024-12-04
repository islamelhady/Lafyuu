package com.elhady.lafyuu.feature.auth.presentation.util

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.ui.text.UiText
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class SnackbarMessage(
    val message: UiText,
    val type: AlertType = AlertType.Error
)

/** One place for the mandated one-shot configuration (replay = 0, buffered, SUSPEND). */
class SnackbarEmitter {
    private val _messages = MutableSharedFlow<SnackbarMessage>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val messages: SharedFlow<SnackbarMessage> = _messages.asSharedFlow()

    suspend fun emit(message: SnackbarMessage) = _messages.emit(message)
}

@Composable
fun CollectSnackbarMessages(
    messages: Flow<SnackbarMessage>,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, messages) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            messages.collect { snackbar ->
                snackbarHostState.showSnackbar(
                    visuals = LafyuuSnackBarVisuals(
                        message = snackbar.message.asString(context),
                        type = snackbar.type
                    )
                )
            }
        }
    }
}