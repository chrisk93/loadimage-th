package com.thomas.ui.home

import androidx.lifecycle.SavedStateHandle
import com.thomas.data.PhotoFileStorage
import com.thomas.data.PhotoRepository
import com.thomas.testutil.FakePhotoDao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HomeViewModelTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var repository: PhotoRepository
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        repository = PhotoRepository(
            FakePhotoDao(),
            PhotoFileStorage(File(tempFolder.root, "photos"))
        )
        savedStateHandle = SavedStateHandle()
    }

    @Test
    fun preparePhoto_createsFileAndStoresPath() {
        val viewModel = HomeViewModel(repository, savedStateHandle)

        val file = viewModel.preparePhoto()

        assertTrue(file.exists())
        assertEquals(
            file.absolutePath,
            savedStateHandle.get<String>(HomeViewModel.PENDING_PHOTO_PATH_KEY)
        )
    }

    @Test
    fun onPhotoResult_false_deletesFileAndReturnsNull() {
        val viewModel = HomeViewModel(repository, savedStateHandle)
        val file = viewModel.preparePhoto()

        val result = viewModel.onPhotoResult(false)

        assertNull(result)
        assertFalse(file.exists())
    }

    @Test
    fun onPhotoResult_true_returnsPathAndKeepsFile() {
        val viewModel = HomeViewModel(repository, savedStateHandle)
        val file = viewModel.preparePhoto()

        val result = viewModel.onPhotoResult(true)

        assertEquals(file.absolutePath, result)
        assertTrue(file.exists())
    }
}
