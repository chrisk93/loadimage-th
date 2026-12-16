package com.thomas.ui.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.thomas.data.PhotoFileStorage
import com.thomas.data.PhotoRepository
import com.thomas.testutil.FakePhotoDao
import com.thomas.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var repository: PhotoRepository
    private lateinit var imageFile: File
    private lateinit var store: ViewModelStore
    private lateinit var viewModel: PhotoFormViewModel

    @Before
    fun setUp() {
        repository = PhotoRepository(
            FakePhotoDao(),
            PhotoFileStorage(File(tempFolder.root, "photos"))
        )
        imageFile = repository.createImageFile()
        store = ViewModelStore()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PhotoFormViewModel(imageFile.absolutePath, repository) as T
        }
        viewModel = ViewModelProvider(store, factory)[PhotoFormViewModel::class.java]
    }

    @Test
    fun onNameAndDescriptionChange_updateState() {
        viewModel.onNameChange("Parque")
        viewModel.onDescriptionChange("Foto del parque")

        assertEquals("Parque", viewModel.uiState.value.name)
        assertEquals("Foto del parque", viewModel.uiState.value.description)
    }

    @Test
    fun save_insertsPhotoWithEnteredValues() = runTest {
        viewModel.onNameChange("Parque")
        viewModel.onDescriptionChange("Foto del parque")

        viewModel.save()
        advanceUntilIdle()

        val photos = repository.photos.first()
        assertEquals(1, photos.size)
        assertEquals("Parque", photos[0].name)
        assertEquals("Foto del parque", photos[0].description)
        assertEquals(imageFile.absolutePath, photos[0].imagePath)
        assertTrue(viewModel.uiState.value.isSaved)
    }

    @Test
    fun save_calledTwice_insertsOnce() = runTest {
        viewModel.save()
        viewModel.save()
        advanceUntilIdle()

        assertEquals(1, repository.photos.first().size)
    }

    @Test
    fun clearedWithoutSaving_deletesImageFile() {
        store.clear()

        assertFalse(imageFile.exists())
    }
}
