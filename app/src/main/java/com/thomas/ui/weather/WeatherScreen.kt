package com.thomas.ui.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thomas.R
import com.thomas.ui.theme.Capture_photoTheme

@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    WeatherContent(
        uiState = uiState,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

@Composable
fun WeatherContent(
    uiState: WeatherUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (uiState) {
            WeatherUiState.Loading -> CircularProgressIndicator()

            is WeatherUiState.Success -> Text(
                text = stringResource(R.string.current_temperature, uiState.temperature.toString()),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            is WeatherUiState.Error -> {
                Text(
                    text = stringResource(R.string.weather_error),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                if (uiState.message.isNotBlank()) {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
                Button(onClick = onRetry) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherContentSuccessPreview() {
    Capture_photoTheme {
        WeatherContent(uiState = WeatherUiState.Success(13.9), onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherContentErrorPreview() {
    Capture_photoTheme {
        WeatherContent(uiState = WeatherUiState.Error("Unable to resolve host"), onRetry = {})
    }
}
