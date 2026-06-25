package com.example.barkbattle.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentMapBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.enums.SettingDialogs
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.extensions.showToast
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick
import com.example.barkbattle.utils.objfuns.ObjFun.isGPSEnabled
import com.example.barkbattle.utils.objfuns.ObjFun.settingPermissionDialogs
import com.example.barkbattle.utils.permissions.LOCATION_PERMISSION
import com.example.barkbattle.utils.permissions.PermissionObj.hasLocationPermission
import com.example.barkbattle.utils.permissions.openSettings
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng

class MapFragment : Fragment() {

    private var binding: FragmentMapBinding? = null
    private val appViewModel: AppViewModel by activityViewModels()
    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()

    var googleMap: GoogleMap? = null
    var locationLATLON = LatLng(0.0, 0.0)

    private lateinit var requestLocationPermission: ActivityResultLauncher<Array<String>>
    private lateinit var locationSettingResult: ActivityResultLauncher<Intent>
    private lateinit var gpsSettingResult: ActivityResultLauncher<Intent>

    private var hasMovedToUserLocation = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        locationSettingResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                activityContext { myContext ->
                    if (hasLocationPermission(myContext)) {
                        if (isGPSEnabled(myContext)) {
                            appViewModel.notifyLocationChange()
                            setMap(googleMap, hasLocation = true)
                        } else {
                            settingPermissionDialogs(myContext, SettingDialogs.GPS) {
                                gpsSettingResult.launch(myContext.openSettings())
                            }
                        }
                    } else {
                        myContext.showToast(myContext.getString(R.string.permission_not_granted_you_can_stil_pick_a_location_manually))
                        setMap(googleMap, hasLocation = false)
                    }
                }
            }

        gpsSettingResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                activityContext { myContext ->
                    if (isGPSEnabled(myContext)) {
                        appViewModel.notifyLocationChange()
                        setMap(googleMap, hasLocation = true)
                    } else {
                        myContext.showToast(myContext.getString(R.string.gps_not_enabled_you_can_still_pick_a_location_manually))
                        setMap(googleMap, hasLocation = false)
                    }
                }
            }

        requestLocationPermission =
            registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                activityContext { myContext ->
                    val denied = permissions.filter { !it.value }.keys
                    if (denied.isNotEmpty()) {
                        val shouldShowRational =
                            denied.any { shouldShowRequestPermissionRationale(it) }
                        if (!shouldShowRational) {
                            settingPermissionDialogs(myContext, SettingDialogs.LOCATION) {
                                locationSettingResult.launch(myContext.openSettings())
                            }
                        } else {
                            myContext.showToast(myContext.getString(R.string.location_denied_pick_a_spot_manually))
                            setMap(googleMap, hasLocation = false)
                        }
                    } else {
                        if (!isGPSEnabled(myContext)) {
                            settingPermissionDialogs(myContext, SettingDialogs.GPS) {
                                gpsSettingResult.launch(myContext.openSettings())
                            }
                        } else {
                            appViewModel.notifyLocationChange()
                            setMap(googleMap, hasLocation = true)
                        }
                    }
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activityContext { myContext ->
            binding?.apply {
                toolbar.setScolytNetTitle()

                sharedViewModel.setQuestionProgress(75)
                LatLng(0.0, 0.0)
                mapView.onCreate(savedInstanceState)

                mapView.getMapAsync { map ->
                    googleMap = map

                    when {
                        hasLocationPermission(myContext) && isGPSEnabled(myContext) -> {
                            appViewModel.notifyLocationChange()
                            setMap(googleMap, hasLocation = true)
                        }

                        hasLocationPermission(myContext) && !isGPSEnabled(myContext) -> {
                            settingPermissionDialogs(myContext, SettingDialogs.GPS) {
                                gpsSettingResult.launch(myContext.openSettings())
                            }
                            setMap(googleMap, hasLocation = false)
                        }

                        else -> {
                            setMap(googleMap, hasLocation = false)
                            requestLocationPermission.launch(LOCATION_PERMISSION)
                        }
                    }
                }

                sharedViewModel.questionProgress.observe(viewLifecycleOwner) {
                    customProgressBar.setProgressPercent(it)
                }

                toolbar.setNavigationOnClickListener {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }

                tvNext.setClickListener {
                    sharedViewModel.setQuestionProgress(0)
                    sharedViewModel.updateLocation(
                        locationLATLON.latitude,
                        locationLATLON.longitude
                    )
                    sharedViewModel.submitDataToFirebase(myContext)
                    findNavController().navigate(
                        MapFragmentDirections.actionMapFragmentToFinishFragment()
                    )
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }

    fun setMap(googleMap: GoogleMap?, hasLocation: Boolean) {
        googleMap ?: return
        if (hasLocation) {
            appViewModel.location.observe(viewLifecycleOwner) { loc ->
                if (!hasMovedToUserLocation) {
                    hasMovedToUserLocation = true
                    val userLatLng = LatLng(loc.latitude, loc.longitude)
                    locationLATLON = userLatLng
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                }
            }
        } else {
            val defaultLocation = LatLng(48.8575, 2.3514)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))
            // placeMarker(googleMap, defaultLocation)
            locationLATLON = defaultLocation

        }

        googleMap.setOnCameraIdleListener {
            val center = googleMap.cameraPosition.target
            locationLATLON = center
            //  placeMarker(googleMap, center)


        }
    }


    override fun onStart() {
        super.onStart()
        binding?.mapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        binding?.mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding?.mapView?.onPause()
    }

    override fun onStop() {
        super.onStop()
        binding?.mapView?.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding?.mapView?.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding?.mapView?.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        binding?.mapView?.onDestroy()
        binding = null
        super.onDestroyView()
    }
}