package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.AppFontChoice
import com.example.domain.AppPaletteTheme
import com.example.domain.MoneyMath
import com.example.ui.MainViewModel
import com.example.ui.TajerProApp
import com.example.ui.theme.TajerProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()
            val appLanguage by mainViewModel.appLanguage.collectAsStateWithLifecycle()
            val showDecimals by mainViewModel.showDecimals.collectAsStateWithLifecycle()
            MoneyMath.showDecimalsDefault = showDecimals
            TajerProTheme(
                themeMode = themeMode,
                palette = AppPaletteTheme.fromCode(settings?.colorPalette),
                fontChoice = AppFontChoice.fromCode(settings?.fontFamily),
                fontScale = settings?.fontScale ?: 1.0f,
                boldTextMode = settings?.boldTextMode ?: false,
                language = appLanguage
            ) {
                TajerProApp(viewModel = mainViewModel)
            }
        }
    }
}
