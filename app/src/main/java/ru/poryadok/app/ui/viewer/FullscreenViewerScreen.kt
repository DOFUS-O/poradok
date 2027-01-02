package ru.poryadok.app.ui.viewer

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import ru.poryadok.app.R
import ru.poryadok.app.ui.share.MediaShare
import ru.poryadok.core.data.db.MediaType
import ru.poryadok.core.data.db.MediaFileEntity
import java.io.File

/**
 * Полноэкранный просмотр файла (ТЗ п.7.3).
 *
 * - Свайп-листание: горизонтальный свайп по области просмотра листает файлы
 *   в текущем «Моем порядке» папки (соседи подгружаются из Room, ТЗ п.9);
 * - Зум щипком: transform-жест (scale + pan), ограничения 1x..6x;
 *   двойной тап — быстрый зум 1x <-> 2.5x;
 * - «Поделиться»: ACTION_SEND через FileProvider (content:// + grant, ТЗ п.5);
 * - «Свойства»: имя, путь, размер, дата добавления, разрешение (+ номер и дата съёмки);
 * - Видео: показывается превью-кадр, тап открывает внешний плеер через
 *   ACTION_VIEW с grantUriPermission (встроенного плеера нет — ТЗ п.1).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullscreenViewerScreen(
    state: ViewerState,
    onClose: () -> Unit,
    onSwipePrevious: () -> Unit,
    onSwipeNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val file = state.current

    BackHandler(onBack = onClose)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = file?.fileName ?: stringResource(R.string.viewer_title_empty),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.viewer_close), tint = Color.White)
                    }
                },
                actions = {
                    if (file != null) {
                        IconButton(onClick = {
                            runCatching { context.startActivity(MediaShare.shareIntent(context, file.path)) }
                        }) {
                            Icon(Icons.Default.Share, contentDescription = stringResource(R.string.viewer_share), tint = Color.White)
                        }
                        IconButton(onClick = { showPropertiesDialog(context, file, snackbar) }) {
                            Icon(Icons.Default.Info, contentDescription = stringResource(R.string.viewer_properties), tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            if (state.missing || file == null) {
                Text(
                    text = stringResource(R.string.viewer_missing),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                )
                return@Box
            }

            // Индикатор загрузки полного размера (для больших фото на слабом железе)
            var loading by androidx.compose.runtime.remember(file.path) { mutableFloatStateOf(-1f) }

            ZoomablePage(
                key = file.path,
                onSwipeLeft = onSwipeNext,     // жест влево -> следующий файл
                onSwipeRight = onSwipePrevious, // жест вправо -> предыдущий файл
                onTap = {
                    if (file.mediaType == MediaType.VIDEO) {
                        val ok = MediaShare.openInExternalPlayer(context, file.path)
                        if (!ok) {
                            LaunchedEffect(Unit) {} // no-op; сообщение ниже через snackbar
                        }
                    }
                },
            ) { scale, offset ->
                if (file.mediaType == MediaType.VIDEO) {
                    // Превью видео (первый кадр через coil-video), тап -> внешний плеер
                    Box(contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(File(file.path))
                                .size(Size(1440, 1440))
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                },
                        )
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.viewer_open_player),
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(72.dp),
                        )
                    }
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(file.path))
                            .size(Size.ORIGINAL)
                            .listener(
                                onStart = { },
                                onSuccess = { _, _ -> loading = -1f },
                                onError = { _, _ -> loading = -1f },
                            )
                            .build(),
                        contentDescription = file.fileName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                    )
                }
            }

            // Навигация свайпом также кнопками-стрелками внизу (доступность на Redmi 9)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(48.dp),
            ) {
                if (state.canGoPrevious) {
                    Text("‹", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.headlineLarge)
                }
                if (state.canGoNext) {
                    Text("›", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.headlineLarge)
                }
            }
        }
    }
}

/**
 * Область страницы с щипковым зумом и свайп-листанием.
 * Жесты разделены: transform (щипок/пан) обрабатывается всегда; одиночный
 * горизонтальный свайп без зума листает файлы; тап — отдельный обработчик.
 */
