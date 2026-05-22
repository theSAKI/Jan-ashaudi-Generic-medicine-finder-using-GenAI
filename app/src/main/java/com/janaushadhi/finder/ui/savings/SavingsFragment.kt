package com.janaushadhi.finder.ui.savings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.janaushadhi.finder.R
import com.janaushadhi.finder.data.SavingsCart
import com.janaushadhi.finder.databinding.FragmentSavingsBinding
import com.janaushadhi.finder.util.Format

class SavingsFragment : Fragment() {

    private var _b: FragmentSavingsBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = FragmentSavingsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CartAdapter(onRemove = { SavingsCart.remove(it.id) })
        b.cartList.layoutManager = LinearLayoutManager(requireContext())
        b.cartList.adapter = adapter

        SavingsCart.live.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            updateTotals()
            val empty = items.isEmpty()
            b.emptyState.visibility = if (empty) View.VISIBLE else View.GONE
            b.actionRow.visibility = if (empty) View.GONE else View.VISIBLE
        }

        b.shareBtn.setOnClickListener { share() }
        b.clearBtn.setOnClickListener { SavingsCart.clear() }
    }

    private fun updateTotals() {
        b.brandedTotal.text = Format.rupees(SavingsCart.brandedTotal())
        b.genericTotal.text = Format.rupees(SavingsCart.genericTotal())
        b.totalSavedAmount.text = Format.rupees(SavingsCart.savedTotal())
        b.savedPercent.text = getString(R.string.savings_saved_percent, SavingsCart.savedPercent())
    }

    private fun share() {
        val items = SavingsCart.snapshot()
        if (items.isEmpty()) return
        val lines = StringBuilder().apply {
            append("My Jan-Aushadhi savings:\n\n")
            for (m in items) {
                append("• ${m.brandedName} → ${m.genericName}\n")
                append("   ${Format.rupees(m.brandedPrice)} → ${Format.rupees(m.genericPrice)}\n")
            }
            append("\nTotal at chemist: ${Format.rupees(SavingsCart.brandedTotal())}")
            append("\nTotal at Jan-Aushadhi: ${Format.rupees(SavingsCart.genericTotal())}")
            append("\nYou save: ${Format.rupees(SavingsCart.savedTotal())} (${SavingsCart.savedPercent()}%)\n")
            append("\nFind a Kendra near you with Jan-Aushadhi Finder.")
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, lines.toString())
        }
        startActivity(Intent.createChooser(send, getString(R.string.savings_share)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
