package com.khnure.pzpi232.musicapp.di

import android.content.Context
import androidx.room.Room
import com.khnure.pzpi232.musicapp.data.local.MusicDatabase
import com.khnure.pzpi232.musicapp.data.remote.api.MusicApi
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.utils.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object AppModule {

    // Change to your server IP when running on a physical device
    private const val BASE_URL = "http://10.0.2.2:5000/api/"

    fun provideSessionManager(context: Context) = SessionManager(context)

    fun provideOkHttpClient(session: SessionManager): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .addInterceptor { chain ->
                val req = chain.request().newBuilder().apply {
                    session.token?.let { addHeader("Authorization", "Bearer $it") }
                }.build()
                chain.proceed(req)
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

    fun provideApi(client: OkHttpClient): MusicApi =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MusicApi::class.java)

    fun provideDatabase(context: Context): MusicDatabase =
        Room.databaseBuilder(context, MusicDatabase::class.java, "music_db")
            .fallbackToDestructiveMigration()
            .build()

    fun provideRepository(
        api: MusicApi,
        db: MusicDatabase,
        session: SessionManager
    ) = MusicRepository(api, db, session)
}
