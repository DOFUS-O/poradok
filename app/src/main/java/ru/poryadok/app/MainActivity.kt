package ru.poryadok.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.poryadok.app.ui.folders.FolderListScreen
import ru.poryadok.app.ui.folders.FolderListViewModel
import ru.poryadok.app.ui.grid.FolderGridViewModel
import ru.poryadok.app.ui.grid.FolderGridScreen
import ru.poryadok.app.ui.permission.PermissionScreen
import ru.poryadok.app.ui.permission.StoragePermissionRepositoryLocal
import ru.poryadok.app.ui.theme.PoryadokTheme
import ru.poryadok.core.data.db.AppDatabase
import ru.poryadok.core.data.db.FolderRow
import ru.poryadok.core.data.repo.LibraryRepository

/**
 * Единственная Activity приложения (ТЗ п.3).
 *
 * При старте проверяются разрешения:
 * - MANAGE_EXTERNAL_STORAGE (Environment.isExternalStorageManager()) — для переименований;
 * - READ_MEDIA_IMAGES / READ_MEDIA_VIDEO — для чтения MediaStore на Android 13+.
 * Если чего-то нет — показывается экран-инструкция на русском с кнопкой перехода
 * в системные настройки; при возврате права перепроверяются автоматически.
 * Без разрешений приложение НЕ крашится — просто остаётся инструкция.
 *
 * Навигация Этапа 0 — простая, без NavHost: список папок → сетка выбранной папки
 * (состояние в this; оба экрана только для чтения, ТЗ п.7.2).
 */
class MainActivity : ComponentActivity() {

    private var openedFolder: FolderRow? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val permissions = StoragePermissionRepositoryLocal(applicationContext)
        setContent {
            PoryadokTheme {
                PermissionScreen(
                    repository = permissions,
                    onGranted = { /* переход к основному контенту уже обеспечен сменой состояния в PermissionScreen */ },
                    content = { RootContent() },
                )
            }
        }
    }

    @Composable
    private fun RootContent() {
        val folder = openedFolder
        if (folder == null) {
            val db = AppDatabase.get(applicationContext)
            val repository = LibraryRepository(db, applicationContext.contentResolver)
            val viewModel = viewModel<FolderListViewModel>(
                factory = viewModelFactory { initializer { FolderListViewModel(repository) } },
            )
            val state by viewModel.uiState.collectAsState()
            LaunchedEffectScan(viewModel)
            FolderListScreen(
                state = state,
                isScanning = viewModel.isScanning.collectAsState().value,
                progress = viewModel.scanProgress.collectAsState().value,
                onSortSelected = viewModel::onSortSelected,
                onToggleShowService = viewModel::onToggleShowService,
                // тап по папке открывает сетку (Этап 0 — только чтение)
                onFolderClick = { openedFolder = it },
                onNewFolderClick = { /* TODO (Этап 2): создание папки */ },
                onJournalClick = { /* TODO (Этап 1б): журнал операций */ },
                onSettingsClick = { /* TODO (Этап 4): настройки */ },
            )
        } else {
            val db = AppDatabase.get(applicationContext)
            val gridViewModel = viewModel<FolderGridViewModel>(
                key = "grid_${folder.path}",
                factory = viewModelFactory {
                    initializer { FolderGridViewModel(db.mediaDao(), folder.path) }
                },
            )
            FolderGridScreen(
                viewModel = gridViewModel,
                folderName = folder.name,
                onBack = { openedFolder = null },
            )
        }
    }
}

/** Один запуск индексации при открытии списка папок (инкрементальный проход, ТЗ п.9). */
@Composable
private fun LaunchedEffectScan(viewModel: FolderListViewModel) {
    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.startScan(fullRescan = false)
    }
}

