package com.janaushadhi.finder.ui.stores

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.gms.location.LocationServices
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.janaushadhi.finder.R
import com.janaushadhi.finder.data.StoreRepository
import com.janaushadhi.finder.data.StoreWithDistance
import com.janaushadhi.finder.databinding.FragmentStoresBinding
import com.janaushadhi.finder.workers.DataSyncWorker
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import kotlin.random.Random

class StoresFragment : Fragment() {

    private var _b: FragmentStoresBinding? = null
    private val b get() = _b!!

    private lateinit var adapter: StoreAdapter
    private var currentLat: Double? = null
    private var currentLng: Double? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchUserLocationAndRefresh()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _b = FragmentStoresBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = StoreAdapter(
            onRequestStock = { showStockDialog(it) },
            onClick = { centerMapOn(it) }
        )
        b.storeList.layoutManager = LinearLayoutManager(requireContext())
        b.storeList.adapter = adapter

        b.swipeRefresh.setOnRefreshListener {
            triggerManualSync()
        }

        b.grantLocationBtn.setOnClickListener {
            locationPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }

        setupMap()
        loadStoreMarkers()

        if (hasLocationPermission()) {
            fetchUserLocationAndRefresh()
        } else {
            b.grantLocationBtn.visibility = View.VISIBLE
            refresh(null, null)
        }
    }

    private fun setupMap() {
        b.mapView.setTileSource(TileSourceFactory.MAPNIK)
        b.mapView.setMultiTouchControls(true)
        b.mapView.minZoomLevel = 4.0
        b.mapView.maxZoomLevel = 19.0
        // Default to Bengaluru — covers most of the bundled stores nicely.
        b.mapView.controller.setZoom(11.0)
        b.mapView.controller.setCenter(GeoPoint(12.9716, 77.5946))
    }

    private fun loadStoreMarkers() {
        viewLifecycleOwner.lifecycleScope.launch {
            val stores = StoreRepository.get(requireContext()).all()
            for (s in stores) {
                val marker = Marker(b.mapView).apply {
                    position = GeoPoint(s.lat, s.lng)
                    title = s.name
                    snippet = s.address
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                b.mapView.overlays.add(marker)
            }
            b.mapView.invalidate()
        }
    }

    private fun hasLocationPermission(): Boolean {
        val ctx = requireContext()
        return ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                ctx, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun fetchUserLocationAndRefresh() {
        if (!hasLocationPermission()) return
        b.grantLocationBtn.visibility = View.GONE
        try {
            LocationServices.getFusedLocationProviderClient(requireContext())
                .lastLocation
                .addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        currentLat = loc.latitude
                        currentLng = loc.longitude
                        b.mapView.controller.animateTo(GeoPoint(loc.latitude, loc.longitude))
                    }
                    refresh(currentLat, currentLng)
                }
                .addOnFailureListener { refresh(null, null) }
        } catch (_: SecurityException) {
            refresh(null, null)
        }
    }

    private fun refresh(lat: Double?, lng: Double?) {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = StoreRepository.get(requireContext()).nearby(lat, lng)
            adapter.submitList(list)
        }
    }

    private fun triggerManualSync() {
        val syncRequest = OneTimeWorkRequestBuilder<DataSyncWorker>().build()
        val workManager = WorkManager.getInstance(requireContext())
        workManager.enqueue(syncRequest)

        workManager.getWorkInfoByIdLiveData(syncRequest.id).observe(viewLifecycleOwner) { workInfo ->
            if (workInfo != null && workInfo.state.isFinished) {
                b.swipeRefresh.isRefreshing = false
                refresh(currentLat, currentLng)
            }
        }
    }

    private fun centerMapOn(item: StoreWithDistance) {
        b.mapView.controller.animateTo(GeoPoint(item.store.lat, item.store.lng))
        b.mapView.controller.setZoom(14.0)
    }

    private fun showStockDialog(item: StoreWithDistance) {
        val ctx = requireContext()
        val input = com.google.android.material.textfield.TextInputEditText(ctx).apply {
            hint = "e.g. Paracetamol 500mg"
            setPadding(48, 32, 48, 32)
        }
        val container = androidx.appcompat.widget.LinearLayoutCompat(ctx).apply {
            orientation = androidx.appcompat.widget.LinearLayoutCompat.VERTICAL
            setPadding(48, 16, 48, 8)
            addView(input)
        }

        MaterialAlertDialogBuilder(ctx)
            .setTitle(getString(R.string.request_stock_dialog_title, item.store.name))
            .setMessage(getString(R.string.request_stock_dialog_msg))
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.request_stock) { _, _ ->
                showStockResult(item, input.text?.toString().orEmpty().trim())
            }
            .show()
    }

    private fun showStockResult(item: StoreWithDistance, medicine: String) {
        if (medicine.isBlank()) {
            Snackbar.make(b.root, "Enter a medicine name to request stock.", Snackbar.LENGTH_SHORT).show()
            return
        }
        val seed = (medicine.lowercase() + item.store.id).hashCode()
        val r = Random(seed)
        val outcome = r.nextInt(100)
        val message = when {
            outcome < 60 -> getString(R.string.stock_in_stock, item.store.closingTimeFormatted())
            outcome < 85 -> getString(R.string.stock_partial, r.nextInt(2, 9))
            else -> getString(R.string.stock_out_of_stock)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(item.store.name)
            .setMessage("$medicine\n\n$message")
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        _b?.mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        _b?.mapView?.onPause()
    }

    override fun onDestroyView() {
        _b?.mapView?.onDetach()
        super.onDestroyView()
        _b = null
    }
}
