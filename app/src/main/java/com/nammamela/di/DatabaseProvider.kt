package com.nammamela.di

import android.content.Context
import androidx.room.Room
import com.nammamela.data.local.AppDatabase
import com.nammamela.data.repository.MelaRepository

object DatabaseProvider {
    @Volatile
    private var DB_INSTANCE: AppDatabase? = null
    
    @Volatile
    private var REPO_INSTANCE: MelaRepository? = null

    fun getDatabase(context: Context): AppDatabase {
        return DB_INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "nammamela_database"
            )
            .fallbackToDestructiveMigration()
            .build()
            DB_INSTANCE = instance
            instance
        }
    }
    
    fun getRepository(context: Context): MelaRepository {
        return REPO_INSTANCE ?: synchronized(this) {
            val repo = MelaRepository(getDatabase(context).seatDao())
            REPO_INSTANCE = repo
            repo
        }
    }
}
