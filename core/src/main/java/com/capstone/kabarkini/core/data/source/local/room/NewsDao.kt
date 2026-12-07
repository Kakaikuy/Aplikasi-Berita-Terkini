package com.capstone.kabarkini.core.data.source.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.capstone.kabarkini.core.data.source.local.entity.FavoriteEntity
import com.capstone.kabarkini.core.data.source.local.entity.HeadlineEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class NewsDao {
    @Query("SELECT * FROM headlines WHERE category = :category ORDER BY published_at DESC")
    abstract fun getHeadlines(category: String): Flow<List<HeadlineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertHeadlines(headlines: List<HeadlineEntity>)

    @Query("DELETE FROM headlines WHERE category = :category")
    abstract suspend fun deleteHeadlines(category: String)

    @Transaction
    open suspend fun replaceHeadlines(category: String, headlines: List<HeadlineEntity>) {
        deleteHeadlines(category)
        insertHeadlines(headlines)
    }

    @Query("SELECT * FROM favorites ORDER BY saved_at DESC")
    abstract fun getFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE url = :url)")
    abstract fun isFavorite(url: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE url = :url")
    abstract suspend fun deleteFavorite(url: String)
}
