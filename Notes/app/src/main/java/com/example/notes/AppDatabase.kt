package com.example.notes

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Сама база данных: какие в ней таблицы и номер версии
@Database(entities = [Note::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    companion object {
        private var instance: AppDatabase? = null

        // База должна быть одна на всё приложение
        fun getInstance(context: Context): AppDatabase {
            val existing = instance
            if (existing != null) return existing
            val created = Room.databaseBuilder(context, AppDatabase::class.java, "notes.db").build()
            instance = created
            return created
        }
    }
}