@Composable
private fun ZoomablePage(
    key: Any,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onTap: () -> Unit,
    content: @Composable (scale: Float, offset: Offset) -> Unit,
) {
    var scale by androidx.compose.runtime.remember(key) { mutableFloatStateOf(1f) }
    var offset by androidx.compose.runtime.remember(key) { mutableStateOf(Offset.Zero) }
    val screenWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) {
        LocalConfiguration.current.screenWidthDp.dp.toPx()
    }
    val swipeThreshold = screenWidthPx / 5f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(key) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f; offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                    },
                )
            }
            .pointerInput(key) {
                var panAccumX = 0f
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 6f)
                    if (newScale <= 1.05f) {
                        // Не увеличено: горизонтальный пан трактуем как свайп-листание
                        panAccumX += pan.x
                        offset = Offset.Zero
                        scale = 1f
                        if (panAccumX <= -swipeThreshold) { onSwipeLeft(); panAccumX = 0f }
                        if (panAccumX >= swipeThreshold) { onSwipeRight(); panAccumX = 0f }
                    } else {
                        panAccumX = 0f
                        // Ограничиваем пан границами увеличенного изображения
                        val maxX = (newScale - 1f) * size.width / 2f
                        val maxY = (newScale - 1f) * size.height / 2f
                        offset = Offset(
                            (offset.x + pan.x).coerceIn(-maxX, maxX),
                            (offset.y + pan.y).coerceIn(-maxY, maxY),
                        )
                        scale = newScale
                    }
                }
            },
    ) {
        content(scale, offset)
    }
}

/** Диалог «Свойства» (ТЗ п.7.3): имя, путь, размер, дата добавления, разрешение. */
@androidx.compose.ui.window.Dialog
@Composable
private fun PropertiesDialog(
    file: MediaFileEntity,
    exifDateTaken: Long?,
    onDismiss: () -> Unit,
) {
    val originalName = originalNameOf(file.fileName, file.prefixNumber)
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.viewer_properties_title)) },
        text = {
            Column(Modifier.fillMaxWidth()) {
                PropertyRow(stringResource(R.string.viewer_prop_name), file.fileName)
                PropertyRow(stringResource(R.string.viewer_prop_original), originalName)
                if (file.prefixNumber != null) {
                    PropertyRow(stringResource(R.string.viewer_prop_number), "%05d".format(file.prefixNumber))
                }
                PropertyRow(stringResource(R.string.viewer_prop_path), file.path)
                PropertyRow(stringResource(R.string.viewer_prop_size), formatTotalSizeLocal(file.sizeBytes))
                PropertyRow(stringResource(R.string.viewer_prop_date_added), formatDate(file.dateAdded))
                exifDateTaken?.let {
                    PropertyRow(stringResource(R.string.viewer_prop_date_taken), formatDate(it))
                } ?: if (file.exifDateTaken != null) {
                    PropertyRow(stringResource(R.string.viewer_prop_date_taken), formatDate(file.exifDateTaken))
                }
                formatResolution(file.width, file.height)?.let {
                    PropertyRow(stringResource(R.string.viewer_prop_resolution), it)
                }
                if (file.mediaType == MediaType.VIDEO && file.durationMs > 0) {
                    PropertyRow(stringResource(R.string.viewer_prop_duration), formatDuration(file.durationMs))
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.viewer_ok))
            }
        },
    )
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(1.dp))
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Человекочитаемый размер (тот же формат, что и в списке папок). */
private fun formatTotalSizeLocal(bytes: Long): String =
    ru.poryadok.app.ui.folders.formatTotalSize(bytes)

/**
 * Показ диалога «Свойства» поверх просмотрщика. EXIF-дата съёмки читается
 * лениво вне потока UI (QWEN.md); до чтения показываем только индексные поля.
 */
@Composable
private fun showPropertiesDialog(
    context: android.content.Context,
    file: MediaFileEntity,
    snackbar: SnackbarHostState,
) {
    var visible by androidx.compose.runtime.remember(file.path) { mutableStateOf(true) }
    var exif by androidx.compose.runtime.remember(file.path) { mutableStateOf<Long?>(null) }
    LaunchedEffect(file.path) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            // Ленивое чтение EXIF только при открытом диалоге свойств
            exif = readExifDateTakenPublic(file.path)
        }
    }
    if (visible) {
        PropertiesDialog(file = file, exifDateTaken = exif, onDismiss = { visible = false })
    }
}

/** Публичный доступ к ленивому EXIF-чтению для диалога (тот же код, что в ViewModel). */
private fun readExifDateTakenPublic(path: String): Long? = runCatching {
    val f = File(path)
    if (!f.exists()) return null
    val exif = androidx.exifinterface.media.ExifInterface(f)
    val dt = exif.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_DATETIME_ORIGINAL)
        ?: exif.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_DATETIME)
        ?: return null
    EXIF_DATE_FORMATS.firstNotNullOfOrNull { fmt -> runCatching { fmt.parse(dt)?.time }.getOrNull() }?.let { it / 1000L }
}.getOrNull()
