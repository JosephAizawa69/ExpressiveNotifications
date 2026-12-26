package com.josephaizawa.expressivenotifications.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.josephaizawa.expressivenotifications.data.InstalledAppsProvider
import com.josephaizawa.expressivenotifications.ui.theme.LiquidTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AppIconImage(
    packageName: String,
    appName: String,
    appsProvider: InstalledAppsProvider,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val palette = LiquidTheme.colors
    // Check memory cache synchronously first so tab switching never flickers icons
    var bitmap by remember(packageName) {
        mutableStateOf<ImageBitmap?>(appsProvider.getCachedAppIconBitmap(packageName))
    }

    LaunchedEffect(packageName) {
        if (bitmap == null) {
            bitmap = withContext(Dispatchers.IO) {
                appsProvider.getAppIconBitmap(packageName)
            }
        }
    }

    val shape = RoundedCornerShape(13.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = appName,
            modifier = modifier
                .size(size)
                .clip(shape),
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(palette.softPillBg)
                .border(1.dp, palette.iconChipBorder, shape),
        ) {
            Text(
                text = appName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                color = palette.accentText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }
    }
}
