package io.groovin.librarysample

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey

private data class MenuItem(val title: String, val description: String, val route: NavKey)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(onNavigate: (NavKey) -> Unit) {
    val menuItems = listOf(
        MenuItem("BottomSheet", "Article reader with comments bottom sheet demo", BottomSheetRoute),
        MenuItem("CollapsingToolBar", "Scrollable collapsing toolbar with movie list", CollapsingToolBarRoute),
        MenuItem("ExpandableBox", "Car detail screen with expandable bottom panel", ExpandableBoxRoute),
        MenuItem("EncryptHelper", "AES-GCM encryption / decryption demo", EncryptHelperRoute),
        MenuItem("PermX", "Runtime permission request demo", PermXRoute),
        MenuItem("LogMeow Interceptor", "Retrofit API call with network interceptor demo", LogMeowInterceptorRoute),
        MenuItem("Ktor Demo", "Ktor HTTP client API call demo", KtorDemoRoute),
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Library Sample", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(menuItems) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(item.route) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = item.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.description,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
