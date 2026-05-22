package com.janaushadhi.finder.ui.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.janaushadhi.finder.data.Medicine
import com.janaushadhi.finder.data.MedicineRepository
import com.janaushadhi.finder.databinding.FragmentSearchBinding
import com.janaushadhi.finder.workers.DataSyncWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _b: FragmentSearchBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: MedicineAdapter
    private var allMedicines: List<Medicine> = emptyList()
    private var selectedCategory: String? = null
    private var queryJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = FragmentSearchBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MedicineAdapter { med ->
            MedicineDetailSheet.show(parentFragmentManager, med.id)
        }
        b.medicineList.layoutManager = LinearLayoutManager(requireContext())
        b.medicineList.adapter = adapter

        b.swipeRefresh.setOnRefreshListener {
            triggerManualSync()
        }

        b.searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                debouncedSearch(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        viewLifecycleOwner.lifecycleScope.launch {
            allMedicines = MedicineRepository.get(requireContext()).all()
            renderCategoryChips(allMedicines)
            applyFilter(query = "")
        }
    }

    private fun renderCategoryChips(meds: List<Medicine>) {
        val categories = meds.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
        b.categoryChips.removeAllViews()

        // "All" chip first
        b.categoryChips.addView(buildChip("All", isSelectedDefault = true) {
            selectedCategory = null
            applyFilter(b.searchInput.text?.toString().orEmpty())
        })
        for (cat in categories) {
            b.categoryChips.addView(buildChip(cat) {
                selectedCategory = cat
                applyFilter(b.searchInput.text?.toString().orEmpty())
            })
        }
    }

    private fun buildChip(label: String, isSelectedDefault: Boolean = false, onSelected: () -> Unit): Chip {
        return Chip(requireContext(), null, com.google.android.material.R.attr.chipStyle).apply {
            text = label
            isCheckable = true
            isCheckedIconVisible = true
            isChecked = isSelectedDefault
            setOnClickListener { if (isChecked) onSelected() }
        }
    }

    private fun debouncedSearch(query: String) {
        queryJob?.cancel()
        queryJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(120)
            applyFilter(query)
        }
    }

    private fun applyFilter(query: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val repo = MedicineRepository.get(requireContext())
            val base = if (query.isBlank()) allMedicines else repo.search(query)
            val filtered = if (selectedCategory == null) base else base.filter { it.category == selectedCategory }
            adapter.submitList(filtered)
            b.emptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun triggerManualSync() {
        val syncRequest = OneTimeWorkRequestBuilder<DataSyncWorker>().build()
        val workManager = WorkManager.getInstance(requireContext())
        workManager.enqueue(syncRequest)

        workManager.getWorkInfoByIdLiveData(syncRequest.id).observe(viewLifecycleOwner) { workInfo ->
            if (workInfo != null && workInfo.state.isFinished) {
                b.swipeRefresh.isRefreshing = false
                // Reload data
                viewLifecycleOwner.lifecycleScope.launch {
                    allMedicines = MedicineRepository.get(requireContext()).all()
                    applyFilter(b.searchInput.text?.toString().orEmpty())
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
