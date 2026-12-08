package com.example.activacorp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.activacorp.data.local.entity.HistorialEntity
import com.example.activacorp.data.repository.HistorialRepository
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

    fun obtenerTodos() {
        viewModelScope.launch {
            historialRepository.obtenerHistorialConResponsable()
                .catch { e ->
                    _estado.update { it.copy(mensajeError = "Error al cargar el historial: ${e.message}") }
                }
                .collect { lista ->
                    _estado.update {
                        it.copy(
                            historiales = lista,
                            mensajeError = null
                        )
                    }
                }
        }
    }

    fun eliminarHistorial(historial: HistorialEntity) {
        viewModelScope.launch {
            try {
                historialRepository.eliminarPorId(historial.id)
            } catch (e: Exception) {
                _estado.update { it.copy(mensajeError = "Error al eliminar: ${e.message}") }
            }
        }
    }

}