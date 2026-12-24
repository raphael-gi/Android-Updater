package com.kenji.libs.updater.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kenji.libs.updater.core.APKUpdater
import com.kenji.libs.updater.core.UpdatePolicy
import kotlin.collections.get

@Composable
fun UpdateHandler(
    updater: APKUpdater,
    policy: UpdatePolicy,
    onPolicyChange: (UpdatePolicy) -> Unit
) {
    val vm = viewModel { UpdateViewModel(checkNotNull(this[APPLICATION_KEY]), updater, policy) }

    val state by vm.state.collectAsStateWithLifecycle()

    val packageName = LocalContext.current.packageName

    val permissionLauncher = rememberLauncherForActivityResult(StartActivityForResult()) {
        vm.onAction(UpdateAction.PermissionResult)
    }

    val currentOnPolicyChange by rememberUpdatedState(onPolicyChange)

    LaunchedEffect(Unit) {
        vm.effect.collect { effect ->
            when (effect) {
                is UpdateEffect.PolicyChanged -> currentOnPolicyChange(effect.policy)
                UpdateEffect.RequestInstallPermission -> permissionLauncher.launch(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        "package:$packageName".toUri()
                    )
                )
            }
        }
    }

    state.pendingUpdate?.let { pendingUpdate ->
        UpdateDialog(pendingUpdate, vm::onAction)
    }
}
