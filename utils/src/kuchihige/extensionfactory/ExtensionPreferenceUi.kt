package kuchihige.extensionfactory

import android.R
import android.app.AlertDialog
import android.content.Context
import androidx.preference.Preference
import kuchihige.utils.launchIO
import kuchihige.utils.runOnMain

/** Disabled, non-interactive row used for "Loading…", "No extensions found", errors, etc. */
fun messagePreference(context: Context, title: String, summary: String? = null): Preference =
    Preference(context).apply {
        this.title = title
        if (summary != null) this.summary = summary
        isEnabled = false
    }

fun Preference.setExtensionState(state: ExtensionState) = setIcon(state.iconRes)

/**
 * Makes the row open the "Manage Extension" dialog (Install/Update, Uninstall).
 *
 * Before [onInstall]/[onUninstall] run, the row is disabled and shows the Processing icon.
 * The callback is responsible for eventually calling [finishExtensionAction] (or use
 * [runExtensionAction], which does it for you).
 */
fun Preference.setManageDialog(
    onInstall: Preference.() -> Unit,
    onUninstall: Preference.() -> Unit,
) {
    setOnPreferenceClickListener {
        AlertDialog.Builder(context)
            .setTitle("Manage Extension")
            .setIcon(R.drawable.ic_dialog_dialer)
            .setItems(arrayOf("Install/Update", "Uninstall")) { _, which ->
                isEnabled = false
                setExtensionState(ExtensionState.Processing)
                when (which) {
                    0 -> onInstall()
                    1 -> onUninstall()
                }
            }
            .show()
        true
    }
}

/** Re-enables the row and shows [successState], or the failure icon. Call on the main thread. */
fun Preference.finishExtensionAction(success: Boolean, successState: ExtensionState) {
    setExtensionState(if (success) successState else ExtensionState.OperationFailed)
    isEnabled = true
}

/**
 * Runs a blocking [action] off the main thread, then updates the row.
 * [onSuccess] runs on the main thread after the icon was updated (e.g. to reload the host app).
 */
fun Preference.runExtensionAction(
    action: () -> Boolean,
    successState: ExtensionState,
    onSuccess: () -> Unit = {},
) {
    launchIO {
        val success = try {
            action()
        } catch (_: Exception) {
            false
        }

        runOnMain {
            finishExtensionAction(success, successState)
            if (success) onSuccess()
        }
    }
}
