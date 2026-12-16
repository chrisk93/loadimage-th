package com.thomas.ui.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.thomas.PhotoApp
import com.thomas.data.PhotoRepository
import com.thomas.data.local.PhotoEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PhotoDetailViewModel(
    photoId: Long,
    repository: PhotoRepository
) : ViewModel() {

    private val _photo = MutableStateFlow<PhotoEntity?>(null)
    val photo: StateFlow<PhotoEntity?> = _photo.asStateFlow()

    init {
        viewModelScope.launch {
            _photo.value = repository.getById(photoId)
        }
    }

    companion object {
        fun factory(photoId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PhotoApp
                PhotoDetailViewModel(photoId, app.container.photoRepository)
            }
        }
    }
}
