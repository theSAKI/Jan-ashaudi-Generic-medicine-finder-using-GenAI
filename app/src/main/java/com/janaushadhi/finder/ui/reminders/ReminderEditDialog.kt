package com.janaushadhi.finder.ui.reminders

import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.janaushadhi.finder.R
import com.janaushadhi.finder.data.AppDatabase
import com.janaushadhi.finder.data.Reminder
import com.janaushadhi.finder.databinding.DialogReminderEditBinding
import com.janaushadhi.finder.workers.ReminderWorker
import kotlinx.coroutines.launch

class ReminderEditDialog : DialogFragment() {

    private var hour = 9
    private var minute = 0

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val b = DialogReminderEditBinding.inflate(layoutInflater)
        val ctx = requireContext()

        // pre-fill medicine name if passed in
        val initialName = arguments?.getString(ARG_MEDICINE).orEmpty()
        if (initialName.isNotBlank()) b.inputMedicine.setText(initialName)
        b.inputDose.setText("1 tablet")
        b.inputDay.setText("1")
        updateTimeField(b)
        b.inputTime.setOnClickListener {
            TimePickerDialog(ctx, { _, h, m ->
                hour = h; minute = m
                updateTimeField(b)
            }, hour, minute, false).show()
        }

        return MaterialAlertDialogBuilder(ctx)
            .setTitle(R.string.reminder_add)
            .setView(b.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.reminder_save) { _, _ ->
                val name = b.inputMedicine.text?.toString().orEmpty().trim()
                val dose = b.inputDose.text?.toString().orEmpty().trim()
                val day = b.inputDay.text?.toString()?.toIntOrNull() ?: 1
                if (name.isBlank()) {
                    Snackbar.make(requireActivity().findViewById(android.R.id.content),
                        "Enter a medicine name.", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                save(name, dose, day.coerceIn(1, 28))
            }
            .create()
    }

    private fun updateTimeField(b: DialogReminderEditBinding) {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val ampm = if (hour >= 12) "PM" else "AM"
        b.inputTime.setText("%d:%02d %s".format(h12, minute, ampm))
    }

    private fun save(name: String, dose: String, day: Int) {
        val ctx = requireContext().applicationContext
        lifecycleScope.launch {
            val dao = AppDatabase.get(ctx).reminderDao()
            val id = dao.insert(Reminder(medicineName = name, dose = dose, dayOfMonth = day, hour = hour, minute = minute))
            ReminderWorker.schedule(ctx, id, name, dose, day, hour, minute)
        }
    }

    companion object {
        private const val ARG_MEDICINE = "medicine"
        fun newInstance(medicineName: String? = null): ReminderEditDialog {
            return ReminderEditDialog().apply {
                arguments = Bundle().apply {
                    if (medicineName != null) putString(ARG_MEDICINE, medicineName)
                }
            }
        }
    }
}
