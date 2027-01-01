package com.example

import android.app.Application
import com.example.data.PreferencesRepository
import com.example.data.VlpDatabase
import com.example.data.VlpRepository
import com.example.media.FluentIconAtlas

class VlpApplication : Application() {
    lateinit var repository: VlpRepository
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var iconAtlas: FluentIconAtlas
        private set

    override fun onCreate() {
        super.onCreate()
        val db = VlpDatabase.getInstance(this)
        repository = VlpRepository(db.vlpDao())
        preferencesRepository = PreferencesRepository(this)
        iconAtlas = FluentIconAtlas(this)
    }
}
