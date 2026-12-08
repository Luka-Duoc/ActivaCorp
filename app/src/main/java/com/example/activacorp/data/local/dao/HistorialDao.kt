package com.example.activacorp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.activacorp.data.local.entity.HistorialEntity
import com.example.activacorp.model.HistorialConResponsable
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(historial: HistorialEntity)

    @Query("SELECT * FROM historial ORDER BY id DESC")
    fun obtenerHistorial(): Flow<List<HistorialEntity>>

    @Query("DELETE FROM historial WHERE id = :id")
    suspend fun eliminarPorId(id: Long)

    @Query("""
        SELECT 
            h.id, 
            h.titulo, 
            h.mensaje, 
            h.id_responsable, 
            h.fecha, 
            u.nombre AS nombreResponsable 
        FROM historial h 
        INNER JOIN usuarios u ON h.id_responsable = u.id 
        ORDER BY h.id DESC
    """)
    fun obtenerHistorialConResponsable(): Flow<List<HistorialConResponsable>>
}