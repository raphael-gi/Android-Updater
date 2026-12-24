package com.kenji.libs.updater.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kenji.libs.updater.core.AppUpdate
import com.kenji.libs.updater.core.Version

@Composable
internal fun UpdateDialog(appUpdate: AppUpdate, onAction: (UpdateAction) -> Unit) {
    BasicAlertDialog(onDismissRequest = { onAction(UpdateAction.Dismiss) }) {
        UpdateDialogContent(appUpdate, onAction)
    }
}

@Composable
private fun UpdateDialogContent(
    appUpdate: AppUpdate,
    onAction: (UpdateAction) -> Unit,
    initialShowDetails: Boolean = false
) {
    var alwaysUpdate by rememberSaveable { mutableStateOf(false) }
    var showDetails by rememberSaveable { mutableStateOf(initialShowDetails) }

    Surface(
        shape = AlertDialogDefaults.shape,
        color = AlertDialogDefaults.containerColor,
        tonalElevation = AlertDialogDefaults.TonalElevation
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Icon(
                painter = painterResource(R.drawable.updater_system_update),
                contentDescription = null,
                tint = AlertDialogDefaults.iconContentColor,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                text = stringResource(R.string.updater_update_available),
                style = MaterialTheme.typography.headlineSmall,
                color = AlertDialogDefaults.titleContentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 16.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(
                        R.string.updater_update_version_ready,
                        appUpdate.version.toString()
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlertDialogDefaults.textContentColor
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = alwaysUpdate,
                            role = Role.Checkbox,
                            onValueChange = { alwaysUpdate = it }
                        )
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(checked = alwaysUpdate, onCheckedChange = null)
                    Text(
                        text = stringResource(R.string.updater_update_always_automatically),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlertDialogDefaults.textContentColor,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }

                Column {
                    val arrowRotation by animateFloatAsState(if (showDetails) 180f else 0f)

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showDetails = !showDetails }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.updater_update_more_details),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            painter = painterResource(R.drawable.updater_expand_more),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(arrowRotation)
                        )
                    }

                    AnimatedVisibility(visible = showDetails) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.updater_update_details),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.updater_update_never),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clickable(role = Role.Button) { onAction(UpdateAction.Never) }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            ) {
                TextButton(onClick = { onAction(UpdateAction.Dismiss) }) {
                    Text(stringResource(R.string.updater_update_not_now))
                }
                TextButton(
                    onClick = {
                        onAction(
                            if (alwaysUpdate) UpdateAction.AlwaysUpdate(appUpdate)
                            else UpdateAction.Update(appUpdate)
                        )
                    }
                ) {
                    Text(stringResource(R.string.updater_update))
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewUpdateDialog() {
    UpdateDialogContent(
        appUpdate = AppUpdate(version = Version.parse("1.2.0"), downloadURL = ""),
        onAction = {}
    )
}

@Preview
@Composable
private fun PreviewUpdateDialogDetails() {
    UpdateDialogContent(
        appUpdate = AppUpdate(version = Version.parse("1.2.0"), downloadURL = ""),
        onAction = {},
        initialShowDetails = true
    )
}
