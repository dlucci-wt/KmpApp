package com.example.kmpapp.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
actual fun RequestPermission(onResult: (Boolean) -> Unit) {
    LaunchedEffect(Unit) { onResult(true) }
}