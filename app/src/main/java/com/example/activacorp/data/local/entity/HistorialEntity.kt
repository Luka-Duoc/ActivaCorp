package com.example.activacorp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(
    tableName = "historial",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["id_responsable"]
        )
    ],
    indices = [
        Index(value = ["id_responsable"])
    ]
)
data class HistorialEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val titulo: String = "",
    val mensaje: String = "",
    val id_responsable: Long,
    val fecha: String = obtenerFechaActual()
)

fun obtenerFechaActual(): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL"))
    return formatter.format(Date())
}