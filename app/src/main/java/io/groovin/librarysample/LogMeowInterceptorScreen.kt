package io.groovin.librarysample

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import io.groovin.librarysample.api.NetworkClient
import io.groovin.librarysample.api.data.UserResult
import io.groovin.librarysample.api.ktor.KtorNetworkClient
import io.groovin.librarysample.api.retrofit.RetrofitNetworkClient
import kotlinx.coroutines.launch

// ─── Entry Points ─────────────────────────────────────────────────────────────

@Composable
fun LogMeowInterceptorRetrofitScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val networkClient = remember { RetrofitNetworkClient(context) }
    NetworkDemoScreen(
        title = "LogMeow Interceptor",
        networkClient = networkClient,
        onBack = onBack
    )
}

@Composable
fun LogMeowInterceptorKtorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val networkClient = remember { KtorNetworkClient(context) }
    NetworkDemoScreen(
        title = "Ktor Demo",
        networkClient = networkClient,
        onBack = onBack
    )
}

// ─── State ────────────────────────────────────────────────────────────────────

private sealed class UserState {
    data object Idle : UserState()
    data object Loading : UserState()
    data class Success(val user: UserResult) : UserState()
    data class Error(val message: String) : UserState()
}

// ─── Shared Screen ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NetworkDemoScreen(
    title: String,
    networkClient: NetworkClient,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var state by remember { mutableStateOf<UserState>(UserState.Idle) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            fun fetchUser(gender: String?) {
                scope.launch {
                    state = UserState.Loading
                    state = runCatching { networkClient.fetchUser(gender) }
                        .fold(
                            onSuccess = { UserState.Success(it) },
                            onFailure = { UserState.Error(it.message ?: "Unknown error") }
                        )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { fetchUser(null) }, modifier = Modifier.weight(1f)) {
                    Text("Random")
                }
                Button(onClick = { fetchUser("female") }, modifier = Modifier.weight(1f)) {
                    Text("Female")
                }
                Button(onClick = { fetchUser("male") }, modifier = Modifier.weight(1f)) {
                    Text("Male")
                }
            }

            when (val s = state) {
                is UserState.Idle -> Unit

                is UserState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is UserState.Success -> {
                    UserCard(user = s.user)
                }

                is UserState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Error: ${s.message}",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            if (state is UserState.Success) {
                val user = (state as UserState.Success).user
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        scope.launch {
                            runCatching { networkClient.registerUser(user) }
                                .fold(
                                    onSuccess = { Toast.makeText(context, "Register Successful", Toast.LENGTH_SHORT).show() },
                                    onFailure = { Toast.makeText(context, "Register Failed", Toast.LENGTH_SHORT).show() }
                                )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Register")
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ─── User Card ────────────────────────────────────────────────────────────────

@Composable
private fun UserCard(user: UserResult) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = user.picture.large,
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = "${user.name.title}. ${user.name.first} ${user.name.last}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${user.gender.replaceFirstChar { it.uppercase() }} · ${user.nat}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))

            UserInfoRow("Email", user.email)
            UserInfoRow("Phone", user.phone)
            UserInfoRow("Cell", user.cell)
            UserInfoRow(
                "Location",
                "${user.location.street.number} ${user.location.street.name}, " +
                        "${user.location.city}, ${user.location.state}"
            )
            UserInfoRow("Country", "${user.location.country} (${user.location.postcode})")
            UserInfoRow("Age", "${user.dob.age} years old")
            UserInfoRow("Registered", "${user.registered.age} years ago")
        }
    }
}

@Composable
private fun UserInfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.35f)
            )
            Text(
                text = value,
                fontSize = 13.sp,
                modifier = Modifier.weight(0.65f)
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
    }
}
