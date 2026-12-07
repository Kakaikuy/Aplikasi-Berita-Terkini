package com.capstone.kabarkini.core.data.source.remote

import com.capstone.kabarkini.core.data.source.remote.network.ApiResponse
import com.capstone.kabarkini.core.data.source.remote.network.ApiService
import com.capstone.kabarkini.core.data.source.remote.response.ArticleResponse
import com.capstone.kabarkini.core.data.source.remote.response.ErrorResponse
import com.capstone.kabarkini.core.data.source.remote.response.NewsResponse
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.HttpException

class RemoteDataSource(private val apiService: ApiService) {
    fun getHeadlines(category: String): Flow<ApiResponse<List<ArticleResponse>>> =
        request { apiService.getTopHeadlines(category = category) }

    fun searchNews(query: String): Flow<ApiResponse<List<ArticleResponse>>> =
        request { apiService.searchNews(query = query) }

    private fun request(call: suspend () -> NewsResponse): Flow<ApiResponse<List<ArticleResponse>>> = flow {
        val result: ApiResponse<List<ArticleResponse>> = try {
            val articles = call().articles.orEmpty().filter { it.isValid() }
            if (articles.isNotEmpty()) ApiResponse.Success(articles) else ApiResponse.Empty
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            ApiResponse.Error(parseHttpError(e))
        } catch (e: IOException) {
            ApiResponse.Error("Tidak dapat terhubung ke server. Periksa koneksi internet kamu.")
        } catch (e: Exception) {
            ApiResponse.Error(e.message ?: "Terjadi kesalahan yang tidak diketahui")
        }
        emit(result)
    }.flowOn(Dispatchers.IO)

    private fun ArticleResponse.isValid(): Boolean =
        !url.isNullOrBlank() && !title.isNullOrBlank() && title != REMOVED_MARKER

    private fun parseHttpError(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        val message = runCatching { Gson().fromJson(body, ErrorResponse::class.java)?.message }
            .getOrNull()
        return message ?: "Server error (${e.code()})"
    }

    private companion object {
        const val REMOVED_MARKER = "[Removed]"
    }
}
