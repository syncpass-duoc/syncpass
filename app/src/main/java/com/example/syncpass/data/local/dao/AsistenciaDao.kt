package com.example.syncpass.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.syncpass.data.local.entity.AsistenciaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AsistenciaDao {
    @Insert
    suspend fun insertar(asistencia: AsistenciaEntity): Long

    @Query("SELECT * FROM asistencias ORDER BY timestampMillis DESC")
    fun observarAsistencias(): Flow<List<AsistenciaEntity>>

    @Query("SELECT COUNT(*) FROM asistencias WHERE sincronizado = 0")
    fun observarPendientes(): Flow<Int>
}