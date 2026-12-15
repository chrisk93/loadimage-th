package com.thomas.data

import java.io.File

class PhotoFileStorage(private val photosDir: File) {

    fun createImageFile(): File {
        photosDir.mkdirs()
        var timestamp = System.currentTimeMillis()
        var file = File(photosDir, "photo_$timestamp.jpg")
        while (!file.createNewFile()) {
            timestamp++
            file = File(photosDir, "photo_$timestamp.jpg")
        }
        return file
    }

    fun delete(path: String) {
        File(path).delete()
    }
}
