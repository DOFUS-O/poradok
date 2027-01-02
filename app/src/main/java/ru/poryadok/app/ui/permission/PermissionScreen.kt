package ru.poryadok.app.ui.permission

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import ru.poryadok.app.R

/**
 * Экран-инструкция по разрешениям (язык интерфейса — только русский, ТЗ п.3).
 *
 * - Шаг 1: MANAGE_EXTERNAL_STORAGE («Все файлы») — кнопка открывает системные
 *   настройки (ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, fallback на общий экран;
 *   если и он не открывается — показывается текстовая подсказка, без краша).
 * - Шаг 2: READ_MEDIA_IMAGES / READ_MEDIA_VIDEO — обычный runtime-запрос (Android 13+;
 *   на Android 11–12 уже считается выданным).
 * - Корректный возврат в приложение: на ON_RESUME (пользователь вернулся из настроек)
 *   права перепроверяются через Environment.isExternalStorageManager();
 *   если всё выдано — вызывается onGranted и показывается основной контент.
 * - Если разрешений нет — остаётся этот экран-инструкция, приложение не крашится.
 */
@Composable
fun PermissionScreen(
    repository: StoragePermissionRepositoryLocal,
    onGranted: () -> Unit,
    content: @Composable () -> Unit,
) {
    var allFilesGranted by remember { mutableStateOf(repository.hasAllFilesAccess()) }
    var mediaReadGranted by remember { mutableStateOf(repository.hasMediaReadAccess()) }
    val ready = allFilesGranted && mediaReadGranted

    // Корректный возврат в приложение: пользователь вернулся из системных настроек
    // (ON_RESUME) -> перепроверяем Environment.isExternalStorageManager() и READ_MEDIA_*.
    // Обработка ошибок внутри репозитория (runCatching) — проверка никогда не крашится.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                runCatching {
                    allFilesGranted = repository.hasAllFilesAccess()
                    mediaReadGranted = repository.hasMediaReadAccess()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(ready) {
        if (ready) onGranted()
    }

    if (ready) {
        content()
    } else {
        PermissionInstruction(
            repository = repository,
            allFilesGranted = allFilesGranted,
            mediaReadGranted = mediaReadGranted,
            onRecheck = {
                allFilesGranted = repository.hasAllFilesAccess()
                mediaReadGranted = repository.hasMediaReadAccess()
            },
        )
    }
}

@Composable
private fun PermissionInstruction(
    repository: StoragePermissionRepositoryLocal,
    allFilesGranted: Boolean,
    mediaReadGranted: Boolean,
    onRecheck: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Runtime-запрос READ_MEDIA_* (системный диалог на Android 13+).
    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { onRecheck() }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.perm_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.perm_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PermissionStepCard(
                title = stringResource(R.string.perm_step_all_files_title),
                body = stringResource(R.string.perm_step_all_files_body),
                granted = allFilesGranted,
                buttonLabel = stringResource(R.string.perm_button_settings),
            ) {
                try {
                    context.startActivity(repository.allFilesAccessSettingsIntent())
                } catch (_: ActivityNotFoundException) {
                    try {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                        )
                    } catch (_: ActivityNotFoundException) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.perm_settings_unavailable)
                            )
                        }
                    }
                }
            }

            PermissionStepCard(
                title = stringResource(R.string.perm_step_media_title),
                body = stringResource(R.string.perm_step_media_body),
                granted = mediaReadGranted,
                buttonLabel = stringResource(R.string.perm_button_media),
            ) {
                // RequestMultiplePermissions не крашится при отказе — результат
                // обрабатывается в колбэке (onRecheck); если прав нет, остаётся инструкция.
                runCatching { mediaPermissionLauncher.launch(repository.mediaReadPermissions()) }
                    .onFailure { onRecheck() }
            }

            OutlinedButton(
                onClick = onRecheck,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.perm_button_recheck))
            }

            Text(
                text = stringResource(R.string.perm_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PermissionStepCard(
    title: String,
    body: String,
    granted: Boolean,
    buttonLabel: String,
    onAction: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(
                        if (granted) R.string.perm_status_granted
                        else R.string.perm_status_not_granted
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (granted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!granted) {
                Button(onClick = onAction, modifier = Modifier.fillMaxWidth()) {
                    Text(buttonLabel)
                }
            }
        }
    }
}
