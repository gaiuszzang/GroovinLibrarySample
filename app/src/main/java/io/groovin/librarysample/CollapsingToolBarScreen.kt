package io.groovin.librarysample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.groovin.collapsingtoolbar.CollapsingOption
import io.groovin.collapsingtoolbar.CollapsingToolBarLayout
import io.groovin.collapsingtoolbar.rememberCollapsingToolBarState

data class Movie(val title: String, val genre: String, val rating: Float)

val sampleMovies = listOf(
    Movie("The Shawshank Redemption", "Drama", 9.3f),
    Movie("The Godfather", "Crime", 9.2f),
    Movie("The Dark Knight", "Action", 9.0f),
    Movie("Schindler's List", "Biography", 9.0f),
    Movie("The Lord of the Rings: The Return of the King", "Fantasy", 9.0f),
    Movie("Pulp Fiction", "Crime", 8.9f),
    Movie("Forrest Gump", "Drama", 8.8f),
    Movie("Inception", "Sci-Fi", 8.8f),
    Movie("The Matrix", "Sci-Fi", 8.7f),
    Movie("Interstellar", "Sci-Fi", 8.7f),
    Movie("Goodfellas", "Crime", 8.7f),
    Movie("The Silence of the Lambs", "Thriller", 8.6f),
    Movie("Spirited Away", "Animation", 8.6f),
    Movie("Parasite", "Thriller", 8.5f),
    Movie("The Lion King", "Animation", 8.5f),
    Movie("Gladiator", "Action", 8.5f),
    Movie("Whiplash", "Drama", 8.5f),
    Movie("The Prestige", "Mystery", 8.5f),
    Movie("No Country for Old Men", "Crime", 8.2f),
    Movie("Django Unchained", "Western", 8.4f),
    Movie("Your Name", "Animation", 8.4f),
    Movie("The Wolf of Wall Street", "Biography", 8.2f),
    Movie("Oppenheimer", "Biography", 8.3f),
    Movie("Dune", "Sci-Fi", 8.0f),
    Movie("Mad Max: Fury Road", "Action", 8.1f),
    Movie("La La Land", "Musical", 8.0f),
    Movie("Everything Everywhere All at Once", "Sci-Fi", 7.8f),
    Movie("John Wick", "Action", 7.4f),
    Movie("Barbie", "Comedy", 6.9f),
    Movie("Avatar: The Way of Water", "Sci-Fi", 7.6f),
)

@Composable
fun CollapsingToolBarScreen(onBack: () -> Unit) {
    val toolBarState = rememberCollapsingToolBarState(
        toolBarMaxHeight = 280.dp,
        toolBarMinHeight = 56.dp,
        collapsingOption = CollapsingOption.EnterAlwaysCollapsed
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        CollapsingToolBarLayout(
            state = toolBarState,
            toolbar = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    val titleFontSize = (18f + (26f - 18f) * (1f - collapsedInfo.progress)).sp
                    Text(
                        text = "MovieList",
                        fontSize = titleFontSize,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            },
            content = {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(sampleMovies) { movie ->
                        MovieItem(movie)
                        HorizontalDivider()
                    }
                }
            }
        )
    }
}

@Composable
private fun MovieItem(movie: Movie) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movie.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = movie.genre,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "★ ${movie.rating}",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
