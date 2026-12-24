package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.i18n.AppLanguage
import com.example.ui.admin.AdminViewModel
import com.example.ui.admin.MovaAdminScreen
import com.example.ui.theme.MovaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val context = LocalContext.current
            var activeLanguage by remember { mutableStateOf(AppLanguage.detectDeviceLanguage()) }
            val adminVm: AdminViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        AdminViewModel(
                            repository = AdminViewModel.buildRepository(context)
                        )
                    }
                }
            )
            MovaTheme(language = activeLanguage) {
                MovaAdminScreen(
                    vm = adminVm,
                    activeLanguage = activeLanguage,
                    onToggleLanguage = {
                        activeLanguage = if (activeLanguage == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}
