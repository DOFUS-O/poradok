package ru.poryadok.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.poryadok.app.ui.PlaceholderScreen
import ru.poryadok.app.ui.permission.PermissionScreen
import ru.poryadok.app.ui.permission.StoragePermissionRepositoryLocal
import ru.poryadok.app.ui.theme.PoryadokTheme

/**
 * Единственная Activity приложения (ТЗ п.3).
 *
 * При старте проверяются разрешения:
 * - MANAGE_EXTERNAL_STORAGE (Environment.isExternalStorageManager()) — для переименований;
 * - READ_MEDIA_IMAGES / READ_MEDIA_VIDEO — для чтения MediaStore на Android 13+.
 * Если чего-то нет — показывается экран-инструкция на русском с кнопкой перехода
 * в системные настройки; при возврате права перепроверяются автоматически.
 * Без разрешений приложение НЕ крашится — просто остаётся инструкция.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val permissions = StoragePermissionRepositoryLocal(applicationContext)
        setContent {
            PoryadokTheme {
                PermissionScreen(
                    repository = permissions,
                    onGranted = { /* переход к основному контенту уже обеспечен сменой состояния в PermissionScreen */ },
                    content = { PlaceholderScreen() },
                )
            }
        }
    }
}
