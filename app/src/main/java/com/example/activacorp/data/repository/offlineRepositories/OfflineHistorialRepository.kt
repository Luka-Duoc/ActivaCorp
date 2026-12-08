package com.example.activacorp.data.repository.offlineRepositories

import com.example.activacorp.data.local.dao.HistorialDao
import com.example.activacorp.data.local.entity.HistorialEntity
import com.example.activacorp.data.repository.HistorialRepository
import com.example.activacorp.model.HistorialConResponsable
import kotlinx.coroutines.flow.Flow

class OfflineHistorialRepository(
    private val historialDao: HistorialDao
): HistorialRepository {

    override suspend fun insertar(historial: HistorialEntity) =
        historialDao.insertar(historial)


    override suspend fun eliminarPorId(id: Long) =
        historialDao.eliminarPorId(id)


    override fun obtenerHistorial(): Flow<List<HistorialEntity>> =
        historialDao.obtenerHistorial()

    override fun obtenerHistorialConResponsable(): Flow<List<HistorialConResponsable>> =
        historialDao.obtenerHistorialConResponsable()
}