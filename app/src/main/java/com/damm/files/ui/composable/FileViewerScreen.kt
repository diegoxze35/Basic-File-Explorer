package com.damm.files.ui.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.damm.files.R
import com.damm.files.ui.data.FileType
import com.damm.files.ui.data.TopAppBarState
import com.damm.files.ui.viewmodel.FileViewerViewModel

@Composable
fun FileViewerScreen(
    viewModel: FileViewerViewModel,
    onNavigateBack: () -> Unit,
    onConfigureTopAppBar: (TopAppBarState) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    onConfigureTopAppBar(
        TopAppBarState(
            isVisible = true,
            title = { Text(uiState.fileName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.go_back)
                    )
                }
            }
        )
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
            }

            uiState.error != null -> {
                Text(
                    text = uiState.error ?: stringResource(R.string.unknown_error),
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                when (uiState.fileType) {
                    FileType.TEXT ->
                        TextViewer(content = uiState.textContent ?: "")

                    FileType.JSON, FileType.XML ->
                        CodeViewer(content = uiState.textContent ?: "")

                    FileType.IMAGE ->
                        ImageViewer(bitmap = uiState.imageBitmap!!)

                    FileType.UNSUPPORTED ->
                        Text(stringResource(R.string.not_supported))
                }
            }
        }
    }
}

@Composable
fun TextViewer(content: String) {
    val scrollState = rememberScrollState()
    SelectionContainer(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .horizontalScroll(scrollState)
    ) {
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun CodeViewer(content: String) {
    TextField(
        value = content,
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.fillMaxSize(),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun ImageViewer(bitmap: ImageBitmap) {
    var scale by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, gestureRotation ->
                    scale *= zoom
                    rotation += gestureRotation
                    offset = offset.plus(pan)
                }
            }
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = "Imagen",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    rotationZ = rotation,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { scale = 1f; rotation = 0f; offset = Offset.Zero }) {
                Icon(Icons.Default.ZoomOut, stringResource(R.string.reset_zoom))
            }
            IconButton(onClick = { rotation += 90f }) {
                Icon(Icons.AutoMirrored.Filled.RotateRight, stringResource(R.string.rotate))
            }
        }
    }
}
