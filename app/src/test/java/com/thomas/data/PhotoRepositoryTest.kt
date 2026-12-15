package com.thomas.data

import com.thomas.testutil.FakePhotoDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PhotoRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var repository: PhotoRepository

    @Before
    fun setUp() {
        repository = PhotoRepository(
            FakePhotoDao(),
            PhotoFileStorage(File(tempFolder.root, "photos"))
        )
    }

    @Test
    fun save_thenPhotosEmitsSavedPhoto() = runTest {
        repository.save("Parque", "Foto del parque", "/photos/photo_1.jpg")

        val photos = repository.photos.first()

        assertEquals(1, photos.size)
        assertEquals("Parque", photos[0].name)
        assertEquals("Foto del parque", photos[0].description)
        assertEquals("/photos/photo_1.jpg", photos[0].imagePath)
    }

    @Test
    fun save_withEmptyFields_inserts() = runTest {
        repository.save("", "", "/photos/photo_1.jpg")

        val photos = repository.photos.first()

        assertEquals(1, photos.size)
        assertEquals("", photos[0].name)
        assertEquals("", photos[0].description)
    }

    @Test
    fun getById_returnsMatchingPhoto() = runTest {
        repository.save("Primera", "Uno", "/photos/photo_1.jpg")
        repository.save("Segunda", "Dos", "/photos/photo_2.jpg")
        val second = repository.photos.first().first { it.name == "Segunda" }

        val result = repository.getById(second.id)

        assertEquals(second, result)
    }

    @Test
    fun getById_nonExistingId_returnsNull() = runTest {
        repository.save("Primera", "Uno", "/photos/photo_1.jpg")

        assertNull(repository.getById(999L))
    }

    @Test
    fun deleteImage_removesFile() {
        val file = repository.createImageFile()

        repository.deleteImage(file.absolutePath)

        assertFalse(file.exists())
    }
}
