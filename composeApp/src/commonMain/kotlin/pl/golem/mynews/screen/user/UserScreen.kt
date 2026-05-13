package pl.golem.mynews.screen.user

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.Padding
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import pl.golem.mynews.ShareManager
import pl.golem.mynews.component.ArticleWidget
import pl.golem.mynews.navigation.UserRoute
import pl.golem.mynews.navigation.WebViewRoute
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun UserScreen(
    backstack: SnapshotStateList<Any> = SnapshotStateList()
) {
    val viewModel = koinViewModel<UserViewModel>()
    val savedArticles = viewModel.savedArticles.collectAsState()
    val scope = rememberCoroutineScope()
    val lazyState = rememberLazyListState()
    val density = LocalDensity.current
    val current = remember {
        mutableStateOf(150.dp)
    }
    val anim = animateDpAsState(current.value)
    val shareManager: ShareManager = koinInject()

    LaunchedEffect(lazyState.scrollIndicatorState?.scrollOffset ?: 0) {
        with(density) {
            val offset = (lazyState.scrollIndicatorState?.scrollOffset ?: 0).toDp()
            current.value = (150.dp - offset).coerceIn(0.dp..150.dp)
        }

    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    Icon(
                        modifier = Modifier.clickable {
                            backstack.remove(UserRoute)
                        },
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Go back"
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(10.dp)
                    .height(anim.value)
            ) {
                Box(
                    modifier = Modifier.size(anim.value)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                ) {
                    //TODO("ADD USER PHOTO")
                }

                Column(
                    modifier = Modifier.weight(2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BasicText(
                        text = "Name Surname",
                        autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = 25.sp)
                    )
                    BasicText(
                        text = "test@test.test",
                        autoSize = TextAutoSize.StepBased(minFontSize = 1.sp, maxFontSize = 15.sp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                state = lazyState,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedArticles.value) { article ->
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
                            viewModel.isSaved(article)
                        },
                        { isSaved ->
                            scope.launch {
                            if (isSaved)
                                viewModel.remove(article)
                            else
                                viewModel.add(article)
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