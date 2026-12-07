package com.capstone.kabarkini.core.data.source.local

import com.capstone.kabarkini.core.data.source.local.entity.FavoriteEntity
import com.capstone.kabarkini.core.data.source.local.entity.HeadlineEntity
import com.capstone.kabarkini.core.data.source.local.room.NewsDao
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val newsDao: NewsDao) {
    fun getHeadlines(category: String): Flow<List<HeadlineEntity>> = newsDao.getHeadlines(category)

    suspend fun replaceHeadlines(category: String, headlines: List<HeadlineEntity>) =
        newsDao.replaceHeadlines(category, headlines)

    fun getFavorites(): Flow<List<FavoriteEntity>> = newsDao.getFavorites()

    fun isFavorite(url: String): Flow<Boolean> = newsDao.isFavorite(url)

    suspend fun insertFavorite(favorite: FavoriteEntity) = newsDao.insertFavorite(favorite)

    suspend fun deleteFavorite(url: String) = newsDao.deleteFavorite(url)
}
