package pl.golem.mynews.screen.topheadlines

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.byUnicodePattern
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import pl.golem.mynews.ShareManager
import pl.golem.mynews.component.ArticleWidget
import pl.golem.mynews.helpers.ScreenUiState
import pl.golem.mynews.navigation.UserRoute
import pl.golem.mynews.navigation.WebViewRoute
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopHeadlinesScreen(
    backstack: SnapshotStateList<Any>

) {
    val scope = rememberCoroutineScope()
    val viewModel = koinViewModel<TopHeadlinesViewModel>()
    val searchBarState = rememberSearchBarState()
    val query = viewModel.query.collectAsState()

    val data = viewModel.data.collectAsState()
    val selectedCategory = viewModel.selectedCategory.collectAsState()

    val dataListState = rememberLazyListState()

    val uiState = viewModel.screenUiState.collectAsState()
    val refreshState = rememberPullToRefreshState()

    val shareManager: ShareManager = koinInject()

    LaunchedEffect(dataListState.canScrollForward) {
        if (!dataListState.canScrollForward && uiState.value == ScreenUiState.IDLE) {
            viewModel.tryFetchingData(ScreenUiState.LOADING_PAGE)
        }
    }

    Scaffold(
        topBar = {
            AppBarWithSearch(
                state = searchBarState,
                inputField = {
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = query.value,
                        onValueChange = { input ->
                            viewModel.updateQuery(input)
                        },
                        shape = CircleShape,
                        trailingIcon = {
                            if (query.value.isNotBlank())
                                Icon(
                                    modifier = Modifier.clickable {
                                        viewModel.updateQuery("")
                                    },
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search bar"
                                )
                        },
                        maxLines = 1,
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent
                        )
                    )
                },
                actions = {
                    Box(
                        modifier = Modifier.size(48.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                            .clickable {
                                backstack.add(UserRoute)
                            }
                    ) {
                        //TODO("ADD USER PHOTO")
                    }

                }
            )
        }
    ) { paddingValues ->

        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            SecondaryScrollableTabRow(
                selectedTabIndex = viewModel.categories.indexOf(selectedCategory.value),
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                indicator = {},
                divider = {}
            ) {
                viewModel.categories.forEach { category ->
                    Surface(
                        modifier = Modifier.padding(horizontal = 5.dp),
                        shape = CircleShape,
                        shadowElevation = 1.dp,
                        color = if (selectedCategory.value == category)
                            Color.Gray
                        else
                            Color.White,
                        onClick = {
                            viewModel.setCategory(category)
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(
                                    minHeight = 40.dp,
                                    minWidth = 40.dp
                                )
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = category)
                        }
                    }
                }
            }
            PullToRefreshBox(
                isRefreshing = uiState.value == ScreenUiState.REFRESH,
                onRefresh = {
                    scope.launch {
                        viewModel.tryFetchingData(ScreenUiState.REFRESH)
                    }
                },
                modifier = Modifier.fillMaxWidth().weight(1f),
                state = refreshState
            ) {
                if (data.value.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nothing to show")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = dataListState,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(data.value) { article ->
                            val dateTime = Instant.parse(article.publishedAt).format(
                                DateTimeComponents.Format {
                                    year(Padding.SPACE)
                                    chars("-")
                                    monthNumber(Padding.ZERO)
                                    chars("-")
                                    day(Padding.ZERO)
                                    chars(" ")
                                    hour(Padding.ZERO)
                                    chars(":")
                                    minute(Padding.ZERO)
                                    chars(":")
                                    second()
                                }
                            )
                            ArticleWidget(
                                article.source.name,
                                article.image,
                                article.title,
                                article.description,
                                dateTime,
                                {
                                    viewModel.saved(article.id)
                                },
                                { isSaved ->
                                    scope.launch {
                                        if (isSaved)
                                            viewModel.remove(article.id)
                                        else
                                            viewModel.save(article)
                                    }
                                },
                                {
                                    shareManager.share(article.url)
                                },
                                {
                                    backstack.add(WebViewRoute(article.url))
                                }
                            )
                        }
                    }
                }
            }
        }

    }

}