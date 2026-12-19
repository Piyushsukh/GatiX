package com.gatix.presentation.favorites

import com.gatix.domain.model.FavoriteItem

data class FavoritesUiState(
    val favorites: List<FavoriteItem> = emptyList()
)
