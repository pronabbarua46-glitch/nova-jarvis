package com.nova.jarvis.ui.components

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.nova.jarvis.R

/** Generic approval dialog. Sensitive actions must pass through here. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText) } }
    )
}

/**
 * Permission flow: explain first, then ask Android only if the user taps Allow.
 * Returns a function that starts the flow. Nothing is requested at app start.
 */
@Composable
fun rememberPermissionRequest(
    permission: String,
    title: String,
    message: String,
    onResult: (Boolean) -> Unit
): () -> Unit {
    val context = LocalContext.current
    var showExplanation by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onResult(it)
    }

    if (showExplanation) {
        ConfirmDialog(
            title = title,
            message = message,
            confirmText = stringResource(R.string.allow),
            dismissText = stringResource(R.string.cancel),
            onConfirm = {
                showExplanation = false
                launcher.launch(permission)
            },
            onDismiss = {
                showExplanation = false
                onResult(false)
            }
        )
    }

    return {
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            onResult(true)
        } else {
            showExplanation = true
        }
    }
}
