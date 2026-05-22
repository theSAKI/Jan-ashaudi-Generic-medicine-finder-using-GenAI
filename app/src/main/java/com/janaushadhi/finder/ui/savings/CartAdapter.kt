package com.janaushadhi.finder.ui.savings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.janaushadhi.finder.data.Medicine
import com.janaushadhi.finder.databinding.ItemCartBinding
import com.janaushadhi.finder.util.Format

class CartAdapter(
    private val onRemove: (Medicine) -> Unit
) : ListAdapter<Medicine, CartAdapter.VH>(Diff) {

    inner class VH(val b: ItemCartBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(med: Medicine) {
            b.cartBranded.text = med.brandedName
            b.cartGeneric.text = med.genericName
            b.cartBrandedPrice.text = Format.rupees(med.brandedPrice)
            b.cartBrandedPrice.paintFlags = b.cartBrandedPrice.paintFlags or
                android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            b.cartGenericPrice.text = Format.rupees(med.genericPrice)
            b.cartRemove.setOnClickListener { onRemove(med) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<Medicine>() {
        override fun areItemsTheSame(o: Medicine, n: Medicine) = o.id == n.id
        override fun areContentsTheSame(o: Medicine, n: Medicine) = o == n
    }
}
