package com.thomas.data

import com.thomas.data.local.PhotoDao
import com.thomas.data.local.PhotoEntity
import kotlinx.coroutines.flow.Flow
import java.io.File

class PhotoRepository(
    private val dao: PhotoDao,
    private val fileStorage: PhotoFileStorage
) {

    val photos: Flow<List<PhotoEntity>> = dao.getAll()

    suspend fun getById(id: Long): PhotoEntity? = dao.getById(id)

    suspend fun save(name: String, description: String, imagePath: String) {
        dao.insert(PhotoEntity(name = name, description = description, imagePath = imagePath))
    }

    fun createImageFile(): File = fileStorage.createImageFile()

    fun deleteImage(path: String) {
        fileStorage.delete(path)
    }
}
