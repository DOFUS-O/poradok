package ru.poryadok.app.ui.folders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
Check
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
CreateNewFolder
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
History
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
Info
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
Lock
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
MoreVert
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
Settings
// icons-classic: те же векторные иконки; импорт ниже через Icons.Default
Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import android.util.Size
import ru.poryadok.core.data.db.MediaType
import java.io.File
import ru.poryadok.app.R
import ru.poryadok.core.data.db.FolderRow

/**
 * Экран «Список папок» — стартовый экран (ТЗ п.7.1).
 *
 * Строка: обложка, имя, число файлов, объём, метка защиты.
 * Служебные папки скрыты по умолчанию (ТЗ п.6), переключатель — в меню тулбара.
 * Сортировка по имени / числу файлов — меню «Сортировка».
 * FAB «Новая папка», пункты «Журнал» и «Настройки» — заглушки Этапа 0
 * (реализация — Этапы 1–2/4), помечены TODO и показывают snackbar-заглушку.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderListScreen(
    state: FolderListUiState,
    isScanning: Boolean,
    progress: ScanUiProgress,
    onSortSelected: (FolderSortOrder) -> Unit,
    onToggleShowService: (Boolean) -> Unit,
    onFolderClick: (FolderRow) -> Unit,
    onNewFolderClick: () -> Unit,
    onJournalClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuOpen by remember { mutableStateOf(false) }
    var overflowMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.folders_title)) },
                    actions = {
                        // сортировка: по имени / по числу файлов (ТЗ п.7.1)
                        Box {
                            IconButton(onClick = { sortMenuOpen = true }) {
                                Icon(Icons.Default.Sort, contentDescription = stringResource(R.string.folders_sort))
                            }
                            DropdownMenu(
                                expanded = sortMenuOpen,
                                onDismissRequest = { sortMenuOpen = false },
                            ) {
                                SortItem(
                                    text = stringResource(R.string.folders_sort_by_name),
                                    selected = state.sortOrder == FolderSortOrder.BY_NAME,
                                    onClick = {
                                        onSortSelected(FolderSortOrder.BY_NAME)
                                        sortMenuOpen = false
                                    },
                                )
                                SortItem(
                                    text = stringResource(R.string.folders_sort_by_count),
                                    selected = state.sortOrder == FolderSortOrder.BY_FILE_COUNT,
                                    onClick = {
                                        onSortSelected(FolderSortOrder.BY_FILE_COUNT)
                                        sortMenuOpen = false
                                    },
                                )
                            }
                        }
                        // доп. меню: служебные папки + переходы-заглушки
                        Box {
                            IconButton(onClick = { overflowMenuOpen = true }) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.folders_more),
                                )
                            }
                            DropdownMenu(
                                expanded = overflowMenuOpen,
                                onDismissRequest = { overflowMenuOpen = false },
                            ) {
                                SortItem(
                                    text = stringResource(R.string.folders_show_service),
                                    selected = state.showServiceFolders,
                                    onClick = { onToggleShowService(!state.showServiceFolders) },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.journal_title)) },
                                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                                    onClick = {
                                        overflowMenuOpen = false
                                        onJournalClick()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.settings_title)) },
                                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                    onClick = {
                                        overflowMenuOpen = false
                                        onSettingsClick()
                                    },
                                )
                            }
                        }
                    },
                )
                if (isScanning) {
                    // прогресс индексации MediaStore -> Room (батчи по 500, ТЗ п.9)
                    val fraction = progress.fraction
                    if (fraction != null) {
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        text = stringResource(
                            R.string.folders_scanning_progress,
                            progress.processed,
                            if (progress.total > 0) progress.total else 0,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                    )
                }
            }
        },
        floatingActionButton = {
            // TODO (Этап 2): реальное создание папки; пока заглушка (ТЗ п.7.1 — кнопка есть всегда)
            androidx.compose.material3.ExtendedFloatingActionButton(
                icon = { Icon(Icons.Default.CreateNewFolder, contentDescription = null) },
                text = { Text(stringResource(R.string.folders_new_folder)) },
                onClick = onNewFolderClick,
            )
        },
    ) { innerPadding ->
        if (state.folders.isEmpty() && !isScanning) {
            EmptyLibraryHint(modifier = Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(state.folders, key = { it.path }) { row ->
                    FolderRowItem(
                        row = row,
                        onClick = { onFolderClick(row) },
                    )
                }
                if (!state.showServiceFolders) {
                    item {
                        Text(
                            text = stringResource(R.string.folders_service_hidden_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SortItem(text: String, selected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text) },
        leadingIcon = {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null)
            } else {
                Spacer(Modifier.size(24.dp))
            }
        },
        onClick = onClick,
    )
}

/** Одна строка списка: обложка | имя + счётчики | метка защиты (ТЗ п.7.1). */
@Composable
private fun FolderRowItem(
    row: FolderRow,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FolderCover(coverPath = row.coverPath)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = row.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(
                    R.string.folders_row_subtitle,
                    formatFileCount(row.fileCount),
                    formatTotalSize(row.totalSize),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (row.isProtected) {
            // метка защиты: переименование в папке запрещено (ТЗ п.6)
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = stringResource(R.string.folders_badge_protected),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
            )
        }
        if (row.isService || row.isHidden) {
            Text(
                text = stringResource(R.string.folders_badge_service),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .padding(start = if (row.isProtected) 8.dp else 0.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

/**
 * Обложка папки (ТЗ п.7.1). Полноценная миниатюра — через Coil 3 и
 * MediaStore.loadThumbnail на следующем шаде этапа (QWEN.md: свою генерацию
 * превью не делать); здесь — стабильный placeholder-квадрат в размере ячейки,
 * чтобы список был рабочим без сетевых/либных зависимостей этого шага.
 */
@Composable
private fun FolderCover(coverPath: String?) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (coverPath != null) {
            // Системная миниатюра MediaStore (QWEN.md: свою генерацию превью не делать):
            // ContentResolver.loadThumbnail解码ит в размере ячейки, без сторонних библиотек.
            val bitmap = remember(coverPath) { loadCoverBitmap(coverPath) }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Default.CreateNewFolder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        } else {
            Text("—", color = Color.Gray)
        }
    }
}

@Composable
private fun EmptyLibraryHint(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.folders_empty),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.folders_empty_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Обложка папки: берём mediaStoreId файла из индекса и грузим системную миниатюру
 * через ContentResolver.loadThumbnail (только чтение). Любая ошибка ROM/курсора —
 * null, строка остаётся с placeholder-иконкой.
 */
@Composable
private fun loadCoverBitmap(path: String?): android.graphics.Bitmap? {
    if (path == null) return null
    val context = LocalContext.current
    return remember(path) {
        runCatching {
            val projection = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.MEDIA_TYPE)
            val resolver = context.contentResolver
            var uri: Uri? = null
            for (base in listOf(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            )) {
                resolver.query(
                    base,
                    projection,
                    "${MediaStore.MediaColumns.DATA} = ?",
                    arrayOf(path),
                    null,
                )?.use { c ->
                    if (c.moveToFirst()) {
                        val idCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                        val typeCol = c.getColumnIndex(MediaStore.MediaColumns.MEDIA_TYPE)
                        val id = c.getLong(idCol)
                        val isVideo = typeCol >= 0 && c.getInt(typeCol) == MediaType.VIDEO
                        uri = ContentUris.withAppendedId(base, id)
                        val size = Size(168, 168) // ~56dp на xxhdpi, битмап только в размере ячейки
                        return@runCatching if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            resolver.loadThumbnail(uri, size, null)
                        } else {
                            null
                        }?.also { bmp -> bmp.setHasAlpha(false) } ?: run {
                            // loadThumbnail может бросить FileNotFoundException на видео — пробуем кэш-обложку
                            null
                        }.let { it }
                    }
                }
                if (uri != null) break
            }
            null
        }.getOrNull()
    }
}
