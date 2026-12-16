package com.thomas.ui.photos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.thomas.PhotoApp
import com.thomas.data.PhotoRepository
import com.thomas.data.local.PhotoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class PhotoListViewModel(repository: PhotoRepository) : ViewModel() {

    val photos: StateFlow<List<PhotoEntity>> = repository.photos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PhotoApp
                PhotoListViewModel(app.container.photoRepository)
            }
        }
    }
}
