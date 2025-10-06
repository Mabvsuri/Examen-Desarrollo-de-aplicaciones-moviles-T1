package edu.pe.cibertec.exament1.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import edu.pe.cibertec.exament1.model.Libro

class LibroViewModel : ViewModel() {

    var Carrito = mutableStateListOf<Libro>()
        private set

    var subtotal = mutableStateOf(0.0)
    var descuento = mutableStateOf(0.0)
    var total = mutableStateOf(0.0)
    var porcentajeDescuento = mutableStateOf(0)

    fun agregarLibro(titulo: String, precio: Double, cantidad: Int, categoria: String){

        val nuevo = Libro(
            titulo = titulo,
            precio = precio,
            cantidad = cantidad,
            categoria = categoria,
            subtotal = precio * cantidad
        )
        Carrito.add(nuevo)
        calcularTotal()
    }

    fun calcularTotal(){
        val nuevoSubtotal = Carrito.sumOf { it.subtotal }
        val totalLibros = Carrito.sumOf { it.cantidad }

        val nuevoDescuentoPorcentaje = when {
            totalLibros in 3..5 -> 10
            totalLibros in 6..10 -> 15
            totalLibros >= 11 -> 20
            else -> 0
        }
        val nuevoDescuento = nuevoSubtotal * nuevoDescuentoPorcentaje / 100
        val nuevoTotal = nuevoSubtotal - nuevoDescuento

        subtotal.value = nuevoSubtotal
        descuento.value = nuevoDescuento
        total.value = nuevoTotal
        porcentajeDescuento.value = nuevoDescuentoPorcentaje
    }

    fun eliminarLibro(libro : Libro){
        Carrito.remove(libro)
        calcularTotal()
    }

    fun limpiarCarrito(){
        Carrito.clear()
        calcularTotal()
    }
}