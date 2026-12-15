package com.thomas

import android.content.Context
import androidx.room.Room
import com.thomas.data.local.AppDatabase

class AppContainer(context: Context) {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "photos.db").build()
    }
}
