package com.freemode.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlatoTest {

    private Plato hamburguesa;

    @BeforeEach
    void preparar() {
        hamburguesa = new Plato("Hamburguesa clásica", 8.5, "Hamburguesas");
        hamburguesa.anadirPaso(new Paso("Sacar la carne y el pan", 0));
        hamburguesa.anadirPaso(new Paso("Hacer la carne a la plancha", 4));
        hamburguesa.anadirPaso(new Paso("Dar la vuelta y añadir el queso", 3));
        hamburguesa.anadirPaso(new Paso("Montar y servir", 0));
    }

    @Test
    void pasoSinMinutosNoTieneTemporizador() {
        assertFalse(new Paso("Montar", 0).tieneTemporizador());
    }

    @Test
    void pasoConMinutosTieneTemporizador() {
        assertTrue(new Paso("Freír", 5).tieneTemporizador());
    }

    @Test
    void cuentaLosPasosDeLaReceta() {
        assertEquals(4, hamburguesa.getNumeroPasos());
    }

    @Test
    void sumaSoloLosMinutosDeLosTemporizadores() {
        assertEquals(7, hamburguesa.getMinutosTotales());
    }

    @Test
    void devuelveElPasoPorSuNumero() {
        assertEquals("Hacer la carne a la plancha", hamburguesa.getPaso(2).getTexto());
    }

    @Test
    void pasoFueraDeRangoDevuelveNull() {
        assertNull(hamburguesa.getPaso(0));
        assertNull(hamburguesa.getPaso(5));
    }
}
