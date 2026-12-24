package com.kenji.libs.updater.ui

import com.kenji.libs.updater.core.AppUpdate
import com.kenji.libs.updater.core.UpdatePolicy

internal data class UpdateState(
    val pendingUpdate: AppUpdate? = null
)

internal sealed interface UpdateAction {
    data object Dismiss : UpdateAction
    data object Never : UpdateAction
    data class Update(val appUpdate: AppUpdate) : UpdateAction
    data class AlwaysUpdate(val appUpdate: AppUpdate) : UpdateAction
    data object PermissionResult : UpdateAction
}

internal sealed interface UpdateEffect {
    data class PolicyChanged(val policy: UpdatePolicy) : UpdateEffect
    data object RequestInstallPermission : UpdateEffect
}
