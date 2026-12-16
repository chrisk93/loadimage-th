package com.thomas.ui.photos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thomas.R
import com.thomas.data.local.PhotoEntity
import com.thomas.ui.theme.Capture_photoTheme

@Composable
fun PhotoListScreen(
    onPhotoClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PhotoListViewModel = viewModel(factory = PhotoListViewModel.Factory)
) {
    val photos by viewModel.photos.collectAsState()
    PhotoListContent(
        photos = photos,
        onPhotoClick = onPhotoClick,
        modifier = modifier
    )
}

@Composable
fun PhotoListContent(
    photos: List<PhotoEntity>,
    onPhotoClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(photos, key = { it.id }) { photo ->
            ListItem(
                headlineContent = { Text(photo.name.ifBlank { stringResource(R.string.empty) }) },
                modifier = Modifier.clickable { onPhotoClick(photo.id) }
            )
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PhotoListContentPreview() {
    Capture_photoTheme {
        PhotoListContent(
            photos = listOf(
                PhotoEntity(id = 2, name = "Parque", description = "", imagePath = ""),
                PhotoEntity(id = 1, name = "", description = "", imagePath = "")
            ),
            onPhotoClick = {}
        )
    }
}
