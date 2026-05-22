package com.janaushadhi.finder.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * Lightweight in-memory cart. Survives across fragments via the singleton.
 * Persisting to disk is intentionally out of scope — switching the app off
 * means starting a fresh prescription, which matches user expectation.
 */
object SavingsCart {

    private val items = mutableListOf<Medicine>()
    private val _live = MutableLiveData<List<Medicine>>(emptyList())
    val live: LiveData<List<Medicine>> = _live

    fun add(med: Medicine) {
        if (items.any { it.id == med.id }) return
        items += med
        _live.postValue(items.toList())
    }

    fun remove(id: String) {
        items.removeAll { it.id == id }
        _live.postValue(items.toList())
    }

    fun clear() {
        items.clear()
        _live.postValue(emptyList())
    }

    fun snapshot(): List<Medicine> = items.toList()

    fun brandedTotal(): Double = items.sumOf { it.brandedPrice }
    fun genericTotal(): Double = items.sumOf { it.genericPrice }
    fun savedTotal(): Double = brandedTotal() - genericTotal()
    fun savedPercent(): Int {
        val b = brandedTotal()
        return if (b <= 0) 0 else ((savedTotal() / b) * 100).toInt()
    }
}
