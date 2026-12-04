package nith.daily.videoplayerapp

import app.cash.turbine.test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import nith.daily.videoplayerapp.data.CarouselItem
import nith.daily.videoplayerapp.data.CarouselSection
import nith.daily.videoplayerapp.data.SectionType
import nith.daily.videoplayerapp.data.local.db.FavouriteEntity
import nith.daily.videoplayerapp.data.repository.HomeRepository
import nith.daily.videoplayerapp.data.repository.FavoritesRepository
import nith.daily.videoplayerapp.data.repository.PlaybackRepository
import nith.daily.videoplayerapp.data.usecase.GetHomeCarouselsUseCase
import nith.daily.videoplayerapp.data.usecase.ObserveFavoritesUseCase
import nith.daily.videoplayerapp.data.usecase.ObserveResumePositionsUseCase
import nith.daily.videoplayerapp.data.usecase.ToggleFavoriteUseCase
import nith.daily.videoplayerapp.ui.home.HomeUiState
import nith.daily.videoplayerapp.ui.home.HomeViewModel

class HomeViewModelNewTest {

    private class FakeHomeRepository(private val sections: List<CarouselSection>) : HomeRepository {
        override fun getHomeCarousels(): Flow<List<CarouselSection>> = flowOf(sections)
        override suspend fun refreshHomeCarousels() {}
    }

    private class FakeErrorHomeRepository : HomeRepository {
        override fun getHomeCarousels(): Flow<List<CarouselSection>> = flow {
            throw RuntimeException("Failed to load carousels")
        }
        override suspend fun refreshHomeCarousels() {}
    }

    private class FakeFavoritesRepository : FavoritesRepository {
        val favoriteEntities = MutableStateFlow<List<FavouriteEntity>>(emptyList())
        override fun observeFavorites(): Flow<Set<String>> =
            favoriteEntities.map { list -> list.map { it.vodId }.toSet() }
        override fun observeFavoriteEntities(): Flow<List<FavouriteEntity>> = favoriteEntities
        override suspend fun toggleFavorite(favInfo: FavouriteEntity, isFav: Boolean) {
            if (isFav) {
                favoriteEntities.value = favoriteEntities.value.filterNot { it.vodId == favInfo.vodId }
            } else {
                favoriteEntities.value = favoriteEntities.value + favInfo
            }
        }
    }

    private class FakePlaybackRepository : PlaybackRepository {
        val positions = MutableStateFlow<Map<String, Long>>(emptyMap())
        override fun observeResumePositions(): Flow<Map<String, Long>> = positions
        override suspend fun saveResumePosition(contentId: String, positionMs: Long) {}
    }

    @Test
    fun testHomeViewModelEnrichesItemsWithFavoritesAndResumePositions() = runTest {
        val item = CarouselItem(
            id = "c1One",
            title = "Test Item",
            subTitle = "Sub title",
            imageUrl = "image url",
            streamUrl = "streamUrl"
        )
        val section = CarouselSection(
            railId = "s1ww",
            title = "Section",
            layoutType = SectionType.HERO_BANNER,
            items = listOf(item)
        )

        val homeRepo = FakeHomeRepository(listOf(section))
        val favRepo = FakeFavoritesRepository()
        val playRepo = FakePlaybackRepository()

        val entity = FavouriteEntity(vodId = "c1One", title = "Test Item", posterUrl = "image url", playBackUrl = "streamUrl")
        favRepo.favoriteEntities.value = listOf(entity)
        playRepo.positions.value = mapOf("c1One" to 1234L)

        val viewModel = HomeViewModel(
            GetHomeCarouselsUseCase(homeRepo),
            ObserveFavoritesUseCase(favRepo),
            ObserveResumePositionsUseCase(playRepo),
            ToggleFavoriteUseCase(favRepo)
        )

        viewModel.uiState.test {
            val itemState = awaitItem()
            val successState = if (itemState is HomeUiState.Loading) {
                awaitItem() as HomeUiState.Success
            } else {
                itemState as HomeUiState.Success
            }

            assertEquals(true, successState.carousels[0].items[0].isFavorite)
            assertEquals(1234L, successState.carousels[0].items[0].resumePositionMs)

            // Test toggling favorite off (isFav = true -> removes from DB)
            viewModel.onToggleFavorite(entity, true)
            val updatedState = awaitItem() as HomeUiState.Success
            assertEquals(false, updatedState.carousels[0].items[0].isFavorite)

            // Test toggling favorite on (isFav = false -> adds to DB)
            viewModel.onToggleFavorite(entity, false)
            val finalState = awaitItem() as HomeUiState.Success
            assertEquals(true, finalState.carousels[0].items[0].isFavorite)
        }
    }

    @Test
    fun testHomeViewModelErrorState() = runTest {
        val errorRepo = FakeErrorHomeRepository()
        val favRepo = FakeFavoritesRepository()
        val playRepo = FakePlaybackRepository()

        val viewModel = HomeViewModel(
            GetHomeCarouselsUseCase(errorRepo),
            ObserveFavoritesUseCase(favRepo),
            ObserveResumePositionsUseCase(playRepo),
            ToggleFavoriteUseCase(favRepo)
        )

        viewModel.uiState.test {
            val itemState = awaitItem()
            val errorState = if (itemState is HomeUiState.Loading) {
                awaitItem() as HomeUiState.Error
            } else {
                itemState as HomeUiState.Error
            }
            assertEquals("Failed to load carousels", errorState.message)
        }
    }
}
