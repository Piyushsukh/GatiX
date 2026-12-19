package com.gatix.presentation.notifications

import com.gatix.domain.model.AppNotification

data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList()
)
