package com.example.chaski

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

// Tabla favorito (Favorito de database.py).
// Un solo usuario por celular, así que la clave del lugar es la PK.
@Entity(tableName = "favorito")
data class Favorito(
    @PrimaryKey val clave: String,                  // clave del lugar, ej. "sillustani"
    val fecha: Long = System.currentTimeMillis(),   // cuándo se guardó (milisegundos)
)

// Tabla consulta = historial (Recomendacion de database.py).
// Nombre distinto porque Recomendacion ya existe en Recomendador.kt
@Entity(tableName = "consulta")
data class Consulta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,   // autoincremental
    val lugarClave: String,                              // lugar #1 que salió
    val hechos: String,                                  // hechos separados por coma
    val util: Boolean? = null,                           // feedback: true/false, null = sin votar
    val fecha: Long = System.currentTimeMillis(),
)

// Consultas SQL (Room genera la implementación con KSP)
@Dao
interface MiViajeDao {
    // Flow: se vuelve a emitir cuando cambia la tabla
    @Query("SELECT * FROM favorito ORDER BY fecha DESC")
    fun favoritos(): Flow<List<Favorito>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorito WHERE clave = :clave)")
    fun esFavorito(clave: String): Flow<Boolean>

    // suspend: fuera del hilo principal
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarFavorito(favorito: Favorito)

    @Query("DELETE FROM favorito WHERE clave = :clave")
    suspend fun quitarFavorito(clave: String)

    @Insert
    suspend fun guardarConsulta(consulta: Consulta): Long   // devuelve el id nuevo

    @Query("UPDATE consulta SET util = :util WHERE id = :id")
    suspend fun votar(id: Long, util: Boolean)

    @Query("SELECT * FROM consulta ORDER BY fecha DESC LIMIT 30")
    fun historial(): Flow<List<Consulta>>

    @Query("DELETE FROM consulta")
    suspend fun borrarHistorial()
}

// Base de datos chaski.db
// v2: agregué lugar_propio y parada_plan (PlanDatos.kt)
@Database(
    entities = [Favorito::class, Consulta::class, LugarPropio::class, ParadaPlan::class],
    version = 2,
    exportSchema = false,
)
abstract class MiViajeDb : RoomDatabase() {
    abstract fun dao(): MiViajeDao
    abstract fun planDao(): PlanDao

    companion object {
        @Volatile
        private var instancia: MiViajeDb? = null

        // singleton
        fun get(context: Context): MiViajeDb =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    MiViajeDb::class.java,
                    "chaski.db",
                ).addMigrations(MIGRACION_1_2)       // no borra favoritos ni historial
                    .build().also { instancia = it }
            }
    }
}

// de v1 a v2: solo crea las 2 tablas nuevas.
// Las columnas tienen que ser iguales a las entidades o Room se queja al abrir.
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `lugar_propio` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`nombre` TEXT NOT NULL, `categoria` TEXT NOT NULL, " +
                "`latitud` REAL NOT NULL, `longitud` REAL NOT NULL, " +
                "`foto` TEXT, `comentario` TEXT NOT NULL, `fecha` INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `parada_plan` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`tipo` TEXT NOT NULL, `clave` TEXT NOT NULL, " +
                "`orden` INTEGER NOT NULL, `fecha` INTEGER NOT NULL)"
        )
    }
}
