package com.damm.files.ui.composable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.damm.files.R

@Composable
fun PermissionRequestScreen(modifier: Modifier = Modifier, onRequestPermission: () -> Unit) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.permissions_required),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(R.string.rationale),
                modifier = Modifier.padding(vertical = 16.dp)
            )
            Button(onClick = onRequestPermission) {
                Text(text = stringResource(R.string.grant))
            }
        }
    }
}
