package com.example.activacorp.model

data class HistorialConResponsable(
    val id: Long,
    val titulo: String,
    val mensaje: String,
    val id_responsable: Long,
    val fecha: String,
    val nombreResponsable: String
)