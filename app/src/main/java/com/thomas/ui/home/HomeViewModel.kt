package com.thomas.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.thomas.PhotoApp
import com.thomas.data.PhotoRepository
import java.io.File

class HomeViewModel(
    private val repository: PhotoRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    fun preparePhoto(): File {
        val file = repository.createImageFile()
        savedStateHandle[PENDING_PHOTO_PATH_KEY] = file.absolutePath
        return file
    }

    fun onPhotoResult(success: Boolean): String? {
        val path = savedStateHandle.remove<String>(PENDING_PHOTO_PATH_KEY) ?: return null
        if (success) return path
        repository.deleteImage(path)
        return null
    }

    companion object {
        internal const val PENDING_PHOTO_PATH_KEY = "pending_photo_path"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PhotoApp
                HomeViewModel(app.container.photoRepository, createSavedStateHandle())
            }
        }
    }
}
