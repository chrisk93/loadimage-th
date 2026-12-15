package com.thomas.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PhotoFileStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun createImageFile_createsDirectoryAndFileInsideIt() {
        val photosDir = File(tempFolder.root, "photos")
        assertFalse(photosDir.exists())

        val file = PhotoFileStorage(photosDir).createImageFile()

        assertTrue(photosDir.isDirectory)
        assertTrue(file.exists())
        assertEquals(photosDir, file.parentFile)
        assertTrue(file.name.matches(Regex("photo_\\d+\\.jpg")))
    }

    @Test
    fun createImageFile_consecutiveCallsGenerateDifferentNames() {
        val storage = PhotoFileStorage(File(tempFolder.root, "photos"))

        val first = storage.createImageFile()
        val second = storage.createImageFile()

        assertNotEquals(first.name, second.name)
        assertTrue(first.exists())
        assertTrue(second.exists())
    }

    @Test
    fun delete_removesExistingFile() {
        val storage = PhotoFileStorage(File(tempFolder.root, "photos"))
        val file = storage.createImageFile()

        storage.delete(file.absolutePath)

        assertFalse(file.exists())
    }

}
