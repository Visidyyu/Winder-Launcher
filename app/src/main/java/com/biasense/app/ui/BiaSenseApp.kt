package com.biasense.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.biasense.app.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biasense.app.locale.AppLocale
import com.biasense.app.ui.text.LocalScrambleTick
import com.biasense.app.ui.screens.MainScreen
import com.biasense.app.ui.screens.RegistrationScreen
import com.biasense.app.ui.theme.BiaSenseTheme
import kotlinx.coroutines.delay

@Composable
fun BiaSenseApp() {
    val vm: AppViewModel = viewModel()
    val profile by vm.profile.collectAsStateWithLifecycle()
    var nickname by remember { mutableStateOf("") }

    LaunchedEffect(profile.registered) {
        if (!profile.registered) nickname = ""
    }

    val pickAvatar = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> uri?.let { vm.setAvatarUri(it.toString()) } }
    )

    val notifPerm = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(Unit) {
        delay(400)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val ctx = LocalContext.current
    var prevLanguage by remember { mutableStateOf<String?>(null) }
    var scrambleTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(profile.language) {
        AppLocale.applyFromPreferences(ctx, profile.language)
        if (prevLanguage != null && prevLanguage != profile.language) {
            scrambleTick++
        }
        prevLanguage = profile.language
    }

    CompositionLocalProvider(LocalScrambleTick provides scrambleTick) {
        BiaSenseTheme(themeMode = profile.theme) {
            if (!profile.registered) {
                RegistrationScreen(
                    nickname = nickname,
                    onNicknameChange = { nickname = it },
                    avatarUri = profile.avatarUri,
                    onPickAvatar = { pickAvatar.launch("image/*") },
                    onContinue = {
                        vm.register(
                            nickname.trim().ifBlank { ctx.getString(R.string.default_guest_name) },
                            profile.avatarUri
                        )
                    }
                )
            } else {
                MainScreen(vm)
            }
        }
    }
}
