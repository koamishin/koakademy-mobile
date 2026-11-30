package com.example.myapplication.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.theme.SquircleShape

@Composable
actual fun InstitutionLogoBadge(
    institution: InstitutionBrandConfig,
    size: Dp,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val iconUrl = institution.iconUrl
    var bitmap by remember(iconUrl) {
        mutableStateOf<Bitmap?>(InstitutionIconStore.loadCachedBitmap(context, iconUrl))
    }

    LaunchedEffect(iconUrl) {
        if (!iconUrl.isNullOrBlank() && bitmap == null) {
            bitmap = InstitutionIconStore.fetchAndCacheBitmap(context, iconUrl)
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Surface(
            modifier = modifier.size(size),
            shape = SquircleShape,
            color = Color.White,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = institution.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding((size.value * 0.1f).dp),
            )
        }
    } else {
        Surface(
            modifier = modifier.size(size),
            shape = SquircleShape,
            color = containerColor,
            contentColor = contentColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = institution.shortCode.take(3),
                    style = if (institution.shortCode.length > 1 || size >= 40.dp) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.titleLarge
                    },
                )
            }
        }
    }
}
