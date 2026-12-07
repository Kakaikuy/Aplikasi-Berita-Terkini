package com.capstone.kabarkini.core.fake

import com.capstone.kabarkini.core.data.source.local.entity.FavoriteEntity
import com.capstone.kabarkini.core.data.source.local.entity.HeadlineEntity
import com.capstone.kabarkini.core.data.source.local.room.NewsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeNewsDao : NewsDao() {

    val headlines = MutableStateFlow<List<HeadlineEntity>>(emptyList())
    val favorites = MutableStateFlow<List<FavoriteEntity>>(emptyList())

    override fun getHeadlines(category: String): Flow<List<HeadlineEntity>> =
        headlines.map { list -> list.filter { it.category == category } }

    override suspend fun insertHeadlines(headlines: List<HeadlineEntity>) {
        this.headlines.update { current -> current + headlines }
    }

    override suspend fun deleteHeadlines(category: String) {
        headlines.update { current -> current.filterNot { it.category == category } }
    }

    override fun getFavorites(): Flow<List<FavoriteEntity>> =
        favorites.map { list -> list.sortedByDescending { it.savedAt } }

    override fun isFavorite(url: String): Flow<Boolean> = favorites.map { list -> list.any { it.url == url } }

    override suspend fun insertFavorite(favorite: FavoriteEntity) {
        favorites.update { current -> current.filterNot { it.url == favorite.url } + favorite }
    }

    override suspend fun deleteFavorite(url: String) {
        favorites.update { current -> current.filterNot { it.url == url } }
    }
}
