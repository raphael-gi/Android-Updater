package com.kenji.libs.updater.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kenji.libs.updater.core.APKUpdater
import com.kenji.libs.updater.core.AppUpdate
import com.kenji.libs.updater.core.UpdatePolicy
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class UpdateViewModel(
    application: Application,
    private val updater: APKUpdater,
    policy: UpdatePolicy
) : AndroidViewModel(application) {
    private val context get() = getApplication<Application>()

    private val _state = MutableStateFlow(UpdateState())
    val state = _state.asStateFlow()

    private val _effect = Channel<UpdateEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (policy) {
                UpdatePolicy.ASK -> {
                    val appUpdate = updater.checkForUpdate(context)
                    _state.update { it.copy(pendingUpdate = appUpdate) }
                }

                UpdatePolicy.ALWAYS -> {
                    val appUpdate = updater.checkForUpdate(context)
                    if (appUpdate != null) {
                        install(appUpdate)
                    }
                }

                UpdatePolicy.NEVER -> Unit
            }
        }
    }

    fun onAction(action: UpdateAction) {
        when (action) {
            UpdateAction.Dismiss -> onDismiss()
            UpdateAction.Never -> onNever()
            is UpdateAction.Update -> onUpdate(action.appUpdate)
            is UpdateAction.AlwaysUpdate -> onAlwaysUpdate(action.appUpdate)
            UpdateAction.PermissionResult -> onPermissionResult()
        }
    }

    private fun onDismiss() {
        _state.update { it.copy(pendingUpdate = null) }
    }

    private fun onNever() {
        onDismiss()
        viewModelScope.launch { _effect.send(UpdateEffect.PolicyChanged(UpdatePolicy.NEVER)) }
    }

    private fun onUpdate(appUpdate: AppUpdate) {
        onDismiss()
        viewModelScope.launch { install(appUpdate) }
    }

    private fun onAlwaysUpdate(appUpdate: AppUpdate) {
        onDismiss()
        viewModelScope.launch {
            _effect.send(UpdateEffect.PolicyChanged(UpdatePolicy.ALWAYS))
            install(appUpdate)
        }
    }

    private suspend fun install(appUpdate: AppUpdate) {
        if (context.packageManager.canRequestPackageInstalls()) {
            updater.updateToNewestVersion(context, appUpdate)
        } else {
            _effect.send(UpdateEffect.RequestInstallPermission)
        }
    }

    private fun onPermissionResult() {
        if (context.packageManager.canRequestPackageInstalls()) {
            viewModelScope.launch {
                val appUpdate = updater.checkForUpdate(context)
                if (appUpdate != null) {
                    updater.updateToNewestVersion(context, appUpdate)
                }
            }
        }
    }
}
