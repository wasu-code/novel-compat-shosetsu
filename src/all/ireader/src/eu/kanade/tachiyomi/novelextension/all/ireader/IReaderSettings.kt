package eu.kanade.tachiyomi.novelextension.all.ireader

import android.content.Context
import androidx.preference.Preference
import eu.kanade.tachiyomi.novelextension.all.ireader.ExtensionManager.installExtension
import eu.kanade.tachiyomi.novelextension.all.ireader.ExtensionManager.uninstallExtension
import eu.kanade.tachiyomi.source.NovelSource
import eu.kanade.tachiyomi.source.model.Page
import kuchihige.utils.extensionfactory.ExtensionListAdapter
import kuchihige.utils.extensionfactory.ExtensionListFilters
import kuchihige.utils.extensionfactory.FactorySettingsScreen
import kuchihige.utils.extensionfactory.FactorySettingsSource
import kuchihige.utils.extensionfactory.ExtensionState
import kuchihige.utils.extensionfactory.LoadedRepo
import kuchihige.utils.extensionfactory.finishExtensionAction
import kuchihige.utils.extensionfactory.setExtensionState
import kuchihige.utils.extensionfactory.setManageDialog

class IReaderSettings : FactorySettingsSource<RepoExtension>(), NovelSource {
    override val id: Long = ID

    // `!` character to pin it to the top of the list
    override val name: String = "! IReader Settings"

    override val adapter: ExtensionListAdapter<RepoExtension> = object : ExtensionListAdapter<RepoExtension> {
        override suspend fun load(repoUrl: String): LoadedRepo<RepoExtension> {
            val extensions = RepositoryManager.getRepo(repoUrl)
            extensions.forEach { ExtensionRegistry.knownPackageNames += it.packageName }
            return LoadedRepo(extensions)
        }

        override fun nameOf(ext: RepoExtension) = ext.name
        override fun langOf(ext: RepoExtension) = ext.lang
        override fun hasUpdate(ext: RepoExtension) = ext.hasUpdate()
        override fun isInstalled(ext: RepoExtension) = ext.isInstalled()

        override fun orphaned(): List<RepoExtension> = ExtensionRegistry.orphaned.map { catalog ->
            RepoExtension(
                packageName = catalog.pkgName,
                apkName = "",
                name = catalog.name,
                id = catalog.sourceId,
                lang = "",
                code = 0,
                version = "",
                description = "",
                isNSFW = false,
                sourceDir = "",
            )
        }

        override fun createPreference(
            context: Context,
            ext: RepoExtension,
            repoUrl: String,
            filters: ExtensionListFilters,
        ): Preference = createExtensionPreference(context, ext, repoUrl)
    }

    override fun buildScreen(ui: FactorySettingsScreen) {
        ui.addReposField(
            summary = "Add URLs of repositories providing IReader extensions",
            dialogMessage = """
                One URL per line.
                URL should end with / (slash) symbol (index.json part should be omitted).
                Example: https://example.com/cool-extensions/repov2/
            """.trimIndent(),
        )

        val category = ui.addFilterCategory("Limit the amount of extensions on the list")
        ui.addEnabledRepos("Enable/disable repositories to display extensions from")
        ui.addLanguageFilter()
        ui.addInfo(
            summary = "Some repositories use malformed language codes for extensions. To display those use Global Search below or unselect all languages in language filter.",
            into = category,
        )

        ui.addSearch()
    }

    private fun createExtensionPreference(
        context: Context,
        ext: RepoExtension,
        repoUrl: String,
    ): Preference = Preference(context).apply {
        title = ext.name
        summary = """
            ${ext.lang} •  ${ext.version} ${"→ ${ext.installedVersionName()}".takeIf { ext.hasUpdate() } ?: ""}
            ${ext.description}
        """.trimIndent().trimEnd()
        setExtensionState(
            when {
                repoUrl.isBlank() -> ExtensionState.Orphaned
                ext.hasUpdate() -> ExtensionState.UpdatePending
                ext.isInstalled() -> ExtensionState.Installed
                else -> ExtensionState.Available
            },
        )

        setManageDialog(
            onInstall = {
                installExtension(ext, repoUrl) { finishExtensionAction(true, ExtensionState.Installed) }
            },
            onUninstall = {
                uninstallExtension(ext) { finishExtensionAction(true, ExtensionState.Removed) }
            },
        )
    }

    override suspend fun fetchPageText(page: Page): String = throw UnsupportedOperationException("Not used")

    companion object {
        const val ID = 738210197100101114
    }
}
