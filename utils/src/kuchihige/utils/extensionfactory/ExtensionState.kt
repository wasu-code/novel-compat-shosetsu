package kuchihige.utils.extensionfactory

import androidx.annotation.DrawableRes

/** Visual state of an extension row. Each state knows its own icon. */
sealed class ExtensionState(@DrawableRes val iconRes: Int) {
    /** In process of (un)installing the extension */
    object Processing : ExtensionState(android.R.drawable.stat_notify_sync)
    /** Extension is available to download */
    object Available : ExtensionState(android.R.drawable.presence_invisible)
    /** Extension is installed */
    object Installed : ExtensionState(android.R.drawable.presence_online)
    /** Extension is installed and remote repo offers a higher version */
    object UpdatePending : ExtensionState(android.R.drawable.presence_away)
    /** Extension is installed but do not appear in a repository associated with it */
    object Orphaned : ExtensionState(android.R.drawable.presence_busy)
    /** Operation taken on the extension failed */
    object OperationFailed : ExtensionState(android.R.drawable.ic_popup_disk_full)
    /** Extension was just removed */
    object Removed : ExtensionState(android.R.drawable.presence_offline)
}
