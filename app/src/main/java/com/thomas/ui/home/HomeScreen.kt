package com.thomas.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thomas.R
import com.thomas.ui.theme.Capture_photoTheme

@Composable
fun HomeScreen(
    onPhotoTaken: (String) -> Unit,
    onPhotoList: () -> Unit,
    onReadRest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val context = LocalContext.current
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        viewModel.onPhotoResult(success)?.let(onPhotoTaken)
    }

    HomeContent(
        onTakePhoto = {
            val file = viewModel.preparePhoto()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            cameraLauncher.launch(uri)
        },
        onPhotoList = onPhotoList,
        onReadRest = onReadRest,
        modifier = modifier
    )
}

@Composable
fun HomeContent(
    onTakePhoto: () -> Unit,
    onPhotoList: () -> Unit,
    onReadRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = onTakePhoto, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.take_photo))
        }
        Button(onClick = onPhotoList, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.photo_list))
        }
        Button(onClick = onReadRest, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.read_rest))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    Capture_photoTheme {
        HomeContent(onTakePhoto = {}, onPhotoList = {}, onReadRest = {})
    }
}
