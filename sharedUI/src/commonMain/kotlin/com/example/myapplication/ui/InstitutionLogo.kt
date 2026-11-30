package com.example.myapplication.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.server.InstitutionBrandConfig

/**
 * Renders the connected server's real fetched icon when [InstitutionBrandConfig.iconUrl] is
 * available, falling back smoothly to the school's [InstitutionBrandConfig.shortCode] monogram.
 */
@Composable
expect fun InstitutionLogoBadge(
    institution: InstitutionBrandConfig,
    size: Dp = 36.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    modifier: Modifier = Modifier,
)
