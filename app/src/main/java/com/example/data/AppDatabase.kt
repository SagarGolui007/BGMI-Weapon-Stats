package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface WeaponDao {
    // Favorites
    @Query("SELECT * FROM favorites")
    fun getFavorites(): Flow<List<FavoriteWeapon>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteWeapon)

    @Query("DELETE FROM favorites WHERE weaponId = :weaponId")
    suspend fun removeFavorite(weaponId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE weaponId = :weaponId LIMIT 1)")
    fun isFavorite(weaponId: String): Flow<Boolean>

    // Custom Loadouts
    @Query("SELECT * FROM custom_loadouts ORDER BY timestamp DESC")
    fun getAllLoadouts(): Flow<List<CustomLoadout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoadout(loadout: CustomLoadout)

    @Query("DELETE FROM custom_loadouts WHERE id = :id")
    suspend fun deleteLoadout(id: Int)
}

@Database(entities = [FavoriteWeapon::class, CustomLoadout::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun weaponDao(): WeaponDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bgmi_weapon_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
