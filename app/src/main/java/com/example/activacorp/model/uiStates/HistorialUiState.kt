package com.example.activacorp.model.uiStates

import com.example.activacorp.data.local.entity.HistorialEntity
import com.example.activacorp.model.HistorialConResponsable

data class HistorialUiState(
    val historiales: List<HistorialConResponsable> = emptyList(),
    val mensajeError: String? = null
)