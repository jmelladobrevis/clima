package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ClimaViewModel
import com.example.ui.screens.ClimaScreen
import com.example.ui.theme.ClimaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClimaTheme {
                val viewModel: ClimaViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val grantedFine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
                    val grantedCoarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    viewModel.onPermissionResult(
                        grantedFine = grantedFine,
                        grantedCoarse = grantedCoarse
                    )
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.onAppResumed()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                ClimaScreen(
                    uiState = uiState,
                    onRequestLocationPermission = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    },
                    onOpenAppSettings = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    },
                    onOpenGpsSettings = {
                        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    },
                    onRefresh = viewModel::refreshWeather,
                    onUseGpsLocation = viewModel::useCurrentGpsLocation,
                    onToggleUnit = viewModel::toggleTemperatureUnit,
                    onOpenLocationSheet = { viewModel.setLocationSheetVisible(true) },
                    onDismissLocationSheet = { viewModel.setLocationSheetVisible(false) },
                    onOpenSearchSheet = { viewModel.setSearchSheetVisible(true) },
                    onDismissSearchSheet = { viewModel.setSearchSheetVisible(false) },
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCitySelected = viewModel::selectManualCity
                )
            }
        }
    }
}
