package com.demo.mygate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.demo.mygate.navigation.MyGateNavGraph
import com.demo.mygate.theme.MyGateTheme
import com.demo.mygate.viewmodels.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val uiState by mainViewModel.uiState.collectAsState()
            MyGateTheme(darkTheme = uiState.data.darkMode) {
                MyGateNavGraph(viewModel = mainViewModel)
            }
        }
    }
}