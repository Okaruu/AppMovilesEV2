
package com.fabiancg.bottomappbar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabiancg.bottomappbar.data.WeatherApi
import com.fabiancg.bottomappbar.data.WeatherClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(private val api: WeatherApi = WeatherClient.api) : ViewModel() {
    private val _text = MutableStateFlow("Cargando clima...")
    val text = _text.asStateFlow()

    init {
        viewModelScope.launch {
            _text.value = try {
                "San Bernardo: ${api.getCurrent().current.temperature} °C"
            } catch (e: Exception) {
                "Clima no disponible"
            }
        }
    }
}