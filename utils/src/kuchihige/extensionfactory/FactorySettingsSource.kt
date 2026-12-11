package kuchihige.extensionfactory

import android.content.Intent
import androidx.core.net.toUri
import androidx.preference.PreferenceScreen
import keiyoushi.utils.applicationContext

/**
 * Base class for a "browse repos and install extensions" settings source.
 *
 * To add a new format, subclass it and provide:
 *  1. [adapter]: how to load a repo and build a row (see [ExtensionListAdapter]).
 *  2. [buildScreen]: which preferences/filters to show, using the `add...` methods of
 *     [FactorySettingsScreen] (plus [FactorySettingsScreen.bindFilter] for custom ones).
 *
 * ```
 * class MyFormatSettings : ExtensionSettingsSource<MyExt>() {
 *     override val id = ID
 *     override val name = "! MyFormat Settings"
 *     override val adapter = MyAdapter()
 *
 *     override fun buildScreen(ui: ExtensionSettingsScreen) {
 *         ui.addReposField("Add repo URLs", "One per line")
 *         ui.addCheckBoxFilter(HideNsfw, "HIDE_NSFW", "Hide NSFW", "Hide NSFW extensions")
 *         ui.addLanguageFilter()
 *         ui.addSearch()
 *     }
 * }
 * ```
 */
abstract class FactorySettingsSource<T> : SettingsSource() {
    protected abstract val adapter: ExtensionListAdapter<T>

    protected abstract fun buildScreen(ui: FactorySettingsScreen)

    protected open val logTag: String
        get() = this::class.java.simpleName

    /**
     * Prompt host app to reload all extensions.
     * That will make newly installed or removed extensions appear in the host app without app restart.
     */
    protected fun reloadHostExtensions() {
        val applicationId = applicationContext.packageName // theoretically should be BuildConfig.APPLICATION_ID of host app
        val extensionPackageName = this::class.java.`package`?.name

        val intent = Intent("$applicationId.ACTION_EXTENSION_REPLACED")
        intent.data = "package:$extensionPackageName".toUri()
        intent.`package` = applicationContext.packageName
        applicationContext.sendBroadcast(intent)
    }

    final override fun setupPreferenceScreen(screen: PreferenceScreen) {
        // remove prefs added by host app, we don't need them for this dummy source
        screen.removeAll()

        val renderer = ExtensionListRenderer(adapter, logTag)
        val ui = FactorySettingsScreen(screen) { renderer.render(screen, it) }
        buildScreen(ui)
        ui.start()
    }
}
