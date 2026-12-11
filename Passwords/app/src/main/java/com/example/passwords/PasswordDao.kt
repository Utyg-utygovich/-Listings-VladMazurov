package com.example.passwords

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordDao {
    // По алфавиту, без разницы между большими и маленькими буквами
    @Query("SELECT * FROM passwords ORDER BY site COLLATE NOCASE")
    fun getAll(): Flow<List<PasswordEntry>>

    @Insert
    suspend fun insert(entry: PasswordEntry)

    @Delete
    suspend fun delete(entry: PasswordEntry)
}

