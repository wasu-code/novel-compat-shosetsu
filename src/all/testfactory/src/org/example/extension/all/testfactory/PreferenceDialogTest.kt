
package org.example.extension.all.testfactory

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import eu.kanade.tachiyomi.source.ConfigurableSource

class PreferenceDialogTest : Dummy(), ConfigurableSource {

    override val id: Long = 1188813951

    override fun setupPreferenceScreen(screen: PreferenceScreen) {
        val context = screen.context

        // Hello Dialog
        Preference(context).apply {
            key = "DUMMY_HELLO_DIALOG"
            title = "Hello Dialog"

            setOnPreferenceClickListener {
                showMessage(context)
                true
            }
        }.also(screen::addPreference)

        // Date Picker
        Preference(context).apply {
            key = "DUMMY_DATE_PICKER"
            title = "Date Picker"

            setOnPreferenceClickListener {
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        Toast.makeText(
                            context,
                            "Selected: $day/${month + 1}/$year",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    2026,
                    3,
                    10,
                ).show()

                true
            }
        }.also(screen::addPreference)

        // Time Picker
        Preference(context).apply {
            key = "DUMMY_TIME_PICKER"
            title = "Time Picker"

            setOnPreferenceClickListener {
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        Toast.makeText(
                            context,
                            "Selected: $hour:$minute",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    14,
                    30,
                    true,
                ).show()

                true
            }
        }.also(screen::addPreference)

        // Manage Plugin - Items Dialog
        Preference(context).apply {
            key = "DUMMY_MANAGE_PLUGIN"
            title = "Manage Plugin"

            setOnPreferenceClickListener {
                val items = arrayOf(
                    "Install",
                    "Uninstall",
                    "Check for update",
                )

                AlertDialog.Builder(context)
                    .setTitle("Manage Plugin")
                    .setIcon(android.R.drawable.ic_dialog_dialer)
                    .setItems(items) { _, which ->
                        Toast.makeText(
                            context,
                            "Selected: ${items[which]}",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                    .show()

                true
            }
        }.also(screen::addPreference)

        // Input Dialog
        Preference(context).apply {
            key = "DUMMY_INPUT_DIALOG"
            title = "Input Dialog"

            setOnPreferenceClickListener {
                val input = EditText(context)

                AlertDialog.Builder(context)
                    .setTitle("Input Dialog")
                    .setView(input)
                    .setPositiveButton("OK") { _, _ ->
                        Toast.makeText(
                            context,
                            "Input: ${input.text}",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()

                true
            }
        }.also(screen::addPreference)

        // Progress Dialog
        Preference(context).apply {
            key = "DUMMY_PROGRESS_DIALOG"
            title = "Progress Dialog"

            setOnPreferenceClickListener {
                val progress = ProgressBar(context)

                AlertDialog.Builder(context)
                    .setTitle("Progress Dialog")
                    .setMessage("This replaces fragment UI")
                    .setPositiveButton("OK", null)
                    .setNeutralButton("Action", null)
                    .setNegativeButton("Cancel", null)
                    .setView(progress)
                    .setCancelable(false)
                    .show()

                true
            }
        }.also(screen::addPreference)

        Preference(context).apply {
            key = "DUMMY_PROGRESS_DIALOG2"
            title = "Progress Dialog"

            setOnPreferenceClickListener {
                val progress = ProgressBar(
                    context,
                    null,
                    android.R.attr.progressBarStyleHorizontal,
                ).apply {
                    max = 100
                    progress = 0
                }

                val handler = android.os.Handler(
                    android.os.Looper.getMainLooper(),
                )

                val dialog = AlertDialog.Builder(context)
                    .setTitle("Simulating Progress")
                    .setView(progress)
                    .setNegativeButton("Cancel", null)
                    .setCancelable(false)
                    .create()

                val runnable = object : Runnable {
                    override fun run() {
                        progress.progress += 2

                        if (progress.progress >= 100) {
                            dialog.dismiss()

                            Toast.makeText(
                                context,
                                "Completed!",
                                Toast.LENGTH_SHORT,
                            ).show()
                        } else {
                            handler.postDelayed(this, 100)
                        }
                    }
                }

                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                        .setOnClickListener {
                            handler.removeCallbacks(runnable)
                            dialog.dismiss()
                        }

                    handler.post(runnable)
                }

                dialog.show()

                true
            }
        }.also(screen::addPreference)
    }

    fun showMessage(context: Context) {
        AlertDialog.Builder(context)
            .setTitle("Hello")
            .setMessage("This replaces fragment UI")
            .setPositiveButton("OK", null)
            .setNeutralButton("Action", null)
            .setNegativeButton("Cancel", null)
            .setCancelable(false)
            .show()
    }
}
