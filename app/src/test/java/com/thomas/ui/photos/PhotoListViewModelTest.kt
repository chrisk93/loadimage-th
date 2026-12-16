package com.thomas.ui.photos

import com.thomas.data.PhotoFileStorage
import com.thomas.data.PhotoRepository
import com.thomas.testutil.FakePhotoDao
import com.thomas.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoListViewModelTest {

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
    fun photos_withoutPhotos_isEmpty() = runTest {
        val viewModel = PhotoListViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.photos.collect {} }
        advanceUntilIdle()

        assertTrue(viewModel.photos.value.isEmpty())
    }

    @Test
    fun photos_afterInsert_emitsUpdatedListNewestFirst() = runTest {
        val viewModel = PhotoListViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.photos.collect {} }

        repository.save("Primera", "Uno", "/photos/photo_1.jpg")
        repository.save("Segunda", "Dos", "/photos/photo_2.jpg")
        advanceUntilIdle()

        assertEquals(listOf("Segunda", "Primera"), viewModel.photos.value.map { it.name })
    }
}
