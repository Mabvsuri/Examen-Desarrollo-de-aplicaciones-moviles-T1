package edu.pe.cibertec.exament1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.pe.cibertec.exament1.model.Libro
import edu.pe.cibertec.exament1.viewmodel.LibroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun pantallaPrincipal(vm: LibroViewModel) {
    var titulo by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    var mensajeSnackbar by remember { mutableStateOf("") }
    var colorSnackbar by remember { mutableStateOf(Color.Gray) }
    val snackbarHostState = remember { SnackbarHostState() }

    var mostrarDialogoLimpiar by remember { mutableStateOf(false) }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }
    var mostrarDialogoSinLibros by remember { mutableStateOf(false) }
    var mostrarDialogoResumen by remember { mutableStateOf(false) }

    var mostrarResumen by remember { mutableStateOf(false) }

    LaunchedEffect(mensajeSnackbar) {
        if (mensajeSnackbar.isNotEmpty()) {
            snackbarHostState.showSnackbar(mensajeSnackbar)
            mensajeSnackbar = ""
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colorSnackbar,
                    contentColor = Color.White
                )
            }
        },
        floatingActionButton = {
            if (mostrarResumen) {
                FloatingActionButton(
                    onClick = { mostrarDialogoResumen = true },
                    containerColor = Color(0xFF6200EE),
                    contentColor = Color.White
                ) {
                    Text("📋", fontSize = 20.sp)
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("📚 LibroMundo", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título del libro") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = { Text("Precio (S/.)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { cantidad = it },
                    label = { Text("Cantidad") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = { Text("Categoría") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(onClick = {
                        mensajeSnackbar = when {
                            titulo.isBlank() -> "Debe ingresar el título del libro"
                            precio.toDoubleOrNull() == null || precio.toDouble() <= 0 ->
                                "El precio debe ser mayor a 0"
                            cantidad.toIntOrNull() == null || cantidad.toInt() <= 0 ->
                                "La cantidad debe ser mayor a 0"
                            categoria.isBlank() -> "Debe ingresar una categoría"
                            else -> {
                                vm.agregarLibro(titulo, precio.toDouble(), cantidad.toInt(), categoria)
                                titulo = ""
                                precio = ""
                                cantidad = ""
                                colorSnackbar = Color(0xFF4CAF50)
                                "✅ Libro agregado al carrito"
                            }
                        }
                    }) {
                        Text("AGREGAR AL CARRITO")
                    }

                    Button(onClick = {
                        if (vm.Carrito.isEmpty()) {
                            mostrarDialogoSinLibros = true
                        } else {
                            vm.calcularTotal()
                            mostrarResumen = true // habilita FAB

                            val ahorro = vm.descuento.value
                            when (vm.porcentajeDescuento.value) {
                                0 -> {
                                    mensajeSnackbar = "No hay descuento aplicado"
                                    colorSnackbar = Color.Gray
                                }
                                10 -> {
                                    mensajeSnackbar = "¡Genial! Ahorraste S/. ${"%.2f".format(ahorro)}"
                                    colorSnackbar = Color(0xFF4CAF50)
                                }
                                15 -> {
                                    mensajeSnackbar = "¡Excelente! Ahorraste S/. ${"%.2f".format(ahorro)}"
                                    colorSnackbar = Color(0xFF2196F3)
                                }
                                20 -> {
                                    mensajeSnackbar = "¡Increíble! Ahorraste S/. ${"%.2f".format(ahorro)}"
                                    colorSnackbar = Color(0xFFFFD700)
                                }
                            }
                        }
                    }) {
                        Text("CALCULAR TOTAL")
                    }
                }

                Spacer(Modifier.height(16.dp))

                LazyColumn {
                    items(vm.Carrito) { libro ->
                        TarjetaLibro(
                            libro = libro,
                            onDelete = { libroAEliminar = libro }
                        )
                    }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Divider()
                Spacer(Modifier.height(8.dp))
                Text("📊 Resumen de compra", fontWeight = FontWeight.Bold)
                Text("Subtotal: S/. ${"%.2f".format(vm.subtotal.value)}")
                Text("Descuento (${vm.porcentajeDescuento.value}%): S/. ${"%.2f".format(vm.descuento.value)}")
                Text("Total a pagar: S/. ${"%.2f".format(vm.total.value)}")
                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { mostrarDialogoLimpiar = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                ) {
                    Text("LIMPIAR CARRITO")
                }
            }
        }

        if (mostrarDialogoSinLibros) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoSinLibros = false },
                confirmButton = {
                    TextButton(onClick = { mostrarDialogoSinLibros = false }) {
                        Text("Aceptar")
                    }
                },
                title = { Text("Atención") },
                text = { Text("Debe agregar al menos un libro al carrito antes de calcular el total.") }
            )
        }

        if (mostrarDialogoResumen) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoResumen = false },
                confirmButton = {
                    TextButton(onClick = { mostrarDialogoResumen = false }) {
                        Text("Cerrar")
                    }
                },
                title = { Text("Resumen de compra") },
                text = {
                    Column {
                        Text("📚 Total de libros: ${vm.Carrito.sumOf { it.cantidad }}")
                        Text("💰 Subtotal: S/. ${"%.2f".format(vm.subtotal.value)}")
                        Text("💸 Descuento: ${vm.porcentajeDescuento.value}%")
                        Text("💵 Total a pagar: S/. ${"%.2f".format(vm.total.value)}")
                    }
                }
            )
        }

        if (mostrarDialogoLimpiar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoLimpiar = false },
                confirmButton = {
                    TextButton(onClick = {
                        vm.limpiarCarrito()
                        titulo = ""
                        precio = ""
                        cantidad = ""
                        categoria = ""
                        mostrarResumen = false
                        colorSnackbar = Color.Gray
                        mensajeSnackbar = "🧹 Carrito limpiado"
                        mostrarDialogoLimpiar = false
                    }) {
                        Text("Sí, limpiar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoLimpiar = false }) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Confirmar limpieza") },
                text = { Text("¿Está seguro de limpiar el carrito?") }
            )
        }

        libroAEliminar?.let { libro ->
            AlertDialog(
                onDismissRequest = { libroAEliminar = null },
                confirmButton = {
                    TextButton(onClick = {
                        vm.eliminarLibro(libro)
                        vm.calcularTotal()
                        libroAEliminar = null
                        colorSnackbar = Color(0xFFFF9800)
                        mensajeSnackbar = "⚠️ Libro eliminado del carrito"
                        if (vm.Carrito.isEmpty()) mostrarResumen = false
                    }) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { libroAEliminar = null }) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Eliminar libro") },
                text = { Text("¿Eliminar '${libro.titulo}' del carrito?") }
            )
        }
    }
}

@Composable
fun TarjetaLibro(libro: Libro, onDelete: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(libro.titulo, fontWeight = FontWeight.Bold)
                Text("Categoría: ${libro.categoria}")
                Text("Cantidad: ${libro.cantidad}")
                Text("Subtotal: S/. ${"%.2f".format(libro.subtotal)}")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar libro")
            }
        }
    }
}
