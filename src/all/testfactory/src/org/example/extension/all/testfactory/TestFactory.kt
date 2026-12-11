package org.example.extension.all.testfactory

import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.SourceFactory

class TestFactory : SourceFactory {
    override fun createSources(): List<Source> = listOf(
        PreferenceIconTest(),
        PreferenceDialogTest(),
        PreferenceWebViewTest(),
        PromptTest(),
    )
}
