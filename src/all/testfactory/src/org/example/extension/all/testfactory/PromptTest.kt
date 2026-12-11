package org.example.extension.all.testfactory

import android.app.Activity
import android.app.AlertDialog
import android.app.Application
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.FrameLayout
import eu.kanade.tachiyomi.source.model.MangasPage
import eu.kanade.tachiyomi.source.online.HttpSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.lang.ref.WeakReference
import kotlin.time.Duration.Companion.milliseconds

/**
 * Implementation based on
 * [commit by FiorenMas](https://github.com/keiyoushi/extensions-source/commit/5a0261c718cd6d5ecf14963d837f29024c792398#diff-ebc7e08aab7b44d1e80e4fc87398a8fc048b177876d6bc03700e0702c50c40b0R9-R21)
 */
class PromptTest : HttpSource() {

    override val lang: String = "all"
    override val supportsLatest: Boolean = false
    override val name: String = "Prompt Test"
    override val baseUrl: String = "https://example.com"

    val applicationContext: Application = Injekt.get()
    private var currentActivity: WeakReference<Activity>? = null

    init {
        applicationContext.registerActivityLifecycleCallbacks(
            object : Application.ActivityLifecycleCallbacks {
                override fun onActivityResumed(a: Activity) {
                    currentActivity = WeakReference(a)
                }

                override fun onActivityPaused(a: Activity) {
                    if (currentActivity?.get() === a) currentActivity = null
                }

                override fun onActivityDestroyed(a: Activity) {
                    if (currentActivity?.get() === a) currentActivity = null
                }

                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
                override fun onActivityStarted(activity: Activity) = Unit
                override fun onActivityStopped(activity: Activity) = Unit
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            },
        )
    }

    private suspend fun prompt(title: String): String {
        val activity = currentActivity?.get()
            ?: run {
                for (i in 0 until 10) {
                    delay(100.milliseconds)
                    val act = currentActivity?.get()
                    if (act != null) return@run act
                }
                null
            }
            ?: throw Exception("Password entry screen not found.")

        val deferred = CompletableDeferred<String>()
        var dialog: AlertDialog? = null

        try {
            withContext(Dispatchers.Main.immediate) {
                val input = EditText(activity).apply {
                    inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    hint = "ph_hint"
                }
                val container = FrameLayout(activity).apply {
                    val pad = (16 * resources.displayMetrics.density).toInt()
                    setPadding(pad, pad / 2, pad, 0)
                    addView(input)
                }

                dialog = AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setMessage("ph_message")
                    .setView(container)
                    .setPositiveButton("ph_positive") { _, _ ->
                        val text = input.text.toString().trim()
                        deferred.complete(text)
                    }
                    .setNegativeButton("ph_negative") { _, _ ->
                        deferred.completeExceptionally(Exception("entering cancelled"))
                    }
                    .setOnCancelListener {
                        deferred.completeExceptionally(Exception("Dialog box closed"))
                    }
                    .setOnDismissListener {
                        if (!deferred.isCompleted) {
                            deferred.completeExceptionally(Exception("Dialog box closed"))
                        }
                    }
                    .show()
            }

            return deferred.await()
        } finally {
            withContext(NonCancellable + Dispatchers.Main.immediate) {
                dialog?.takeIf { it.isShowing }?.dismiss()
            }
        }
    }

    override suspend fun getPopularManga(page: Int): MangasPage {
        val a = prompt("Dummy prompt")
        throw Exception("Entered text: $a")
    }
}
