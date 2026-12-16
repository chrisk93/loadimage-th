package com.thomas.ui.photo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.thomas.R
import com.thomas.ui.theme.Capture_photoTheme
import java.io.File

@Composable
fun NewPhotoScreen(
    imagePath: String,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PhotoFormViewModel = viewModel(factory = PhotoFormViewModel.factory(imagePath))
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    PhotoFormScreen(
        imagePath = viewModel.imagePath,
        name = uiState.name,
        description = uiState.description,
        readOnly = false,
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onAccept = viewModel::save,
        modifier = modifier
    )
}

@Composable
fun PhotoDetailScreen(
    photoId: Long,
    modifier: Modifier = Modifier,
    viewModel: PhotoDetailViewModel = viewModel(factory = PhotoDetailViewModel.factory(photoId))
) {
    val photo by viewModel.photo.collectAsState()

    photo?.let {
        PhotoFormScreen(
            imagePath = it.imagePath,
            name = it.name,
            description = it.description,
            readOnly = true,
            onNameChange = {},
            onDescriptionChange = {},
            onAccept = {},
            modifier = modifier
        )
    }
}

@Composable
fun PhotoFormScreen(
    imagePath: String,
    name: String,
    description: String,
    readOnly: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAccept: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            model = File(imagePath),
            contentDescription = stringResource(R.string.photo_content_description),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.name_label)) },
            readOnly = readOnly,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text(stringResource(R.string.description_label)) },
            readOnly = readOnly,
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        if (!readOnly) {
            Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.accept))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PhotoFormScreenEditPreview() {
    Capture_photoTheme {
        PhotoFormScreen(
            imagePath = "",
            name = "Parque",
            description = "Foto del parque",
            readOnly = false,
            onNameChange = {},
            onDescriptionChange = {},
            onAccept = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PhotoFormScreenReadOnlyPreview() {
    Capture_photoTheme {
        PhotoFormScreen(
            imagePath = "",
            name = "Parque",
            description = "Foto del parque",
            readOnly = true,
            onNameChange = {},
            onDescriptionChange = {},
            onAccept = {}
        )
    }
}
