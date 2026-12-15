package com.example.pizzeriaapp

import com.example.pizzeriaapp.util.errorCantidad
import com.example.pizzeriaapp.util.errorDireccion
import com.example.pizzeriaapp.util.errorNombre
import com.example.pizzeriaapp.util.errorTelefono
import com.example.pizzeriaapp.util.formatearTelefono
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun nombreValido_noTieneError() {
        assertNull(errorNombre("Alex Muñoz"))
    }

    @Test
    fun nombreConNumeros_tieneError() {
        assertNotNull(errorNombre("Alex123"))
    }

    @Test
    fun telefonoCon9DigitosQueEmpiezaEn9_esValido() {
        assertNull(errorTelefono("942817356"))
    }

    @Test
    fun telefonoCorto_tieneError() {
        assertNotNull(errorTelefono("94281"))
    }

    @Test
    fun direccionCorta_tieneError() {
        assertNotNull(errorDireccion("Av"))
    }

    @Test
    fun cantidadFueraDeRango_tieneError() {
        assertNotNull(errorCantidad("0"))
        assertNotNull(errorCantidad("21"))
        assertNull(errorCantidad("3"))
    }

    @Test
    fun telefonoSeFormateaConCodigoDePais() {
        assertEquals("+56 9 4281 7356", formatearTelefono("942817356"))
    }
}
