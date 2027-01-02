package ru.poryadok.app.ui.grid

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import ru.poryadok.app.R
import ru.poryadok.app.coil.MediaThumbnails
import ru.poryadok.app.coil.mediaUri
import ru.poryadok.core.data.db.MediaFileEntity
import ru.poryadok.core.data.db.MediaType

/**
 * Экран «Сетка папки» (ТЗ п.7.2), Этап 0 — только чтение:
 * - LazyVerticalGrid, 3 колонки по умолчанию (настройка 2–5 — Этап 4);
 * - Paging 3: страницы из Room, предзагрузка, placeholders для рядов;
 * - превью — системные миниатюры MediaStore (ContentResolver.loadThumbnail)
 *   через Coil с Exact-размером ячейки (битмапы не крупнее превью);
 * - у видео — бейдж длительности в правом нижнем углу ячейки;
 * - файлы без номера помечаются тонкой меткой «без номера» («хвост» папки).
 *
 * Выделение, drag&drop, панель действий — Этапы 1/3 (TODO ниже).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderGridScreen(
    viewModel: FolderGridViewModel,
    folderName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = viewModel.pagingFlow.collectAsLazyPagingItems()
    val sortMode by viewModel.sortMode.collectAsState()
    var sortMenuOpen by remember { mutableStateOf(false) }

    // Точный размер ячейки в пикселях: битмапы декодируются ровно в него (ТЗ п.9).
    val screenWidthPx = LocalConfiguration.current.screenWidthDp.dp
        .let { with(androidx.compose.ui.platform.LocalDensity.current) { it.roundToPx() } }
    val columns = DEFAULT_GRID_COLUMNS
    val cellPx = remember(screenWidthPx, columns) { cellSizePx(screenWidthPx, columns, gutterPx = 2) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.grid_back),
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = folderName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val count = items.itemCount
                        if (count > 0) {
                            Text(
                                text = stringResource(R.string.grid_counter, count),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { sortMenuOpen = true }) {
                            Icon(Icons.Default.Sort, contentDescription = stringResource(R.string.folders_sort))
                        }
                        DropdownMenu(
                            expanded = sortMenuOpen,
                            onDismissRequest = { sortMenuOpen = false },
                        ) {
                            SortModeItem(GridSortMode.MY_ORDER, sortMode, viewModel) { sortMenuOpen = false }
                            SortModeItem(GridSortMode.DATE_ADDED, sortMode, viewModel) { sortMenuOpen = false }
                            SortModeItem(GridSortMode.EXIF_DATE, sortMode, viewModel) { sortMenuOpen = false }
                            SortModeItem(GridSortMode.NAME, sortMode, viewModel) { sortMenuOpen = false }
                            SortModeItem(GridSortMode.SIZE, sortMode, viewModel) { sortMenuOpen = false }
                            SortModeItem(GridSortMode.TYPE, sortMode, viewModel) { sortMenuOpen = false }
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        val refreshing = items.loadState.refresh is LoadState.Loading
        val empty = items.itemCount == 0 && !refreshing && items.loadState.append !is LoadState.Loading
        if (empty) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.grid_empty), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                // итератор Paging + placeholders: ряды видны сразу, превью подгружаются
                userScrollEnabled = true,
            ) {
                itemsIndexed(
                    items = items,
                    key = { _, item -> item?.id },
                    contentType = { _, _ -> "cell" },
                ) { _, item ->
                    if (item == null) {
                        // placeholder строки ещё не загруженной страницы
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                    } else {
                        GridCell(
                            file = item,
                            cellPx = cellPx,
                            onClick = { /* TODO (Этап 4): просмотрщик файла, ТЗ п.7.3 */ },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SortModeItem(
    mode: GridSortMode,
    current: GridSortMode,
    viewModel: FolderGridViewModel,
    onPick: () -> Unit,
) {
    val labelRes = when (mode) {
        GridSortMode.MY_ORDER -> R.string.grid_sort_my_order
        GridSortMode.DATE_ADDED -> R.string.grid_sort_date_added
        GridSortMode.EXIF_DATE -> R.string.grid_sort_exif_date
        GridSortMode.NAME -> R.string.grid_sort_name
        GridSortMode.SIZE -> R.string.grid_sort_size
        GridSortMode.TYPE -> R.string.grid_sort_type
    }
    DropdownMenuItem(
        text = { Text(stringResource(labelRes)) },
        onClick = {
            viewModel.sortMode.value = mode
            // смена режима пересобирает Pager (flatMapLatest) — только перечитывание БД
            onPick()
        },
        trailingIcon = {
            if (mode == current) {
                Icon(Icons.Default.Check, contentDescription = null)
            }
        },
    )
}

/**
 * Одна ячейка сетки: миниатюра + опциональные метки.
 * Загрузка — Coil AsyncImage с ImageRequest на content:// URI коллекции MediaStore:
 * Coil внутри вызывает ContentResolver.loadThumbnail(uri, size) — системное превью
 * ровно в размере ячейки, своя генерация не делается (QWEN.md).
 */
@Composable
private fun GridCell(
    file: MediaFileEntity,
    cellPx: Int,
    onClick: () -> Unit,
) {
    val uri: Uri = mediaUri(file.mediaStoreId, file.mediaType)
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                .data(uri)
                // точный размер ячейки: битмап не крупнее превью (ТЗ п.9)
                .size(Size(cellPx, cellPx))
                .memoryCacheKey(MediaThumbnails.cacheKey(file.mediaStoreId, file.mediaType, cellPx).key)
                .crossfade(false) // на слабом железе анимация лишняя (Redmi 9)
                .build(),
            contentDescription = file.fileName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        if (file.mediaType == MediaType.VIDEO && file.durationMs > 0) {
            // бейдж длительности видео (ТЗ п.7.2)
            DurationBadge(
                durationMs = file.durationMs,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
            )
        }

        if (showsUnnumberedLabel(file.prefixNumber)) {
            // «хвост» папки: файлы без номера визуально отделены (ТЗ п.7.2)
            Text(
                text = stringResource(R.string.grid_badge_unnumbered),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
    }
}

/** Чёрный полупрозрачный бейдж «м:сс» у видео. */
@Composable
private fun DurationBadge(durationMs: Long, modifier: Modifier = Modifier) {
    Text(
        text = formatDuration(durationMs),
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}
