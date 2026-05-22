package com.janaushadhi.finder.ui.reminders

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.janaushadhi.finder.R
import com.janaushadhi.finder.data.AppDatabase
import com.janaushadhi.finder.data.Reminder
import com.janaushadhi.finder.databinding.FragmentRemindersBinding
import com.janaushadhi.finder.workers.ReminderWorker
import kotlinx.coroutines.launch

class RemindersFragment : Fragment() {

    private var _b: FragmentRemindersBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: ReminderAdapter

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op — we only ask once on Android 13+ */ }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = FragmentRemindersBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = ReminderAdapter(onDelete = { confirmDelete(it) })
        b.reminderList.layoutManager = LinearLayoutManager(requireContext())
        b.reminderList.adapter = adapter

        b.addReminderFab.setOnClickListener {
            requestNotifPermissionIfNeeded()
            ReminderEditDialog.newInstance().show(parentFragmentManager, "reminder-edit")
        }

        AppDatabase.get(requireContext()).reminderDao().observeAll()
            .observe(viewLifecycleOwner) { reminders ->
                adapter.submitList(reminders)
                b.emptyState.visibility = if (reminders.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun confirmDelete(r: Reminder) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.reminder_delete)
            .setMessage("Stop the monthly reminder for ${r.medicineName}?")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.reminder_delete) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    AppDatabase.get(requireContext()).reminderDao().delete(r)
                    ReminderWorker.cancel(requireContext(), r.id)
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
