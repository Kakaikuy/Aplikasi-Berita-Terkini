package com.capstone.kabarkini.core.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.capstone.kabarkini.core.BuildConfig
import com.capstone.kabarkini.core.data.NewsRepository
import com.capstone.kabarkini.core.data.SettingRepository
import com.capstone.kabarkini.core.data.source.local.LocalDataSource
import com.capstone.kabarkini.core.data.source.local.preferences.SettingPreferences
import com.capstone.kabarkini.core.data.source.local.room.NewsDatabase
import com.capstone.kabarkini.core.data.source.local.security.DatabasePassphrase
import com.capstone.kabarkini.core.data.source.remote.RemoteDataSource
import com.capstone.kabarkini.core.data.source.remote.network.ApiService
import com.capstone.kabarkini.core.data.source.remote.security.CertificatePins
import com.capstone.kabarkini.core.domain.repository.INewsRepository
import com.capstone.kabarkini.core.domain.repository.ISettingRepository
import java.util.concurrent.TimeUnit
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val databaseModule = module {
    single { DatabasePassphrase(androidContext()) }
    single {
        System.loadLibrary("sqlcipher")
        val factory = SupportOpenHelperFactory(get<DatabasePassphrase>().get())
        Room.databaseBuilder(androidContext(), NewsDatabase::class.java, "kabarkini_secure.db")
            .openHelperFactory(factory)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<NewsDatabase>().newsDao() }
    single {
        PreferenceDataStoreFactory.create {
            androidContext().preferencesDataStoreFile("settings")
        }
    }
}

val networkModule = module {
    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("X-Api-Key")
        }
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("X-Api-Key", BuildConfig.NEWS_API_KEY)
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .certificatePinner(CertificatePins.pinner)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(get())
            .build()
            .create(ApiService::class.java)
    }
}

val repositoryModule = module {
    single { LocalDataSource(get()) }
    single { RemoteDataSource(get()) }
    single { SettingPreferences(get()) }
    single<INewsRepository> { NewsRepository(get(), get()) }
    single<ISettingRepository> { SettingRepository(get()) }
}

val coreModules = listOf(databaseModule, networkModule, repositoryModule)
