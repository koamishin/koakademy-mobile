package com.example.myapplication.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Returns the device's Material You wallpaper color scheme when supported (Android 12+), or null. */
@Composable
expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?
