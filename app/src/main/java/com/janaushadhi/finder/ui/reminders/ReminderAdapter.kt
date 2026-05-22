package com.janaushadhi.finder.ui.reminders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.janaushadhi.finder.data.Reminder
import com.janaushadhi.finder.databinding.ItemReminderBinding

class ReminderAdapter(
    private val onDelete: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.VH>(Diff) {

    inner class VH(val b: ItemReminderBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(r: Reminder) {
            b.reminderMedicine.text = r.medicineName
            val dose = if (r.dose.isBlank()) "" else "${r.dose} · "
            b.reminderSchedule.text =
                "${dose}${ordinal(r.dayOfMonth)} of every month at ${r.timeFormatted()}"
            b.reminderDelete.setOnClickListener { onDelete(r) }
        }

        private fun ordinal(n: Int): String {
            if (n in 11..13) return "${n}th"
            return when (n % 10) {
                1 -> "${n}st"
                2 -> "${n}nd"
                3 -> "${n}rd"
                else -> "${n}th"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<Reminder>() {
        override fun areItemsTheSame(o: Reminder, n: Reminder) = o.id == n.id
        override fun areContentsTheSame(o: Reminder, n: Reminder) = o == n
    }
}
