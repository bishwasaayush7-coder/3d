package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.MenuRepository
import com.example.ui.MenuScreen
import com.example.ui.MenuViewModel
import com.example.ui.theme.HamroCafeTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MenuViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = AppDatabase.getInstance(applicationContext)
        val repository = MenuRepository(db.menuDao())
        viewModel = ViewModelProvider(this, MenuViewModel.Factory(repository))[MenuViewModel::class.java]

        handleTableDeepLink(intent)

        setContent {
            HamroCafeTheme {
                MenuScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleTableDeepLink(intent)
    }

    private fun handleTableDeepLink(intent: Intent?) {
        val tableParam = intent?.data?.getQueryParameter("table")
        if (!tableParam.isNullOrBlank()) {
            viewModel.applyTableNumber(tableParam)
        }
    }
}
