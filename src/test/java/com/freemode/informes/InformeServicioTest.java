package com.freemode.informes;

import com.freemode.modelo.EstadoPedido;
import com.freemode.modelo.LineaPedido;
import com.freemode.modelo.Pedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InformeServicioTest {

    private final InformeServicio servicio = new InformeServicio();

    private Pedido pedido(int num, LocalDateTime entrada, int minutos, boolean listo) {
        Pedido p = new Pedido(num, entrada);
        p.anadirLinea(new LineaPedido("Hamburguesa clásica", 2, 8.5));
        p.anadirLinea(new LineaPedido("Refresco", 1, 2.2));
        if (listo) {
            p.marcarListo(entrada.plusMinutes(minutos));
        }
        return p;
    }

    @Test
    void totalYEsperaDelPedido() {
        Pedido p = pedido(1, LocalDateTime.of(2026, 12, 12, 13, 0), 12, true);
        assertEquals(19.2, p.getTotal(), 0.001);
        assertEquals(12, p.getMinutosEspera());
        assertEquals("2× Hamburguesa clásica, 1× Refresco", p.getResumenPlatos());
    }

    @Test
    void filtraPorFechaYSoloPedidosListos() {
        List<Pedido> todos = List.of(
                pedido(1, LocalDateTime.of(2026, 12, 12, 13, 0), 10, true),
                pedido(2, LocalDateTime.of(2026, 12, 12, 21, 0), 10, false),   // sin terminar
                pedido(3, LocalDateTime.of(2026, 12, 13, 13, 0), 10, true));   // otro día
        List<Pedido> resultado = servicio.filtrarPorFecha(todos, LocalDate.of(2026, 12, 12));
        assertEquals(1, resultado.size());
        assertEquals(EstadoPedido.LISTO, resultado.get(0).getEstado());
    }

    @Test
    void calculaFranjaComidaYCena() {
        assertEquals("Comida", servicio.calcularFranja(pedido(1, LocalDateTime.of(2026, 12, 12, 16, 59), 5, true)));
        assertEquals("Cena", servicio.calcularFranja(pedido(2, LocalDateTime.of(2026, 12, 12, 17, 0), 5, true)));
    }

    @Test
    void platoMasVendidoSumaUnidades() {
        List<Pedido> pedidos = List.of(
                pedido(1, LocalDateTime.of(2026, 12, 12, 13, 0), 5, true),
                pedido(2, LocalDateTime.of(2026, 12, 12, 14, 0), 5, true));
        assertEquals("Hamburguesa clásica (4 uds.)", servicio.platoMasVendido(pedidos));
    }

    @Test
    void generaElPdf(@TempDir Path carpeta) throws Exception {
        Path pdf = carpeta.resolve("resumen.pdf");
        List<Pedido> pedidos = List.of(pedido(1, LocalDateTime.of(2026, 12, 12, 13, 0), 10, true));
        int n = servicio.generarResumenDia(pedidos, LocalDate.of(2026, 12, 12), pdf);
        assertEquals(1, n);
        assertTrue(Files.size(pdf) > 0);
    }

    @Test
    void generaPdfAunqueNoHayaPedidos(@TempDir Path carpeta) throws Exception {
        Path pdf = carpeta.resolve("vacio.pdf");
        int n = servicio.generarResumenDia(List.of(), LocalDate.of(2026, 12, 25), pdf);
        assertEquals(0, n);
        assertTrue(Files.exists(pdf));
    }
}
