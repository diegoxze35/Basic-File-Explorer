package com.damm.files.ui.composable

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.damm.files.ui.data.TopAppBarState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopFilesAppBar(
    modifier: Modifier = Modifier,
    topAppBarState: TopAppBarState
) {
    with(topAppBarState) {
        if (isVisible) {
            TopAppBar(
                modifier = modifier,
                title = title,
                actions = actions,
                navigationIcon = navigationIcon ?: {}
            )
        }
    }
}
