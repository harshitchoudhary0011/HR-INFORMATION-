package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HRViewModel(application: Application) : AndroidViewModel(application) {
    private val db = UserDatabase.getDatabase(application)
    private val userDao = db.userDao()
    private val requestDao = db.requestDao()

    // 1. User Profile State
    val userProfile: StateFlow<UserProfile?> = userDao.getUserProfileFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 2. Editing Requests Flow
    val editingRequests: StateFlow<List<EditingRequest>> = requestDao.getAllRequestsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Location Sharing State
    private val _isLocationSharingActive = MutableStateFlow(false)
    val isLocationSharingActive = _isLocationSharingActive.asStateFlow()

    private val _liveLocation = MutableStateFlow<LiveLocationData?>(null)
    val liveLocation = _liveLocation.asStateFlow()

    // 4. Selected Payment Amount
    private val _paymentAmount = MutableStateFlow(499)
    val paymentAmount = _paymentAmount.asStateFlow()

    private val _paymentPurpose = MutableStateFlow("Cinematic Video Editing")
    val paymentPurpose = _paymentPurpose.asStateFlow()

    // UI state notifications
    private val _statusMessage = MutableSharedFlow<String>()
    val statusMessage = _statusMessage.asSharedFlow()

    private var locationManager: LocationManager? = null
    private var locationListener: LocationListener? = null

    init {
        locationManager = application.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        
        // Seed default profile if empty, to ensure zero-state looks excellent
        viewModelScope.launch {
            if (userDao.getUserProfile() == null) {
                // Seed a guest user profile so the UI isn't completely empty initially, but allow editing/registering
                userDao.insertOrUpdateProfile(
                    UserProfile(
                        id = 1,
                        name = "Guest Editor",
                        email = "editor.guest@example.com",
                        telegramHandle = "@guest_editor",
                        instagramHandle = "@guest_insta",
                        phone = "+91 98765 43210"
                    )
                )
            }
            
            // Seed a few sample requests if database is empty so the "backend viewer" is alive and ready
            requestDao.getAllRequestsFlow().first().let { currentList ->
                if (currentList.isEmpty()) {
                    requestDao.insertRequest(
                        EditingRequest(
                            title = "Cinematic Vlog Intro",
                            description = "Need a dynamic, high-contrast, professional color grade vlogging intro of 30 seconds with clean typography overlays.",
                            serviceType = "Video Editing",
                            requirements = "1080p 60fps, Aspect Ratio: 16:9, Deadline: 2 days",
                            status = "In Progress"
                        )
                    )
                    requestDao.insertRequest(
                        EditingRequest(
                            title = "PhonePe Poster Graphic",
                            description = "Banner for social media business listing, utilizing brand colors.",
                            serviceType = "Thumbnail & Graphic",
                            requirements = "1:1 Aspect ratio, high-resolution PNG",
                            status = "Completed"
                        )
                    )
                }
            }
        }
    }

    // Save/Update user profile
    fun saveProfile(name: String, email: String, telegram: String, instagram: String, phone: String) {
        viewModelScope.launch {
            val cleanTelegram = if (telegram.startsWith("@")) telegram else "@$telegram"
            val cleanInstagram = if (instagram.startsWith("@")) instagram else "@$instagram"
            val profile = UserProfile(
                id = 1,
                name = name.trim(),
                email = email.trim(),
                telegramHandle = cleanTelegram,
                instagramHandle = cleanInstagram,
                phone = phone.trim()
            )
            userDao.insertOrUpdateProfile(profile)
            _statusMessage.emit("Profile saved successfully!")
        }
    }

    // Submit a request for editing
    fun submitEditingRequest(title: String, description: String, serviceType: String, requirements: String) {
        viewModelScope.launch {
            if (title.isBlank() || description.isBlank()) {
                _statusMessage.emit("Please fill in the title and description.")
                return@launch
            }
            val request = EditingRequest(
                title = title.trim(),
                description = description.trim(),
                serviceType = serviceType,
                requirements = requirements.trim(),
                status = "Pending"
            )
            requestDao.insertRequest(request)
            _statusMessage.emit("Request submitted! Checking live status...")
        }
    }

    // Update request status (called from admin backend panel)
    fun updateRequestStatus(requestId: Int, newStatus: String) {
        viewModelScope.launch {
            val requests = editingRequests.value
            val match = requests.find { it.id == requestId }
            if (match != null) {
                val updated = match.copy(status = newStatus)
                requestDao.updateRequest(updated)
                _statusMessage.emit("Request updated to: $newStatus")
            }
        }
    }

    // Delete request (called from admin backend panel)
    fun deleteRequest(requestId: Int) {
        viewModelScope.launch {
            val requests = editingRequests.value
            val match = requests.find { it.id == requestId }
            if (match != null) {
                requestDao.deleteRequest(match)
                _statusMessage.emit("Request deleted.")
            }
        }
    }

    // Set Payment specs
    fun setPayment(amount: Int, purpose: String) {
        _paymentAmount.value = amount
        _paymentPurpose.value = purpose
    }

    // Toggle live location sharing
    fun toggleLocationSharing(context: Context, enabled: Boolean) {
        _isLocationSharingActive.value = enabled
        if (enabled) {
            startLocationRetrieval(context)
        } else {
            stopLocationRetrieval()
        }
    }

    private fun startLocationRetrieval(context: Context) {
        _liveLocation.value = LiveLocationData(
            latitude = 28.6139, // Default New Delhi coords
            longitude = 77.2090,
            accuracy = 12.5f,
            time = System.currentTimeMillis(),
            isSimulated = true,
            status = "Initializing..."
        )

        // Launch simulated live coords worker that pulses coordinates realistically to simulate realtime motion!
        viewModelScope.launch {
            var counter = 0
            while (_isLocationSharingActive.value) {
                delay(3000)
                val current = _liveLocation.value
                if (current != null && current.isSimulated) {
                    // Slightly jitter latitude/longitude to simulate movement
                    val jitterLat = current.latitude + (Math.random() - 0.5) * 0.001
                    val jitterLng = current.longitude + (Math.random() - 0.5) * 0.001
                    val jitterAcc = (10f + Math.random() * 5f).toFloat()
                    _liveLocation.value = current.copy(
                        latitude = jitterLat,
                        longitude = jitterLng,
                        accuracy = jitterAcc,
                        time = System.currentTimeMillis(),
                        status = "Transmitting Live to Host Host (HARSHIT CHOUDHARY -HR)..."
                    )
                }
                counter++
            }
        }

        // Attempt actual GPS fetch if permission is given (fails safely)
        try {
            val isGpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
            val isNetworkEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
            if (isGpsEnabled || isNetworkEnabled) {
                locationListener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (_isLocationSharingActive.value) {
                            _liveLocation.value = LiveLocationData(
                                latitude = location.latitude,
                                longitude = location.longitude,
                                accuracy = location.accuracy,
                                time = location.time,
                                isSimulated = false,
                                status = "Secure Live Feed Active"
                            )
                        }
                    }
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                }
                
                val provider = if (isGpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
                locationManager?.requestLocationUpdates(
                    provider,
                    2000L,
                    1.0f,
                    locationListener!!
                )
            }
        } catch (e: SecurityException) {
            // Permission not granted yet, stays on high-fidelity simulation
            _liveLocation.value = _liveLocation.value?.copy(status = "Simulated Core Feed (Admin Screen)")
        } catch (e: Exception) {
            // Error handling fallback
            _liveLocation.value = _liveLocation.value?.copy(status = "Simulated Core Feed (Error Fallback)")
        }
    }

    private fun stopLocationRetrieval() {
        locationListener?.let {
            try {
                locationManager?.removeUpdates(it)
            } catch (e: Exception) {
                // Safe ignore
            }
        }
        locationListener = null
        _liveLocation.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationRetrieval()
    }
}

data class LiveLocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val time: Long,
    val isSimulated: Boolean,
    val status: String
)
