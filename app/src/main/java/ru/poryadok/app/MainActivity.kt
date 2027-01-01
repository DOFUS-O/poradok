package ru.poryadok.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.poryadok.app.ui.PlaceholderScreen
import ru.poryadok.app.ui.theme.PoryadokTheme

/**
 * Единственная Activity приложения (ТЗ п.3).
 * Экраны Этапа 0 будут добавлены поверх этой заглушки.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoryadokTheme {
                PlaceholderScreen()
            }
        }
    }
}
