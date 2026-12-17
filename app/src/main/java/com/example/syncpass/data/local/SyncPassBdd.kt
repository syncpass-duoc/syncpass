package com.example.syncpass.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.syncpass.data.local.dao.AsistenciaDao
import com.example.syncpass.data.local.dao.EventoDao
import com.example.syncpass.data.local.dao.UsuarioDao
import com.example.syncpass.data.local.entity.AsistenciaEntity
import com.example.syncpass.data.local.entity.EventoEntity
import com.example.syncpass.data.local.entity.UsuarioEntity

@Database(
    entities = [EventoEntity::class, UsuarioEntity::class, AsistenciaEntity::class],
    version = 5,
    exportSchema = false
)
abstract class SyncPassBdd : RoomDatabase() {
    abstract fun eventoDao(): EventoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun asistenciaDao(): AsistenciaDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `usuarios` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nombreUsuario` TEXT NOT NULL,
                        `contrasena` TEXT NOT NULL,
                        `tipoUsuario` TEXT NOT NULL
                    )""".trimIndent()
                )
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `asistencias` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `eventoId` INTEGER NOT NULL,
                        `codigoQr` TEXT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `sincronizado` INTEGER NOT NULL
                    )""".trimIndent()
                )
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM eventos")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE eventos ADD COLUMN latitud REAL")
                db.execSQL("ALTER TABLE eventos ADD COLUMN longitud REAL")
            }
        }
    }
}
