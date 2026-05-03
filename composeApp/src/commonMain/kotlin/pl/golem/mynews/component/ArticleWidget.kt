package pl.golem.mynews.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import pl.golem.mynews.navigation.WebViewRoute

@Composable
fun ArticleWidget(
    author: String,
    imageUrl: String,
    title: String,
    description: String,
    publishedAt: String,
    isSaved: suspend () -> Boolean,
    onSave: (Boolean) -> Unit,
    onShare: () -> Unit,
    onClick: () -> Unit
) {
    val saved = remember {
        mutableStateOf(false)
    }

    LaunchedEffect(saved.value) {
        saved.value = isSaved()
    }
    Surface(
        shadowElevation = 1.dp,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    modifier = Modifier,
                    text = author,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Box(
                Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = imageUrl,
                    contentDescription = description
                )
            }
            Text(
                modifier = Modifier.padding(10.dp),
                text = title
            )
            Text(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 10.dp),
                textAlign = TextAlign.End,
                text = publishedAt,
                style = MaterialTheme.typography.bodySmall
            )

            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    10.dp,
                    Alignment.End
                )
            ) {
                Icon(
                    modifier = Modifier.size(48.dp)
                        .clickable(onClick = {
                            onSave(saved.value)
                            saved.value = !saved.value
                        }),
                    imageVector = if (saved.value)
                        Icons.Default.BookmarkAdded
                    else Icons.Default.BookmarkBorder,
                    contentDescription = "Save"
                )
                Icon(
                    modifier = Modifier.size(48.dp)
                        .clickable(onClick = onShare),
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share"
                )
            }
        }
    }
}