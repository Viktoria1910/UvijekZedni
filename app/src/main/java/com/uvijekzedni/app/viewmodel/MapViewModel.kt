package com.uvijekzedni.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.model.FootballLocation
import com.uvijekzedni.app.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {
    private val repository = LocationRepository()

    private val _locations = MutableStateFlow<List<FootballLocation>>(emptyList())
    val locations: StateFlow<List<FootballLocation>> = _locations

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadLocations() }

    private fun loadLocations() {
        viewModelScope.launch {
            repository.getLocations().collect {
                _locations.value = it
                _isLoading.value = false
            }
        }
    }

    fun addLocation(location: FootballLocation) {
        viewModelScope.launch { repository.addLocation(location) }
    }

    fun deleteLocation(locationId: String) {
        viewModelScope.launch { repository.deleteLocation(locationId) }
    }
}
