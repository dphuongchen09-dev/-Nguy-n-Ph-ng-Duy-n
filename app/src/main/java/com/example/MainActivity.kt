package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.configureAppCheck
import com.example.auth.signOut
import com.example.data.AiGraderRepository
import com.example.data.IeltsFirestoreRepository
import com.example.data.ThemePreferencesRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainShell
import com.example.ui.theme.IeltsForecastTheme
import com.example.ui.viewmodel.IeltsViewModel
import com.example.ui.viewmodel.MainDestination
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            IeltsForecastApp()
        }
    }
}

@Composable
fun IeltsForecastApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeRepo = remember(context) { ThemePreferencesRepository(context) }
    val darkOverride by themeRepo.isDarkModeFlow.collectAsStateWithLifecycle(initialValue = null)
    val isDarkMode = darkOverride ?: isSystemInDarkTheme()

    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    IeltsForecastTheme(darkTheme = isDarkMode) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                isDarkMode = isDarkMode,
                onToggleTheme = {
                    scope.launch { themeRepo.setDarkMode(!isDarkMode) }
                },
                onAuthSuccess = { }
            )
        } else {
            val uid = user.uid
            key(uid) {
                val ieltsViewModel: IeltsViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            IeltsViewModel(
                                firestoreRepository = IeltsFirestoreRepository(db),
                                aiGraderRepository = AiGraderRepository(),
                                currentUserId = uid
                            )
                        }
                    }
                )

                val destination by ieltsViewModel.destination.collectAsStateWithLifecycle()
                BackHandler(enabled = destination != MainDestination.HOME) {
                    ieltsViewModel.navigateTo(MainDestination.HOME)
                }

                val credentialManager = remember(context) { CredentialManager.create(context) }
                MainShell(
                    viewModel = ieltsViewModel,
                    isDarkMode = isDarkMode,
                    onToggleTheme = {
                        scope.launch { themeRepo.setDarkMode(!isDarkMode) }
                    },
                    onSignOut = {
                        signOut(credentialManager, scope)
                    }
                )
            }
        }
    }
}
