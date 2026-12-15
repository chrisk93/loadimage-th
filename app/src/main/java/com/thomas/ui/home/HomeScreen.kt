package com.thomas.ui.home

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thomas.R
import com.thomas.ui.theme.Capture_photoTheme

@Composable
fun HomeScreen(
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
private fun HomeScreenPreview() {
    Capture_photoTheme {
        HomeScreen(onTakePhoto = {}, onPhotoList = {}, onReadRest = {})
    }
}
