package io.groovin.librarysample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.groovin.librarysample.ui.theme.LibrarySampleTheme
import kotlinx.serialization.Serializable

@Serializable data object MainRoute : NavKey
@Serializable data object BottomSheetRoute : NavKey
@Serializable data object CollapsingToolBarRoute : NavKey
@Serializable data object ExpandableBoxRoute : NavKey
@Serializable data object EncryptHelperRoute : NavKey
@Serializable data object PermXRoute : NavKey
@Serializable data object LogMeowInterceptorRoute : NavKey
@Serializable data object KtorDemoRoute : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LibrarySampleTheme {
                val backStack = rememberNavBackStack(MainRoute)
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                    predictivePopTransitionSpec = { fadeIn() togetherWith fadeOut() },
                    entryProvider = entryProvider {
                        entry<MainRoute> {
                            MainScreen(onNavigate = { backStack.add(it) })
                        }
                        entry<BottomSheetRoute> {
                            BottomSheetScreen(onBack = { backStack.removeLastOrNull() })
                        }
                        entry<CollapsingToolBarRoute> {
                            CollapsingToolBarScreen(onBack = { backStack.removeLastOrNull() })
                        }
                        entry<ExpandableBoxRoute> {
                            ExpandableBoxScreen(onBack = { backStack.removeLastOrNull() })
                        }
                        entry<EncryptHelperRoute> {
                            EncryptHelperScreen(onBack = { backStack.removeLastOrNull() })
                        }
                        entry<PermXRoute> {
                            PermXScreen(onBack = { backStack.removeLastOrNull() })
                        }
                        entry<LogMeowInterceptorRoute> {
                            LogMeowInterceptorRetrofitScreen(onBack = { backStack.removeLastOrNull() })
                        }
                        entry<KtorDemoRoute> {
                            LogMeowInterceptorKtorScreen(onBack = { backStack.removeLastOrNull() })
                        }
                    }
                )
            }
        }
    }
}
