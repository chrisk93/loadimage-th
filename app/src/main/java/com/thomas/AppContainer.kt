package com.thomas

import android.content.Context
import androidx.room.Room
import com.thomas.data.PhotoFileStorage
import com.thomas.data.PhotoRepository
import com.thomas.data.local.AppDatabase
import java.io.File

class AppContainer(context: Context) {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "photos.db").build()
    }

    val photoFileStorage: PhotoFileStorage by lazy {
        PhotoFileStorage(File(context.filesDir, "photos"))
    }

    val photoRepository: PhotoRepository by lazy {
        PhotoRepository(database.photoDao(), photoFileStorage)
    }
}
