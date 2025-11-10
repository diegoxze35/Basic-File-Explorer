package com.damm.files.ui.data

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable

data class TopAppBarState(
    val isVisible: Boolean = false,
    val title: (@Composable () -> Unit) = {},
    val actions: (@Composable RowScope.() -> Unit) = {},
    val navigationIcon: (@Composable () -> Unit)? = null
)
