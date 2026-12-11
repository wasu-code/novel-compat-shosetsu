package org.example.extension.all.testfactory

import android.content.Context
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import eu.kanade.tachiyomi.source.ConfigurableSource

class PreferenceIconTest : Dummy(), ConfigurableSource {
    override val id: Long = 1309723131
    override val name: String = "Android Icons"

    override fun toString(): String = name

    override fun setupPreferenceScreen(screen: PreferenceScreen) {
        val fields = android.R.drawable::class.java.fields

        for (field in fields) {
            try {
                val name = field.name
                val id = field.getInt(null)

                Preference::class.java
                    .getConstructor(Context::class.java)
                    .newInstance(screen.context)
                    .apply {
                        key = "DUMMY$name"
                        title = name
                        setIcon(id)
                    }
                    .also(screen::addPreference)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
