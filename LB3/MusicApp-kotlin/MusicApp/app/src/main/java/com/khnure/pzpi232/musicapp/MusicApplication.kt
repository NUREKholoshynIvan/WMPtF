package com.khnure.pzpi232.musicapp

import android.app.Application
import com.khnure.pzpi232.musicapp.di.AppModule
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.utils.SessionManager

class MusicApplication : Application() {

    lateinit var session: SessionManager
    lateinit var repository: MusicRepository

    override fun onCreate() {
        super.onCreate()
        session = AppModule.provideSessionManager(this)
        val client = AppModule.provideOkHttpClient(session)
        val api    = AppModule.provideApi(client)
        val db     = AppModule.provideDatabase(this)
        repository = AppModule.provideRepository(api, db, session)
    }
}
