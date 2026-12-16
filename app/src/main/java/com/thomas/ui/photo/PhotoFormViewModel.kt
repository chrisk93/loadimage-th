package com.thomas.ui.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.thomas.PhotoApp
import com.thomas.data.PhotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PhotoFormUiState(
    val name: String = "",
    val description: String = "",
    val isSaved: Boolean = false
)

class PhotoFormViewModel(
    val imagePath: String,
    private val repository: PhotoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoFormUiState())
    val uiState: StateFlow<PhotoFormUiState> = _uiState.asStateFlow()

    private var saveRequested = false

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun save() {
        if (saveRequested) return
        saveRequested = true
        val state = _uiState.value
        viewModelScope.launch {
            repository.save(state.name, state.description, imagePath)
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    override fun onCleared() {
        if (!saveRequested) {
            repository.deleteImage(imagePath)
        }
    }

    companion object {
        fun factory(imagePath: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PhotoApp
                PhotoFormViewModel(imagePath, app.container.photoRepository)
            }
        }
    }
}
