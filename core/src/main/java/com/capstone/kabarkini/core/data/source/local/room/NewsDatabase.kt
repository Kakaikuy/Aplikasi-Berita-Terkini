package com.capstone.kabarkini.core.data.source.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.capstone.kabarkini.core.data.source.local.entity.FavoriteEntity
import com.capstone.kabarkini.core.data.source.local.entity.HeadlineEntity

@Database(
    entities = [HeadlineEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
}
