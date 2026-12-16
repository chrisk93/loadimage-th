package com.thomas.ui.photo

import com.thomas.data.PhotoFileStorage
import com.thomas.data.PhotoRepository
import com.thomas.testutil.FakePhotoDao
import com.thomas.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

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
    fun init_loadsPhotoById() = runTest {
        repository.save("Primera", "Uno", "/photos/photo_1.jpg")
        repository.save("Segunda", "Dos", "/photos/photo_2.jpg")
        val expected = repository.photos.first().first { it.name == "Primera" }

        val viewModel = PhotoDetailViewModel(expected.id, repository)
        advanceUntilIdle()

        assertEquals(expected, viewModel.photo.value)
    }

    @Test
    fun init_nonExistingId_leavesStateEmpty() = runTest {
        repository.save("Primera", "Uno", "/photos/photo_1.jpg")

        val viewModel = PhotoDetailViewModel(999L, repository)
        advanceUntilIdle()

        assertNull(viewModel.photo.value)
    }
}
