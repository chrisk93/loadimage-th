package com.thomas.testutil

import com.thomas.data.local.PhotoDao
import com.thomas.data.local.PhotoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePhotoDao : PhotoDao {

    private val photos = MutableStateFlow<List<PhotoEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(photo: PhotoEntity) {
        val saved = photo.copy(id = nextId++)
        photos.update { current -> (current + saved).sortedByDescending { it.id } }
    }

    override fun getAll(): Flow<List<PhotoEntity>> = photos

    override suspend fun getById(id: Long): PhotoEntity? = photos.value.find { it.id == id }
}
