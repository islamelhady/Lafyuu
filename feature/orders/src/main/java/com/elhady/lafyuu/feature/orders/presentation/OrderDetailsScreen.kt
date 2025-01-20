package com.elhady.lafyuu.feature.orders.presentation

import Left
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.element.InfoStateContent
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.other.TrackingStepper
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.components.text.SectionTitle
import com.elhady.lafyuu.core.designsystem.icons.Bank
import com.elhady.lafyuu.core.designsystem.icons.CreditCard
import com.elhady.lafyuu.core.designsystem.icons.Paypal
import com.elhady.lafyuu.core.designsystem.icons.Transaction
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.orders.R
import com.elhady.lafyuu.feature.orders.domain.model.OrderStep
import com.elhady.lafyuu.feature.orders.presentation.model.OrderDetailsUiModel
import com.elhady.lafyuu.feature.orders.presentation.model.PaymentMethodType
import com.elhady.lafyuu.feature.orders.presentation.model.PaymentUiModel
import com.elhady.lafyuu.feature.orders.presentation.model.TrackingEntryUiModel
import com.elhady.lafyuu.feature.orders.presentation.util.CollectEffects

@Composable
fun OrderDetailsRoute(
    onNavigateBack: () -> Unit,
    viewModel: OrderDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            OrderDetailsUiEffect.NavigateBack -> onNavigateBack()
        }
    }

    OrderDetailsScreen(uiState = uiState, onIntent = viewModel::onIntent)
}

@Composable
fun OrderDetailsScreen(
    uiState: OrderDetailsUiState,
    onIntent: (OrderDetailsUiIntent) -> Unit
) {
    LafyuuScaffold(
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.order_details_title),
                leadingIcon = Left,
                onLeadingClick = { onIntent(OrderDetailsUiIntent.BackClicked) }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(Theme.space.large)) {
            when {
                uiState.isLoading && uiState.details == null -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Theme.color.blue
                )

                uiState.details != null -> OrderDetailsContent(details = uiState.details)

                else -> InfoStateContent(
                    errorMessage = uiState.error?.asString()
                        ?: stringResource(R.string.order_details_not_found),
                    onRetryClick = { onIntent(OrderDetailsUiIntent.RetryClicked) },
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun OrderDetailsContent(details: OrderDetailsUiModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Theme.space.large)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Theme.space.extraSmall)) {
            if (details.orderCode.isNotBlank()) {
                LafyuuText(
                    text = stringResource(R.string.order_code, details.orderCode),
                    style = Theme.typography.heading5,
                    color = Theme.color.neutralDark
                )
            }
            details.orderedOn?.let {
                LafyuuText(
                    text = stringResource(R.string.order_ordered_on, it),
                    style = Theme.typography.normalCaptionRegular,
                    color = Theme.color.neutralGrey
                )
            }
        }

        HorizontalDivider(color = Theme.color.neutralLight)

        details.currentStep?.let { step ->
            LafyuuText(
                text = stringResource(R.string.order_status),
                style = Theme.typography.heading6,
                color = Theme.color.neutralDark
            )
            TrackingStepper(
                steps = OrderStep.entries.map { stringResource(it.labelRes()) },
                currentStep = step.ordinal
            )
        }

        details.payment?.let { payment ->
            SectionTitle(stringResource(R.string.order_price_details))
            PaymentCard(payment = payment)
        }

        HorizontalDivider(color = Theme.color.neutralLight)

        LafyuuText(
            text = stringResource(R.string.order_tracking_history),
            style = Theme.typography.heading5,
            color = Theme.color.neutralDark
        )

        if (details.history.isEmpty()) {
            LafyuuText(
                text = stringResource(R.string.order_no_tracking_history),
                style = Theme.typography.normalTextRegular,
                color = Theme.color.neutralGrey
            )
        } else {
            details.history.forEach { entry -> TrackingEntryCard(entry = entry) }
        }
    }
}

@Composable
private fun TrackingEntryCard(entry: TrackingEntryUiModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Theme.color.backgroundWhite, shape = Theme.corner.small)
            .padding(Theme.space.medium),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LafyuuText(
                text = entry.status,
                style = Theme.typography.mediumTextBold,
                color = Theme.color.blue
            )
            entry.date?.let {
                LafyuuText(
                    text = it,
                    style = Theme.typography.normalCaptionRegular,
                    color = Theme.color.neutralGrey
                )
            }
        }
        entry.notes?.let {
            LafyuuText(
                text = it,
                style = Theme.typography.normalTextRegular,
                color = Theme.color.neutralDark
            )
        }
    }
}

@Composable
private fun PaymentCard(payment: PaymentUiModel) {
    val label = if (payment.type == PaymentMethodType.Card) {
        stringResource(R.string.order_payment_card)
    } else {
        payment.rawMethod
    }
    val icon = when (payment.type) {
        PaymentMethodType.Card -> CreditCard
        PaymentMethodType.PayPal -> Paypal
        PaymentMethodType.Bank -> Bank
        PaymentMethodType.Other -> Transaction
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = Theme.corner.small,
        colors = CardDefaults.cardColors(containerColor = Theme.color.backgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(Theme.space.large)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Theme.space.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Theme.space.medium)
            ) {
                LafyuuText(
                    text = stringResource(R.string.order_payment_method),
                    style = Theme.typography.normalTextRegular,
                    color = Theme.color.neutralDark,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Theme.color.blue,
                    modifier = Modifier.size(24.dp)
                )
                LafyuuText(
                    text = label,
                    style = Theme.typography.normalTextRegular,
                    color = Theme.color.neutralGrey
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LafyuuText(
                    text = stringResource(R.string.order_total_price),
                    style = Theme.typography.normalTextRegular,
                    color = Theme.color.neutralGrey
                )
                LafyuuText(
                    text = payment.totalPrice,
                    style = Theme.typography.heading5,
                    color = Theme.color.blue
                )
            }
        }
    }
}

@StringRes
private fun OrderStep.labelRes(): Int = when (this) {
    OrderStep.Packing -> R.string.order_step_packing
    OrderStep.Shipping -> R.string.order_step_shipping
    OrderStep.Arriving -> R.string.order_step_arriving
    OrderStep.Success -> R.string.order_step_success
}