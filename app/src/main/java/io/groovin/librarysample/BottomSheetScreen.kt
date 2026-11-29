package io.groovin.librarysample

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.groovin.bottomsheet.BottomSheetBehavior
import io.groovin.bottomsheet.BottomSheetPopup
import kotlinx.coroutines.delay

private data class Comment(
    val author: String,
    val avatarColor: Long,
    val timeAgo: String,
    val body: String
)

private val sampleComments = listOf(
    Comment("Sophia Lee", 0xFFEF6C00, "2m", "This was such a refreshing read. The point about deliberate practice really resonated with me."),
    Comment("James Park", 0xFF1E88E5, "8m", "I've been doing the opposite for years and wondering why I never improved. Time to try this."),
    Comment("Mina Kim", 0xFF8E24AA, "15m", "Great article. The example in the third paragraph was a bit hard to follow though."),
    Comment("David Chen", 0xFF43A047, "32m", "Bookmarked. Will be coming back to this one."),
    Comment("Aria Patel", 0xFFE53935, "1h", "Disagree with the take on shipping fast — context matters way more than this article admits."),
    Comment("Leo Martinez", 0xFF00897B, "2h", "Reminds me of a Cal Newport piece. Has anyone else noticed the overlap?"),
    Comment("Hana Yoon", 0xFF6D4C41, "3h", "The closing line gave me chills. Thanks for writing this."),
    Comment("Noah Wright", 0xFF3949AB, "5h", "I shared this with my whole team this morning. Sparked a really good discussion."),
    Comment("Ella Thompson", 0xFFD81B60, "8h", "Could you write a follow-up on how this applies to design work specifically?"),
    Comment("Yuki Tanaka", 0xFF7CB342, "1d", "Short, dense, useful. Exactly what I needed today."),
)

private const val ArticleTitle = "The Quiet Discipline of Doing Less"
private const val ArticleSubtitle = "Why the most effective makers I know spend more time saying no than saying yes"
private const val ArticleAuthor = "Hannah Reeves"
private const val ArticleMeta = "May 8 · 6 min read"

private val articleParagraphs = listOf(
    "There is a particular kind of quiet that surrounds people who have decided what they are going to do with their attention. It is not the quiet of having nothing to say. It is the quiet of having already said no, repeatedly, to the things that were not the work.",
    "I used to mistake busyness for momentum. The calendar filled, the inbox refreshed, and I told myself the motion was meaning. It took a long stretch of working hard at the wrong things to learn that activity is not a substitute for direction.",
    "The makers I admire most have a kind of stubborn, almost rude relationship with their priorities. They miss meetings other people think are important. They drop threads other people think are urgent. And in exchange, they finish things that matter.",
    "What looks from the outside like discipline is, up close, mostly subtraction. They are not doing more than the rest of us. They are doing dramatically less, and the things they have chosen to keep are the things they have chosen to do well.",
    "If you are looking for a place to start, start with one question, asked honestly, about the next thing on your list: is this the work, or is this what is keeping me from the work? Most days the answer is uncomfortable. That is how you know to listen to it."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var liked by rememberSaveable { mutableStateOf(false) }
    var commentSheetVisible by rememberSaveable { mutableStateOf(false) }
    var tooltipVisible by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (tooltipVisible) {
            delay(4000)
            tooltipVisible = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Read", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            ArticleActionBar(
                liked = liked,
                tooltipVisible = tooltipVisible,
                onLikeClick = { liked = !liked },
                onCommentClick = {
                    tooltipVisible = false
                    commentSheetVisible = true
                },
                onShareClick = {
                    Toast.makeText(context, "Share it!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    ) { padding ->
        ArticleContent(modifier = Modifier.padding(padding))
    }

    if (commentSheetVisible) {
        BottomSheetPopup(
            behavior = remember { BottomSheetBehavior(draggable = false) },
            onDismissRequest = { commentSheetVisible = false }
        ) {
            CommentsSheetContent(onClose = { dismiss() })
        }
    }
}

@Composable
private fun ArticleContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "📰", fontSize = 72.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = ArticleTitle,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 34.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = ArticleSubtitle,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEF6C00)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "H",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.size(12.dp))
            Column {
                Text(
                    text = ArticleAuthor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = ArticleMeta,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(Modifier.height(20.dp))
        articleParagraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ArticleActionBar(
    liked: Boolean,
    tooltipVisible: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionItem(
                        label = "Like",
                        onClick = onLikeClick
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (liked) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    ActionItem(
                        label = "Comment",
                        onClick = onCommentClick
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Comment,
                            contentDescription = "Comment"
                        )
                    }
                    ActionItem(
                        label = "Share",
                        onClick = onShareClick
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share"
                        )
                    }
                }
            }
        }
        // Keep the tooltip outside Surface, which clips content to its shape.
        if (tooltipVisible) {
            CommentTooltip(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-44).dp)
            )
        }
    }
}

@Composable
private fun ActionItem(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        icon()
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CommentTooltip(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            shadowElevation = 4.dp
        ) {
            Text(
                text = "Tap to read what others are saying",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.inverseOnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .size(10.dp)
                .rotate(45f)
                .background(MaterialTheme.colorScheme.inverseSurface)
        )
    }
}

@Composable
private fun CommentsSheetContent(onClose: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.7f)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Comments (${sampleComments.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close"
                    )
                }
            }
            HorizontalDivider()
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(sampleComments) { comment ->
                    CommentRow(comment)
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentRow(comment: Comment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(comment.avatarColor)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = comment.author.first().toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.author,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = comment.timeAgo,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = comment.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
