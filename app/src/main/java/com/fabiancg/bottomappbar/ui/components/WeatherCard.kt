package com.fabiancg.bottomappbar.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fabiancg.bottomappbar.ui.WeatherViewModel

@Composable
fun WeatherCard(vm: WeatherViewModel = viewModel()) {
    val text by vm.text.collectAsState()
    Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(text)
            Text("Datos: Open-Meteo.com", style = MaterialTheme.typography.labelSmall)
        }
    }
}