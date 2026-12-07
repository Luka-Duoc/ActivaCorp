package com.example.activacorp.data.repository.offlineRepositories

import com.example.activacorp.data.local.dao.HistorialDao
import com.example.activacorp.data.local.entity.HistorialEntity
import com.example.activacorp.data.repository.HistorialRepository
import kotlinx.coroutines.flow.Flow

class OfflineHistorialRepository(
    private val historialDao: HistorialDao
): HistorialRepository {

    override suspend fun insertar(historial: HistorialEntity) =
        historialDao.insertar(historial)


    override suspend fun limpiarHistorial(historial: HistorialEntity) =
        historialDao.limpiarHistorial(historial)


    override fun obtenerHistorial(): Flow<List<HistorialEntity>> =
        historialDao.obtenerHistorial()

}