package com.example.activacorp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.activacorp.data.repository.HistorialRepository
import com.example.activacorp.model.HistorialConResponsable
import com.example.activacorp.model.enums.FiltroHistorial
import com.example.activacorp.model.uiStates.HistorialUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistorialViewModel(
    private val historialRepository: HistorialRepository
): ViewModel() {

    private val _estado = MutableStateFlow(HistorialUiState())
    val estado: StateFlow<HistorialUiState> = _estado.asStateFlow()

    init {
        obtenerTodos()
    }

    private fun aplicarFiltro(
        lista: List<HistorialConResponsable>,
        filtro: FiltroHistorial
    ): List<HistorialConResponsable> {
        return when (filtro) {
            FiltroHistorial.TODOS -> lista
            FiltroHistorial.OPORTUNIDADES -> lista.filter {
                it.titulo.contains("Oportunidad", ignoreCase = true)
            }
            FiltroHistorial.EVENTOS -> lista.filter {
                it.titulo.contains("Evento", ignoreCase = true)
            }
        }
    }

    fun onFiltroChange(nuevoFiltro: FiltroHistorial) {
        _estado.update { current ->
            current.copy(
                filtroSeleccionado = nuevoFiltro,
                historialesFiltrados = aplicarFiltro(current.historiales, nuevoFiltro)
            )
        }
    }

    fun obtenerTodos() {
        viewModelScope.launch {
            historialRepository.obtenerHistorialConResponsable()
                .catch { e ->
                    _estado.update { it.copy(mensajeError = "Error al cargar el historial: ${e.message}") }
                }
                .collect { lista ->
                    _estado.update { current ->
                        current.copy(
                            historiales = lista,
                            historialesFiltrados = aplicarFiltro(lista, current.filtroSeleccionado),
                            mensajeError = null
                        )
                    }
                }
        }
    }

    fun eliminarPorId(id: Long) {
        viewModelScope.launch {
            try {
                historialRepository.eliminarPorId(id)
                _estado.update { it.copy(mensajeError = null) }
            } catch (e: Exception) {
                _estado.update { it.copy(mensajeError = "Error al eliminar: ${e.message}") }
            }
        }
    }

}