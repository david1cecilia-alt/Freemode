package com.freemode.demo;

import com.freemode.datos.PedidoRepositorio;
import com.freemode.informes.InformeServicio;
import com.freemode.modelo.Pedido;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Prueba rápida: carga los pedidos de ejemplo y genera el PDF de un día. */
public class GenerarInformeDemo {

    public static void main(String[] args) throws Exception {
        LocalDate fecha = (args.length > 0) ? LocalDate.parse(args[0]) : LocalDate.of(2026, 12, 12);

        PedidoRepositorio repo = new PedidoRepositorio(Path.of("pedidos.json"));
        List<Pedido> pedidos;
        try (Reader r = new InputStreamReader(
                GenerarInformeDemo.class.getResourceAsStream("/datos/pedidos_ejemplo.json"),
                StandardCharsets.UTF_8)) {
            pedidos = repo.leer(r);
        }

        Path destino = Path.of("informes", "resumen_" + fecha + ".pdf");
        destino.getParent().toFile().mkdirs();

        int n = new InformeServicio().generarResumenDia(pedidos, fecha, destino);
        System.out.println("Informe generado con " + n + " pedidos: " + destino.toAbsolutePath());
    }
}
