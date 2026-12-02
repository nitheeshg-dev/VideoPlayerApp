package nith.daily.videoplayerapp.ui.home

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import nith.daily.videoplayerapp.data.CarouselItem
import nith.daily.videoplayerapp.data.CarouselSection
import nith.daily.videoplayerapp.data.SectionType
import nith.daily.videoplayerapp.data.local.db.FavouriteEntity
import nith.daily.videoplayerapp.navigation.AppRoute
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import videoplayerapp.shared.generated.resources.Res
import videoplayerapp.shared.generated.resources.ic_favorite
import videoplayerapp.shared.generated.resources.ic_favorite_unselect
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    onItemClick: (AppRoute.Player) -> Unit,
    homeViewModel: HomeViewModel = koinViewModel()
) {
    val state by homeViewModel.uiState.collectAsState()
    when (state) {
        HomeUiState.Loading -> {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(
                    strokeWidth = 4.dp,
                    color = Color.Cyan,
                    modifier = Modifier.size(50.dp)
                )
            }
        }

        is HomeUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Failed to load home content",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    println("nitheeshasasa ${(state as HomeUiState.Error).message}")
                    Text(
                        text = (state as HomeUiState.Error).message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is HomeUiState.Success -> {
            LazyColumn(
                Modifier.fillMaxSize().statusBarsPadding(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(
                    (state as HomeUiState.Success).carousels,
                    key = { it.railId ?: "" }) { section ->
                    println("nitheeshasasa > ${section.layoutType}")
                    when (section.layoutType) {
                        SectionType.HERO_BANNER -> Banner(section.items, onItemClick)
                        SectionType.LANDSCAPE -> Rail(
                            section,
                            16f / 9f,
                            240.dp,
                            onItemClick,
                            onFavoriteClick = { favInfo, isFav ->
                                homeViewModel.onToggleFavorite(favInfo, isFav)
                            })

                        SectionType.PORTRAIT -> Rail(
                            section,
                            2f / 3f,
                            140.dp,
                            onItemClick,
                            onFavoriteClick = { favInfo, isFav ->
                                homeViewModel.onToggleFavorite(favInfo, isFav)
                            })

                        SectionType.FAV_LANDSCAPE -> {
                            if (section.items.isNotEmpty()) {
                                Rail(
                                    section,
                                    16f / 9f,
                                    240.dp,
                                    onItemClick,
                                    onFavoriteClick = { favInfo, isFav ->
                                        homeViewModel.onToggleFavorite(favInfo, isFav)
                                    })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Banner(items: List<CarouselItem>, onClick: (AppRoute.Player) -> Unit) {
    if (items.isEmpty()) return

    val autoScrollEnabled = true
    val startPage = Int.MAX_VALUE / 2
    val pager = rememberPagerState(
        initialPage = startPage,
        pageCount = { Int.MAX_VALUE }
    )

    LaunchedEffect(autoScrollEnabled) {
        if (autoScrollEnabled) {
            while (true) {
                delay(3000.milliseconds)

                if (!pager.isScrollInProgress) {
                    pager.animateScrollToPage(
                        pager.currentPage + 1
                    )
                }
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            pager,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val item = items[page % items.size]
            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp)).clickable(
                        indication = LocalIndication.current,
                        interactionSource = remember { MutableInteractionSource() }) {
                        onClick(
                            AppRoute.Player(
                                videoId = item.id ?: "",
                                title = item.title ?: "",
                                streamUrl = item.streamUrl ?: "",
                                startPositionMs = item.resumePositionMs
                            )
                        )
                    }
            ) {
                AsyncImage(
                    item.imageUrl,
                    item.title,
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(0.7f)
                            )
                        )
                    )
                )
                Text(
                    item.title ?: "",
                    Modifier.align(Alignment.BottomStart).padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.Center) {
            repeat(items.size) { index ->
                val color =
                    if ((pager.currentPage % items.size) == index) Color.Magenta else Color.Gray
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp).size(8.dp).clip(
                        RoundedCornerShape(50)
                    ).background(color)
                )
            }
        }
    }
}

@Composable
private fun Rail(
    section: CarouselSection,
    ratio: Float,
    cardWidth: Dp,
    onClick: (AppRoute.Player) -> Unit,
    onFavoriteClick: (FavouriteEntity, Boolean) -> Unit
) {
    Column {
        Text(
            section.title ?: "",
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleMedium
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(section.items, key = { "${section.railId}_${it.id}" }) { item ->
                Column(
                    Modifier.width(cardWidth).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onClick(
                                AppRoute.Player(
                                    videoId = item.id ?: "",
                                    title = item.title ?: "",
                                    streamUrl = item.streamUrl ?: "",
                                    startPositionMs = item.resumePositionMs
                                )
                            )
                        })
                ) {
                    Box {
                        AsyncImage(
                            item.imageUrl, item.title,
                            Modifier.fillMaxWidth().aspectRatio(ratio)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Icon(
                            painter = painterResource(if (item.isFavorite)
                                Res.drawable.ic_favorite
                            else
                                Res.drawable.ic_favorite_unselect),
                            contentDescription = null,
                            modifier = Modifier.align(Alignment.TopEnd)
                                .offset(x = ((-6).dp), y = 2.dp).clickable(
                                    interactionSource = remember { MutableInteractionSource() },indication = null,
                                    onClick = {
                                        onFavoriteClick(FavouriteEntity(item.id ?: "", item.title?:"", item.imageUrl?:"", item.streamUrl?:""), item.isFavorite)
                                    }),
                            tint = Color.Unspecified
                        )
                    }

                    Text(
                        item.title ?: "",
                        Modifier.padding(top = 4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}