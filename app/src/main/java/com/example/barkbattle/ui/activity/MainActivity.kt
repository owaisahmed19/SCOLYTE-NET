package com.example.barkbattle.ui.activity

import android.content.Context
import android.content.res.Configuration
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.barkbattle.R
import com.example.barkbattle.databinding.ActivityMainBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.commons.DISTANCE_BETWEEN_UPDATES
import com.example.barkbattle.utils.commons.TIME_BETWEEN_UPDATES
import com.example.barkbattle.utils.extensions.setActivityLocalization
import com.example.barkbattle.utils.objfuns.ObjFun.isGPSEnabled
import com.example.barkbattle.utils.permissions.PermissionObj
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), LocationListener {
    private lateinit var navController: NavController
    private val appViewModel: AppViewModel by viewModels()

    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    var locationManager: LocationManager? = null

    private fun locationChangeCheck() {
        if (locationManager == null) {
            locationManager = getSystemService(LOCATION_SERVICE) as LocationManager?
        }
        locationManager?.let { startLocationChangeRequests(it) }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        adjustFontScale(resources.configuration, 1.0f)
        setActivityLocalization(appViewModel.getLanguageCode())

        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            false
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        appViewModel.locationChange.observe(this) {
            locationChangeCheck()
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = ContextCompat.getColor(this, R.color.btn_bg_color) // set your color
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.mainAppContainer) as NavHostFragment
        navController = navHostFragment.navController

        if (PermissionObj.hasLocationPermission(this) && isGPSEnabled(this)) {
            locationManager = getSystemService(LOCATION_SERVICE) as LocationManager?
            locationManager?.let { startLocationChangeRequests(it) }
        }


    }


    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase)
        adjustFontScale(resources.configuration, 1.0f)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        adjustFontScale(resources.configuration, 1.0f)
        setActivityLocalization(appViewModel.getLanguageCode())
    }

    private fun adjustFontScale(configuration: Configuration, scale: Float) {
        configuration.fontScale = scale
        val metrics = resources.displayMetrics
        metrics.scaledDensity = configuration.fontScale * metrics.density
        baseContext.resources.updateConfiguration(configuration, metrics)
    }


    private fun startLocationChangeRequests(locationManager: LocationManager) {
        try {
            val networkProvider = LocationManager.NETWORK_PROVIDER
            val gpsProvider = LocationManager.GPS_PROVIDER
            try {
                if (locationManager.isProviderEnabled(networkProvider)) {
                    locationManager.requestLocationUpdates(
                        networkProvider, TIME_BETWEEN_UPDATES, DISTANCE_BETWEEN_UPDATES, this
                    )
                    locationManager.getLastKnownLocation(networkProvider)
                        ?.let { appViewModel.setLocation(it) }
                }
                if (locationManager.isProviderEnabled(gpsProvider)) {
                    locationManager.requestLocationUpdates(
                        gpsProvider, TIME_BETWEEN_UPDATES, DISTANCE_BETWEEN_UPDATES, this
                    )
                    locationManager.getLastKnownLocation(gpsProvider)
                        ?.let { appViewModel.setLocation(it) }
                }
            } catch (ex: SecurityException) {

            }
        } catch (ex: Exception) {

        }
    }

    override fun onLocationChanged(location: Location) {
        appViewModel.setLocation(location)
    }
}