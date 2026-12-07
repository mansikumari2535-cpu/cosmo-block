package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AccountSession
import com.example.data.AuthRepository
import com.example.data.CosmoRepository
import com.example.data.local.CosmoDatabase
import com.example.ui.AuthScreen
import com.example.ui.GameScreen
import com.example.ui.MainMenuScreen
import com.example.ui.theme.CosmoBlockTheme
import com.example.ui.theme.CosmoCyan
import com.example.ui.theme.SpaceVoid
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CosmoViewModel
import kotlinx.coroutines.launch

private sealed interface SessionGate {
    data object Loading : SessionGate
    data object Unauthenticated : SessionGate
    data class Authenticated(val session: AccountSession) : SessionGate
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CosmoBlockTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val db = remember(context) { CosmoDatabase.getInstance(context) }
    val dao = remember(db) { db.cosmoDao() }
    val authRepository = remember(context, dao) { AuthRepository(context, dao) }
    val scope = rememberCoroutineScope()

    val sessionGate by remember(authRepository) {
        kotlinx.coroutines.flow.flow {
            emit(SessionGate.Loading)
            authRepository.currentSessionFlow.collect { session ->
                emit(if (session == null) SessionGate.Unauthenticated else SessionGate.Authenticated(session))
            }
        }
    }.collectAsStateWithLifecycle(initialValue = SessionGate.Loading)

    when (val gate = sessionGate) {
        SessionGate.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SpaceVoid),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CosmoCyan)
            }
        }
        SessionGate.Unauthenticated -> {
            AuthScreen(
                authRepository = authRepository,
                onAuthenticated = {}
            )
        }
        is SessionGate.Authenticated -> {
            val session = gate.session
            key(session.accountId) {
                CosmoAuthenticatedRoot(
                    session = session,
                    cosmoRepository = remember(dao) { CosmoRepository(dao) },
                    onLogoutRequested = { vm ->
                        scope.launch {
                            vm.flushBeforeLogout()
                            authRepository.logout()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CosmoAuthenticatedRoot(
    session: AccountSession,
    cosmoRepository: CosmoRepository,
    onLogoutRequested: (CosmoViewModel) -> Unit
) {
    val viewModel: CosmoViewModel = viewModel(
        key = "account_${session.accountId}",
        factory = viewModelFactory {
            initializer {
                CosmoViewModel(
                    repository = cosmoRepository,
                    accountId = session.accountId,
                    username = session.username
                )
            }
        }
    )

    val context = LocalContext.current
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val savedWorlds by viewModel.savedWorlds.collectAsStateWithLifecycle()
    val selectedWorldId by viewModel.selectedWorldId.collectAsStateWithLifecycle()

    DisposableEffect(screen, context) {
        val activity = context.findActivity()
        if (activity != null) {
            activity.requestedOrientation = if (screen == AppScreen.GAMEPLAY) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
        onDispose {
            if (screen == AppScreen.GAMEPLAY) {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    when (screen) {
        AppScreen.MAIN_MENU -> MainMenuScreen(
            profile = profile,
            savedWorlds = savedWorlds,
            selectedWorldId = selectedWorldId,
            onSelectWorld = viewModel::selectWorld,
            onPlayWorld = { worldId, mode, planetId -> viewModel.playSavedWorld(worldId, mode, planetId) },
            onCreateWorld = { name, mode, optionalSeed, planetId, launch ->
                viewModel.createAndSaveWorld(name, mode, optionalSeed, planetId, launch)
            },
            onDeleteWorld = viewModel::deleteSavedWorld,
            onSelectCharacter = viewModel::selectCharacter,
            onSaveCustomCharacter = viewModel::saveCustomCharacter,
            onSaveSettings = viewModel::updateSettings,
            onLogout = { onLogoutRequested(viewModel) }
        )
        AppScreen.GAMEPLAY -> GameScreen(viewModel = viewModel)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
