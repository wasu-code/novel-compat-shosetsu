package org.example.extension.all.testfactory

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import eu.kanade.tachiyomi.source.ConfigurableSource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

class PreferenceWebViewTest : Dummy(), ConfigurableSource {
    override val id: Long = 260975526
    override val name: String = "Opening WebView example"

    override fun setupPreferenceScreen(screen: PreferenceScreen) {
        Preference(screen.context)
            .apply {
                title = "README"
                summary = "Learn how to use this extension"
                setOnPreferenceClickListener {
                    val context = Injekt.get<Application>()
                    val intent = Intent().apply {
                        component = ComponentName(
                            context,
                            "eu.kanade.tachiyomi.ui.webview.WebViewActivity",
                        )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        putExtra("url_key", "https://example.org")
                        putExtra("source_key", id)
                        putExtra("title_key", "Example title")
                    }
                    context.startActivity(intent)
                    true
                }
                setIcon(android.R.drawable.ic_menu_myplaces)
            }
            .also(screen::addPreference)

        Preference(screen.context)
            .apply {
                title = "Open external link"
                summary = "Learn how to use this extension"
                setOnPreferenceClickListener {
                    val context = Injekt.get<Application>()
                    val intent = Intent().apply {
                        component = ComponentName(
                            context,
                            "eu.kanade.tachiyomi.ui.webview.WebViewActivity",
                        )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        putExtra("url_key", "https://example.org")
                        putExtra("source_key", id)
                        putExtra("title_key", "Example title")
                    }
                    context.startActivity(intent)
                    true
                }
                setIcon(android.R.drawable.ic_menu_set_as)
            }
            .also(screen::addPreference)

        Preference(screen.context)
            .apply {
                title = "HELP"
                summary = "Learn how to use this extension"
                setOnPreferenceClickListener {
                    val context = Injekt.get<Application>()
                    val intent = Intent().apply {
                        component = ComponentName(
                            context,
                            "eu.kanade.tachiyomi.ui.webview.WebViewActivity",
                        )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        putExtra("url_key", "data:text/html,<html>Hello World!</html>")
                        putExtra("source_key", id)
                        putExtra("title_key", "Example title")
                    }
                    context.startActivity(intent)
                    true
                }
                setIcon(android.R.drawable.ic_menu_help)
            }
            .also(screen::addPreference)
    }
}
