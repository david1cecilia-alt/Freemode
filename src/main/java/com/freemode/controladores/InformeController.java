package com.freemode.controladores;

import com.freemode.datos.PedidoRepositorio;
import com.freemode.informes.InformeServicio;
import com.freemode.modelo.Pedido;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.awt.Desktop;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Pantalla "Informes": eliges la fecha y genera el PDF.
 * El controlador solo recoge la acción del usuario; el trabajo lo hace InformeServicio.
 */
public class InformeController {

    @FXML private DatePicker selectorFecha;
    @FXML private Button botonGenerar;
    @FXML private Label etiquetaEstado;

    private final PedidoRepositorio repositorio = new PedidoRepositorio(Path.of("datos", "pedidos.json"));
    private final InformeServicio servicio = new InformeServicio();

    @FXML
    private void initialize() {
        selectorFecha.setValue(LocalDate.now());
    }

    @FXML
    private void generarInforme() {
        LocalDate fecha = selectorFecha.getValue();
        if (fecha == null) {
            etiquetaEstado.setText("Elige una fecha");
            return;
        }
        Path destino = Path.of("informes", "resumen_" + fecha + ".pdf");

        // Generar el PDF tarda un poco la primera vez (compila la plantilla),
        // así que lo hago en otro hilo para no congelar la ventana.
        Task<Integer> tarea = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                destino.getParent().toFile().mkdirs();
                List<Pedido> pedidos = repositorio.cargar();
                return servicio.generarResumenDia(pedidos, fecha, destino);
            }
        };

        tarea.setOnRunning(e -> {
            botonGenerar.setDisable(true);
            etiquetaEstado.setText("Generando…");
        });
        tarea.setOnSucceeded(e -> {
            botonGenerar.setDisable(false);
            etiquetaEstado.setText("Informe generado con " + tarea.getValue() + " pedidos");
            abrirPdf(destino);
        });
        tarea.setOnFailed(e -> {
            botonGenerar.setDisable(false);
            etiquetaEstado.setText("No se pudo generar el informe");
            tarea.getException().printStackTrace();
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void abrirPdf(Path pdf) {
        // Abre el PDF con el visor que tenga el equipo
        new Thread(() -> {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(pdf.toFile());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }
}
