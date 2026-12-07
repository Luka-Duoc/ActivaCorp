package com.example.activacorp.data.repository

import com.example.activacorp.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.Flow

interface HistorialRepository {

    suspend fun insertar(historial: HistorialEntity)

    fun obtenerHistorial(): Flow<List<HistorialEntity>>

    suspend fun limpiarHistorial(historial: HistorialEntity)

}