package com.devdoots.vyomacre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devdoots.vyomacre.ui.VyomAcreRoot
import com.devdoots.vyomacre.ui.theme.VyomAcreTheme
import com.devdoots.vyomacre.vm.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VyomAcreTheme {
                val vm: MainViewModel = viewModel()
                VyomAcreRoot(vm)
            }
        }
    }
}
