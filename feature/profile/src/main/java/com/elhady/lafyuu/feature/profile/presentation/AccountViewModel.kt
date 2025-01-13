package com.elhady.lafyuu.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.profile.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor() : ViewModel() {

    private val _uiEffect = MutableSharedFlow<AccountUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<AccountUiEffect> = _uiEffect.asSharedFlow()

    fun onIntent(intent: AccountUiIntent) {
        when (intent) {
            AccountUiIntent.ProfileClicked -> sendEffect(AccountUiEffect.NavigateToProfile)
            AccountUiIntent.OrdersClicked -> sendEffect(AccountUiEffect.NavigateToOrders)
            AccountUiIntent.AddressClicked -> sendEffect(AccountUiEffect.NavigateToAddress)
            AccountUiIntent.PaymentClicked -> sendEffect(
                AccountUiEffect.ShowSnackbar(UiText.Resource(R.string.payment_feature_is_coming_soon))
            )
            is AccountUiIntent.BottomTabSelected -> sendEffect(AccountUiEffect.NavigateToTab(intent.tab.route))
        }
    }

    private fun sendEffect(effect: AccountUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}
