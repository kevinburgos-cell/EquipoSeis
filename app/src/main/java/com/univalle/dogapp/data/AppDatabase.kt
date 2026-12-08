package com.univalle.dogapp.data

import com.univalle.dogapp.model.Cita
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Cita::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun citaDao(): CitaDao

}
