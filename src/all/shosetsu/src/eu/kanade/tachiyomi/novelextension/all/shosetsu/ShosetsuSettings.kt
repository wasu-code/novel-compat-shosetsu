package eu.kanade.tachiyomi.novelextension.all.shosetsu

import android.app.AlertDialog
import android.content.Context
import androidx.preference.Preference
import eu.kanade.tachiyomi.source.NovelSource
import eu.kanade.tachiyomi.source.model.Page
import kuchihige.extensionfactory.ExtensionListAdapter
import kuchihige.extensionfactory.ExtensionListFilters
import kuchihige.extensionfactory.FactorySettingsScreen
import kuchihige.extensionfactory.FactorySettingsSource
import kuchihige.extensionfactory.ExtensionState
import kuchihige.extensionfactory.FilterKey
import kuchihige.extensionfactory.LoadedRepo
import kuchihige.extensionfactory.runExtensionAction
import kuchihige.extensionfactory.setExtensionState
import kuchihige.extensionfactory.setManageDialog

class ShosetsuSettings : FactorySettingsSource<ShosetsuExtension>(), NovelSource {
    override val id: Long = ID

    // `!` character to pin it to the top of the list
    override val name: String = "! 书 Shosetsu Settings"

    override val adapter: ExtensionListAdapter<ShosetsuExtension> = object : ExtensionListAdapter<ShosetsuExtension> {
        override suspend fun load(repoUrl: String): LoadedRepo<ShosetsuExtension> {
            val repo = RepositoryManager.getRepo(repoUrl)
            val extensions = repo.extensions.map { ShosetsuExtension.fromRemote(it, repoUrl) }
            return LoadedRepo(extensions) {
                repo.libraries.forEach { lib ->
                    ExtensionManager.downloadLibrary(repoUrl, lib.name, lib.version)
                }
            }
        }

        override fun nameOf(ext: ShosetsuExtension) = ext.name
        override fun langOf(ext: ShosetsuExtension) = ext.lang
        override fun hasUpdate(ext: ShosetsuExtension) = ext.hasUpdate
        override fun isInstalled(ext: ShosetsuExtension) = ext.isInstalled

        override fun orphaned(): List<ShosetsuExtension> = ExtensionRegistry.orphaned().toList()

        override fun createPreference(
            context: Context,
            ext: ShosetsuExtension,
            repoUrl: String,
            filters: ExtensionListFilters,
        ): Preference = createExtensionPreference(context, ext, filters[ShowId])
    }

    override fun buildScreen(ui: FactorySettingsScreen) {
        ui.addInfo(
            summary = """Extensions that rely on injecting scripts/styles may require enabling "Enable embedded CSS" and "Enable embedded JS" in reader settings for full compatibility""",
            onClick = { ctx ->
                AlertDialog.Builder(ctx)
                    .setMessage(
                        """
                        1. Open any chapter.
                        2. Click on ⚙️ icon on the bottom bar.
                        3. Navigate to the last tab.
                        4. Enable "☑️ Enable embedded CSS"
                            and       "☑️ Enable embedded JS"
                        """.trimIndent(),
                    )
                    .show()
            },
        )

        ui.addReposField(
            summary = "Add URLs of repositories providing Shosetsu extensions",
            dialogMessage = "One per line",
        )
        ui.addCheckBoxFilter(
            key = ShowId,
            prefKey = "SHOW_ID",
            title = "Show IDs",
            summary = "Show extension IDs on the list",
        )

        ui.addFilterCategory("Limit the amount of extensions on the list")
        ui.addEnabledRepos("Enable/disable repositories to display extensions (and load libraries) from")
        ui.addLanguageFilter()

        ui.addSearch()
    }

    private fun createExtensionPreference(
        context: Context,
        ext: ShosetsuExtension,
        showId: Boolean,
    ): Preference = Preference(context).apply {
        title = ext.name
        summary = """
            ${ext.lang} • ${ext.getVersionString()} ${if (showId) " • 🆔 ${ext.id}" else ""}
        """.trimIndent()
        setExtensionState(ext.getState())

        setManageDialog(
            onInstall = {
                runExtensionAction(
                    action = { ExtensionManager.downloadExtension(ext) != null },
                    successState = ExtensionState.Installed,
                    onSuccess = { reloadHostExtensions() },
                )
            },
            onUninstall = {
                runExtensionAction(
                    action = { ExtensionManager.deleteExtension(ext) },
                    successState = ExtensionState.Removed,
                    onSuccess = { reloadHostExtensions() },
                )
            },
        )
    }

    override suspend fun fetchPageText(page: Page): String = throw UnsupportedOperationException("Not used")

    companion object {
        const val ID = 1774169168L

        /** Shosetsu-only filter: show extension IDs in the list. */
        private val ShowId = FilterKey(false)
    }
}
