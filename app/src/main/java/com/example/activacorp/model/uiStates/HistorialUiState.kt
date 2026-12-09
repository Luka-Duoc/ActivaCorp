package com.example.activacorp.model.uiStates

import com.example.activacorp.model.HistorialConResponsable
import com.example.activacorp.model.enums.FiltroHistorial

data class HistorialUiState(
    val historiales: List<HistorialConResponsable> = emptyList(),
    val historialesFiltrados: List<HistorialConResponsable> = emptyList(),
    val filtroSeleccionado: FiltroHistorial = FiltroHistorial.TODOS,
    val mensajeError: String? = null
)