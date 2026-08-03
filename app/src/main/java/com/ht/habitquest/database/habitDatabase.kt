package com.ht.habitquest.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ht.habitquest.data.Habit
import com.ht.habitquest.data.HabitRecord

@Database(
    entities = [Habit::class, HabitRecord::class],
    version = 2
)
abstract class HabitDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
}