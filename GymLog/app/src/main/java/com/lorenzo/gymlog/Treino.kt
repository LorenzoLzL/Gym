package com.lorenzo.gymlog

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "treinos")
data class Treino(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val exercicio: String,
    val carga: Double,
    val repeticoes: Int,
    val data: String
)

@Dao
interface TreinoDao {
    @Insert
    suspend fun inserir(treino: Treino)

    @Query("SELECT * FROM treinos ORDER BY id DESC")
    fun listar(): Flow<List<Treino>>
}

@Database(entities = [Treino::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun treinoDao(): TreinoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun obter(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "gymlog.db"
                ).build().also { INSTANCE = it }
            }
    }
}