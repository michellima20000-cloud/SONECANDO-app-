package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AlarmRepository
import com.example.data.LocationAlarm
import com.example.data.LocationPreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AlarmViewModel(private val repository: AlarmRepository) : ViewModel() {

    // Simulated user coordinates starting near Paulista Avenue, SP (Rua Augusta corner)
    private val _userLatitude = MutableStateFlow(-23.5592)
    val userLatitude = _userLatitude.asStateFlow()

    private val _userLongitude = MutableStateFlow(-46.6622)
    val userLongitude = _userLongitude.asStateFlow()

    // Map camera center coordinates
    private val _mapCenterLat = MutableStateFlow(-23.5615)
    val mapCenterLat = _mapCenterLat.asStateFlow()

    private val _mapCenterLon = MutableStateFlow(-46.6560)
    val mapCenterLon = _mapCenterLon.asStateFlow()

    // Selection Pin details
    private val _selectedLat = MutableStateFlow<Double?>(null)
    val selectedLat = _selectedLat.asStateFlow()

    private val _selectedLon = MutableStateFlow<Double?>(null)
    val selectedLon = _selectedLon.asStateFlow()

    private val _destinationName = MutableStateFlow("")
    val destinationName = _destinationName.asStateFlow()

    // Radius Setup State (Initial 1000m)
    private val _radiusInMeters = MutableStateFlow(1000.0)
    val radiusInMeters = _radiusInMeters.asStateFlow()

    // Active Arming alarm
    private val _armedAlarm = MutableStateFlow<LocationAlarm?>(null)
    val armedAlarm = _armedAlarm.asStateFlow()

    // Live state tracking
    val allAlarms: StateFlow<List<LocationAlarm>> = repository.allAlarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPresets: StateFlow<List<LocationPreset>> = repository.allPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Geolocation Simulating System
    private val _isSimulatingRoute = MutableStateFlow(false)
    val isSimulatingRoute = _isSimulatingRoute.asStateFlow()

    private val _distanceToTarget = MutableStateFlow<Double?>(null)
    val distanceToTarget = _distanceToTarget.asStateFlow()

    private val _isRinging = MutableStateFlow(false)
    val isRinging = _isRinging.asStateFlow()

    private val _isPermissionGranted = MutableStateFlow(false)
    val isPermissionGranted = _isPermissionGranted.asStateFlow()

    private var simulationJob: Job? = null
    private var snoozeJob: Job? = null

    init {
        // Calculate initial distance to any active arm
        viewModelScope.launch {
            combine(_userLatitude, _userLongitude, _armedAlarm) { lat, lon, alarm ->
                if (alarm != null) {
                    val dist = calculateDistance(lat, lon, alarm.latitude, alarm.longitude)
                    _distanceToTarget.value = dist
                    // Trigger ringing if we cross the radius
                    if (dist <= alarm.radiusInMeters && !isRinging.value) {
                        _isRinging.value = true
                    }
                } else {
                    _distanceToTarget.value = null
                }
            }.collect()
        }
    }

    fun setPermissionGranted(granted: Boolean) {
        _isPermissionGranted.value = granted
    }

    fun setRadius(meters: Double) {
        _radiusInMeters.value = meters
    }

    fun setDestinationName(name: String) {
        _destinationName.value = name
    }

    fun selectPreset(preset: LocationPreset) {
        _selectedLat.value = preset.latitude
        _selectedLon.value = preset.longitude
        _destinationName.value = preset.name
        // Center map camera on selected coordinate
        _mapCenterLat.value = preset.latitude
        _mapCenterLon.value = preset.longitude
    }

    fun selectCustomLocation(lat: Double, lon: Double, name: String = "Destino Selecionado") {
        _selectedLat.value = lat
        _selectedLon.value = lon
        _destinationName.value = name
    }

    fun clearSelection() {
        _selectedLat.value = null
        _selectedLon.value = null
        _destinationName.value = ""
    }

    fun armLocationAlarm() {
        val lat = selectedLat.value ?: return
        val lon = selectedLon.value ?: return
        val name = if (destinationName.value.isBlank()) "Destino Customizado" else destinationName.value
        val radius = radiusInMeters.value

        viewModelScope.launch {
            val locationAlarm = LocationAlarm(
                name = name,
                latitude = lat,
                longitude = lon,
                radiusInMeters = radius,
                isEnabled = true,
                isTriggered = false
            )
            val insertedId = repository.insertAlarm(locationAlarm)
            val savedAlarm = locationAlarm.copy(id = insertedId)
            _armedAlarm.value = savedAlarm

            // Start live monitor tracker
            updateDistanceToTarget()
        }
    }

    fun toggleAlarmStatus(alarm: LocationAlarm) {
        viewModelScope.launch {
            val updated = alarm.copy(isEnabled = !alarm.isEnabled)
            repository.updateAlarm(updated)
            if (updated.isEnabled) {
                _armedAlarm.value = updated
                updateDistanceToTarget()
            } else if (_armedAlarm.value?.id == alarm.id) {
                _armedAlarm.value = null
                stopRouteSimulation()
            }
        }
    }

    fun deleteAlarm(alarm: LocationAlarm) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
            if (_armedAlarm.value?.id == alarm.id) {
                _armedAlarm.value = null
                stopRouteSimulation()
                _isRinging.value = false
            }
        }
    }

    fun dismissRinging() {
        _isRinging.value = false
        stopRouteSimulation()
        val currentAlarm = _armedAlarm.value
        if (currentAlarm != null) {
            viewModelScope.launch {
                val updated = currentAlarm.copy(isEnabled = false, isTriggered = true)
                repository.updateAlarm(updated)
                _armedAlarm.value = null
            }
        }
    }

    fun snoozeAlarm() {
        _isRinging.value = false
        stopRouteSimulation()
        snoozeJob?.cancel()
        snoozeJob = viewModelScope.launch {
            // Simulate 10-second snooze for instant demonstration
            delay(10000)
            _isRinging.value = true
        }
    }

    fun updateDistanceToTarget() {
        val alarm = armedAlarm.value ?: return
        val dist = calculateDistance(userLatitude.value, userLongitude.value, alarm.latitude, alarm.longitude)
        _distanceToTarget.value = dist
        if (dist <= alarm.radiusInMeters) {
            _isRinging.value = true
        }
    }

    fun startRouteSimulation() {
        val target = armedAlarm.value ?: return
        _isSimulatingRoute.value = true
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (_isSimulatingRoute.value) {
                delay(300) // update step frequency
                val currentLat = _userLatitude.value
                val currentLon = _userLongitude.value
                val targetLat = target.latitude
                val targetLon = target.longitude

                val distance = calculateDistance(currentLat, currentLon, targetLat, targetLon)
                if (distance <= target.radiusInMeters) {
                    // Trigger ringing inside geofence
                    _isRinging.value = true
                    _isSimulatingRoute.value = false
                    break
                }

                // Walk incrementally: 15 meters step towards destination
                val stepRatio = 25.0 / distance
                val nextLat = currentLat + (targetLat - currentLat) * stepRatio
                val nextLon = currentLon + (targetLon - currentLon) * stepRatio

                _userLatitude.value = nextLat
                _userLongitude.value = nextLon
                _mapCenterLat.value = nextLat
                _mapCenterLon.value = nextLon

                _distanceToTarget.value = calculateDistance(nextLat, nextLon, targetLat, targetLon)
            }
        }
    }

    fun stopRouteSimulation() {
        _isSimulatingRoute.value = false
        simulationJob?.cancel()
    }

    fun teleportToDestination() {
        val target = armedAlarm.value ?: return
        // Keep slightly off-center (e.g. 15 meters inside the radius) to look highly authentic
        val offsetLat = -0.0001
        val offsetLon = -0.0001

        _userLatitude.value = target.latitude + offsetLat
        _userLongitude.value = target.longitude + offsetLon
        _mapCenterLat.value = target.latitude
        _mapCenterLon.value = target.longitude

        updateDistanceToTarget()
    }

    fun addNewPreset(name: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            repository.insertPreset(
                LocationPreset(
                    name = name,
                    iconName = "place",
                    latitude = latitude,
                    longitude = longitude
                )
            )
        }
    }

    fun updateMapCenter(lat: Double, lon: Double) {
        _mapCenterLat.value = lat
        _mapCenterLon.value = lon
    }

    // Haversine formula
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371e3 // Earth radius
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val deltaPhi = Math.toRadians(lat2 - lat1)
        val deltaLambda = Math.toRadians(lon2 - lon1)

        val a = Math.sin(deltaPhi / 2) * Math.sin(deltaPhi / 2) +
                Math.cos(phi1) * Math.cos(phi2) *
                Math.sin(deltaLambda / 2) * Math.sin(deltaLambda / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return r * c // meters
    }
}

class AlarmViewModelFactory(private val repository: AlarmRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AlarmViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AlarmViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
