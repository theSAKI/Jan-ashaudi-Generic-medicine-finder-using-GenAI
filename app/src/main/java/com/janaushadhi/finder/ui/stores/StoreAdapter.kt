package com.janaushadhi.finder.ui.stores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.janaushadhi.finder.R
import com.janaushadhi.finder.data.StoreWithDistance
import com.janaushadhi.finder.databinding.ItemStoreBinding

class StoreAdapter(
    private val onRequestStock: (StoreWithDistance) -> Unit,
    private val onClick: (StoreWithDistance) -> Unit
) : ListAdapter<StoreWithDistance, StoreAdapter.VH>(Diff) {

    inner class VH(val b: ItemStoreBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: StoreWithDistance) {
            val ctx = b.root.context
            val s = item.store
            b.storeName.text = s.name
            b.storeAddress.text = "${s.address} - ${s.pincode}"
            b.storeDistance.text = ctx.getString(R.string.distance_km_format, item.km)

            if (s.isOpenNow()) {
                b.storeStatus.text = ctx.getString(R.string.open_now)
                b.storeStatus.setBackgroundResource(R.drawable.bg_status_open)
                b.storeStatus.setTextColor(ctx.getColor(R.color.success_green))
            } else {
                b.storeStatus.text = ctx.getString(R.string.closed)
                b.storeStatus.setBackgroundResource(R.drawable.bg_status_closed)
                b.storeStatus.setTextColor(ctx.getColor(R.color.danger_red))
            }
            b.storeRequestStock.setOnClickListener { onRequestStock(item) }
            b.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemStoreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<StoreWithDistance>() {
        override fun areItemsTheSame(o: StoreWithDistance, n: StoreWithDistance) =
            o.store.id == n.store.id
        override fun areContentsTheSame(o: StoreWithDistance, n: StoreWithDistance) = o == n
    }
}
