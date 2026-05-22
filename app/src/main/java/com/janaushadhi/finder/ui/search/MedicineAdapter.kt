package com.janaushadhi.finder.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.janaushadhi.finder.data.Medicine
import com.janaushadhi.finder.databinding.ItemMedicineBinding
import com.janaushadhi.finder.util.Format

class MedicineAdapter(
    private val onClick: (Medicine) -> Unit
) : ListAdapter<Medicine, MedicineAdapter.VH>(Diff) {

    inner class VH(val b: ItemMedicineBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(med: Medicine) {
            b.brandedName.text = med.brandedName
            b.genericName.text = med.genericName
            b.brandedPrice.text = Format.rupees(med.brandedPrice)
            b.genericPrice.text = Format.rupees(med.genericPrice)
            b.savingsBadge.text = "${med.savingsPercent}% off"
            b.root.setOnClickListener { onClick(med) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemMedicineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<Medicine>() {
        override fun areItemsTheSame(o: Medicine, n: Medicine) = o.id == n.id
        override fun areContentsTheSame(o: Medicine, n: Medicine) = o == n
    }
}
