package com.example.syncpass.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "asistencias")
data class AsistenciaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventoId: Int,
    val codigoQr: String,
    val timestampMillis: Long,
    val sincronizado: Boolean = false
)