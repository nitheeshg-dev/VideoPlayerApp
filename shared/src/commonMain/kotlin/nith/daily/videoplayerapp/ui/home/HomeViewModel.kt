package nith.daily.videoplayerapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nith.daily.videoplayerapp.data.CarouselItem
import nith.daily.videoplayerapp.data.CarouselSection
import nith.daily.videoplayerapp.data.SectionType
import nith.daily.videoplayerapp.data.local.db.FavouriteEntity
import nith.daily.videoplayerapp.data.usecase.GetHomeCarouselsUseCase
import nith.daily.videoplayerapp.data.usecase.ObserveFavoritesUseCase
import nith.daily.videoplayerapp.data.usecase.ObserveResumePositionsUseCase
import nith.daily.videoplayerapp.data.usecase.ToggleFavoriteUseCase

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val carousels: List<CarouselSection>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(
    private val getHomeCarouselsUseCase: GetHomeCarouselsUseCase,
    observeFavoritesUseCase: ObserveFavoritesUseCase,
    observeResumePositionsUseCase: ObserveResumePositionsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        getHomeCarouselsUseCase(),
        observeFavoritesUseCase(),
        observeResumePositionsUseCase()
    ) { staticCarousels, favoriteEntities, resumeMap ->
        val favoriteIds = favoriteEntities.map { it.vodId }.toSet()
        val favItems = favoriteEntities.map { fav ->
            CarouselItem(
                id = fav.vodId,
                title = fav.title,
                subTitle = "",
                imageUrl = fav.posterUrl,
                streamUrl = fav.playBackUrl,
                isFavorite = true,
                resumePositionMs = resumeMap[fav.vodId] ?: 0L
            )
        }

        val enriched = staticCarousels.map { section ->
            if (section.layoutType == SectionType.FAV_LANDSCAPE) {
                section.copy(items = favItems)
            } else {
                section.copy(
                    items = section.items.map { card ->
                        card.copy(
                            isFavorite = favoriteIds.contains(card.id),
                            resumePositionMs = resumeMap[card.id] ?: 0L
                        )
                    }
                )
            }
        }
        HomeUiState.Success(enriched) as HomeUiState
    }.catch {
        emit(HomeUiState.Error(it.message ?: "Unknown error"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading
    )

    fun refreshHomeCarousel() {
        viewModelScope.launch {
            getHomeCarouselsUseCase.refreshHomeCarousel()
        }
    }

    fun onToggleFavorite(favInfo: FavouriteEntity, isFav: Boolean) {
        viewModelScope.launch { toggleFavoriteUseCase(favInfo, isFav) }
    }
}
