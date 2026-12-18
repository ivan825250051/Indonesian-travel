package com.indonesiatravelog.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.indonesiatravelog.app.R
import com.indonesiatravelog.app.data.CuratedMediaCatalog
import com.indonesiatravelog.app.data.CuratedProvinceCatalog
import com.indonesiatravelog.app.data.MonthlyTravelStatDto
import com.indonesiatravelog.app.ui.theme.StarYellow
import com.indonesiatravelog.app.ui.theme.TravelGreen
import com.indonesiatravelog.app.ui.theme.TravelTeal
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ConcentricLogo(
    size: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.ic_indonesian_travel_logo),
        contentDescription = "Indonesian Travel Logo",
        modifier = modifier.size(size)
    )
}

@Composable
fun NetworkImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val safeUrl = CuratedMediaCatalog.sanitizeImageUrl(url) ?: CuratedMediaCatalog.DEFAULT_BANNER_URL
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(safeUrl)
            .addHeader("User-Agent", "IndonesianTravel/1.0 (https://indonesiatravelog.app)")
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
            )
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.BrokenImage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
fun UserAvatar(
    avatarUrl: String?,
    fullName: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val initial = fullName.trim().firstOrNull()?.uppercase() ?: "T"
    val baseMod = modifier
        .size(size)
        .clip(CircleShape)
        .border(1.5.dp, TravelGreen.copy(alpha = 0.7f), CircleShape)
        .let { if (onClick != null) it.clickable { onClick() } else it }

    if (!avatarUrl.isNullOrBlank()) {
        NetworkImage(
            url = avatarUrl,
            contentDescription = fullName,
            modifier = baseMod
        )
    } else {
        Box(
            modifier = baseMod.background(
                Brush.linearGradient(listOf(TravelGreen, TravelTeal))
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}

@Composable
fun ProvinceEmblemBadge(
    provinceSlug: String,
    provinceName: String,
    coatOfArmsUrl: String?,
    modifier: Modifier = Modifier
) {
    val localRes = CuratedProvinceCatalog.emblemDrawableRes(provinceSlug)
    val customRemoteUrl = coatOfArmsUrl?.trim()?.takeIf {
        it.isNotEmpty() && !it.contains("wikimedia.org")
    }

    when {
        customRemoteUrl != null -> {
            NetworkImage(
                url = customRemoteUrl,
                contentDescription = "$provinceName Coat of Arms",
                contentScale = ContentScale.Fit,
                modifier = modifier.size(96.dp)
            )
        }
        localRes != null -> {
            Image(
                painter = painterResource(id = localRes),
                contentDescription = "$provinceName Coat of Arms",
                contentScale = ContentScale.Fit,
                modifier = modifier.size(96.dp)
            )
        }
        !coatOfArmsUrl.isNullOrBlank() -> {
            NetworkImage(
                url = coatOfArmsUrl,
                contentDescription = "$provinceName Coat of Arms",
                contentScale = ContentScale.Fit,
                modifier = modifier.size(96.dp)
            )
        }
        else -> {
            val code = CuratedMediaCatalog.provinceCode(provinceName)
            Column(
                modifier = modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC111827),
                                Color(0xCC14532D)
                            )
                        )
                    )
                    .border(2.dp, StarYellow.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = code,
                    color = StarYellow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
                Text(
                    text = "INDONESIA",
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
fun StarRatingBar(
    rating: Int,
    maxStars: Int = 5,
    starSize: Dp = 18.dp,
    onRatingChanged: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (onRatingChanged != null) 10.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val filled = i <= rating
            Icon(
                imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = "Star $i",
                tint = if (filled) StarYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(starSize)
                    .let { mod ->
                        if (onRatingChanged != null) {
                            mod.clickable { onRatingChanged(i) }
                        } else {
                            mod
                        }
                    }
            )
        }
    }
}

@Composable
fun TravelLineChart(
    year: Int,
    stats: List<MonthlyTravelStatDto>,
    modifier: Modifier = Modifier
) {
    val defaultLabels = listOf("Jan", "Feb", "Mar", "Apr", "May", "June", "July", "Aug", "Sept", "Okt", "Nov", "Des")
    val points: List<Pair<String, Float>> = if (stats.size == 12) {
        stats.sortedBy { it.monthNum }.mapIndexed { idx, dto ->
            defaultLabels.getOrElse(idx) { dto.monthLabel } to dto.travelCount.toFloat()
        }
    } else {
        defaultLabels.map { it to 0f }
    }

    var selectedIndex by remember(year, stats) { mutableIntStateOf(-1) }
    val rawMax = points.maxOfOrNull { it.second } ?: 0f
    val yMax = max(30f, ((rawMax / 5f).toInt() + 1) * 5f)
    val ySteps = listOf(yMax, yMax * 5f / 6f, yMax * 4f / 6f, yMax * 3f / 6f, yMax * 2f / 6f, yMax / 6f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val selectedText = if (selectedIndex in points.indices) {
                val (label, count) = points[selectedIndex]
                "$label $year: ${count.toInt()} trips"
            } else {
                val totalYear = points.sumOf { it.second.toInt() }
                "$year • $totalYear trips"
            }
            Text(
                text = selectedText,
                style = MaterialTheme.typography.labelLarge,
                color = if (selectedIndex >= 0) TravelGreen else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap graph",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.40f)
        val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        val lineColor = MaterialTheme.colorScheme.onSurface

        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.width(30.dp),
                horizontalAlignment = Alignment.End
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ySteps.forEach { step ->
                        Text(
                            text = step.toInt().toString(),
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = year.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .pointerInput(points) {
                            detectTapGestures { tapOffset ->
                                if (points.size > 1) {
                                    val stepX = size.width.toFloat() / (points.size - 1)
                                    val idx = (tapOffset.x / stepX).roundToInt().coerceIn(0, points.lastIndex)
                                    selectedIndex = if (selectedIndex == idx) -1 else idx
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val stepY = h / 6f
                    val stepX = if (points.size > 1) w / (points.size - 1) else w

                    for (i in 0..5) {
                        val y = i * stepY
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }
                    for (i in 1..points.lastIndex) {
                        val x = i * stepX
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }
                    // L-axis (Y left & X bottom)
                    drawLine(axisColor, Offset(0f, 0f), Offset(0f, h), strokeWidth = 2f)
                    drawLine(axisColor, Offset(0f, h), Offset(w, h), strokeWidth = 2f)

                    if (points.isNotEmpty()) {
                        val offsets = points.mapIndexed { idx, (_, value) ->
                            val x = idx * stepX
                            val ratio = (value / yMax).coerceIn(0f, 1f)
                            val y = h - (ratio * h)
                            Offset(x, y)
                        }

                        val fillPath = Path().apply {
                            moveTo(offsets.first().x, h)
                            offsets.forEach { lineTo(it.x, it.y) }
                            lineTo(offsets.last().x, h)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(TravelGreen.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )

                        val linePath = Path().apply {
                            moveTo(offsets.first().x, offsets.first().y)
                            offsets.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(
                                width = 3f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        offsets.forEachIndexed { idx, pt ->
                            val isSelected = idx == selectedIndex
                            drawCircle(
                                color = if (isSelected) TravelGreen else lineColor,
                                radius = if (isSelected) 7f else 4f,
                                center = pt
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    points.forEachIndexed { idx, (label, _) ->
                        Text(
                            text = label,
                            fontSize = 8.5.sp,
                            fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (idx == selectedIndex) TravelGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

fun readCompressedImageBytes(context: Context, uri: Uri, maxDim: Int = 1280): ByteArray? {
    return try {
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, opts)
        val width = opts.outWidth
        val height = opts.outHeight
        if (width <= 0 || height <= 0) {
            return raw
        }
        var sampleSize = 1
        while (width / sampleSize > maxDim || height / sampleSize > maxDim) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size, decodeOpts) ?: return raw
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 82, out)
        bmp.recycle()
        out.toByteArray()
    } catch (_: Exception) {
        null
    }
}

fun readRawMediaBytes(context: Context, uri: Uri): Pair<ByteArray, String>? {
    return try {
        val mime = context.contentResolver.getType(uri).orEmpty()
        if (mime.startsWith("video/")) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            bytes to "video"
        } else {
            val bytes = readCompressedImageBytes(context, uri) ?: return null
            bytes to "image"
        }
    } catch (_: Exception) {
        null
    }
}
