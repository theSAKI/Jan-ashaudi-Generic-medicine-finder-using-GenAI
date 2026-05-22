package com.janaushadhi.finder.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.janaushadhi.finder.R
import com.janaushadhi.finder.data.MedicineRepository
import com.janaushadhi.finder.data.SavingsCart
import com.janaushadhi.finder.databinding.SheetMedicineDetailBinding
import com.janaushadhi.finder.ui.reminders.ReminderEditDialog
import com.janaushadhi.finder.util.Format
import kotlinx.coroutines.launch

class MedicineDetailSheet : BottomSheetDialogFragment() {

    private var _b: SheetMedicineDetailBinding? = null
    private val b get() = _b!!

    private val medicineId: String
        get() = requireArguments().getString(ARG_ID).orEmpty()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = SheetMedicineDetailBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            val med = MedicineRepository.get(requireContext()).byId(medicineId) ?: run {
                dismiss(); return@launch
            }
            b.sheetBranded.text = med.brandedName
            b.sheetGeneric.text = med.genericName
            b.sheetMfg.text = listOf(med.manufacturer, med.packSize, med.form)
                .filter { it.isNotBlank() }.joinToString(" · ")
            b.sheetBrandedPrice.text = Format.rupees(med.brandedPrice)
            b.sheetBrandedStrike.text = "MRP at chemist"
            b.sheetGenericPrice.text = Format.rupees(med.genericPrice)
            b.sheetGenericNote.text = "At Jan-Aushadhi Kendra"
            b.sheetSavingsAmount.text =
                "${Format.rupees(med.savingsRupees)} (${med.savingsPercent}% off)"
            b.sheetSalt.text = med.salt
            b.sheetCategory.text = med.category

            b.sheetAddToCart.setOnClickListener {
                SavingsCart.add(med)
                Snackbar.make(view, "Added ${med.brandedName} to your savings cart", Snackbar.LENGTH_SHORT).show()
            }
            b.sheetReminder.setOnClickListener {
                ReminderEditDialog.newInstance(med.brandedName)
                    .show(parentFragmentManager, "reminder-edit")
                dismiss()
            }
            b.sheetFindStore.setOnClickListener {
                Snackbar.make(view, "Switch to the Stores tab to find Kendras nearby.", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }

    companion object {
        private const val ARG_ID = "id"
        fun show(fm: FragmentManager, medicineId: String) {
            MedicineDetailSheet().apply {
                arguments = Bundle().apply { putString(ARG_ID, medicineId) }
            }.show(fm, "medicine-detail")
        }
    }
}
