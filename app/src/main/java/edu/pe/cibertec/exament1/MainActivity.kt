package edu.pe.cibertec.exament1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import edu.pe.cibertec.exament1.viewmodel.LibroViewModel
import edu.pe.cibertec.exament1.ui.screens.pantallaPrincipal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val libroViewModel: LibroViewModel by viewModels()

        setContent {
            MaterialTheme {
                pantallaPrincipal(vm = libroViewModel)
            }
        }
    }
}
