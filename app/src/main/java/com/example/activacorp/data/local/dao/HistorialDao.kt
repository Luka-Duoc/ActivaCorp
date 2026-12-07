package com.example.activacorp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.activacorp.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(historial: HistorialEntity)

    @Query("SELECT * FROM historial ORDER BY id DESC")
    fun obtenerHistorial(): Flow<List<HistorialEntity>>

    @Delete
    suspend fun limpiarHistorial(historial: HistorialEntity)
}