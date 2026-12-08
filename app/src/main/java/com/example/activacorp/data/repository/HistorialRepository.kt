package com.example.activacorp.data.repository

import com.example.activacorp.data.local.entity.HistorialEntity
import com.example.activacorp.model.HistorialConResponsable
import kotlinx.coroutines.flow.Flow

interface HistorialRepository {

    suspend fun insertar(historial: HistorialEntity)

    fun obtenerHistorial(): Flow<List<HistorialEntity>>

    suspend fun eliminarPorId(id: Long)

    fun obtenerHistorialConResponsable(): Flow<List<HistorialConResponsable>>
}