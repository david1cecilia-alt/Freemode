package com.freemode.informes;

import com.freemode.modelo.EstadoPedido;
import com.freemode.modelo.LineaPedido;
import com.freemode.modelo.Pedido;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Genera el informe "Resumen del día" en PDF a partir de los pedidos. */
public class InformeServicio {

    private static final String PLANTILLA = "/informes/resumen_dia.jrxml";
    private static final int HORA_INICIO_CENA = 17;   // antes de las 17:00 es comida

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));

    private JasperReport informeCompilado;   // se compila una vez y se reutiliza

    /**
     * Genera el PDF del día indicado.
     * @return número de pedidos que han entrado en el informe
     */
    public int generarResumenDia(List<Pedido> todos, LocalDate fecha, Path destino) throws JRException {
        // 1. Filtro: solo pedidos de esa fecha que estén terminados
        List<Pedido> delDia = filtrarPorFecha(todos, fecha);

        // 2. Preparo las filas (ordenadas por hora para que el grupo por franja salga bien)
        List<FilaInforme> filas = new ArrayList<>();
        for (Pedido p : delDia) {
            filas.add(new FilaInforme(
                    p.getNumero(),
                    p.getHoraEntrada().format(FORMATO_HORA),
                    calcularFranja(p),
                    p.getResumenPlatos(),
                    (int) p.getMinutosEspera(),
                    p.getTotal()));
        }

        // 3. Parámetros: datos sueltos que no salen de cada fila
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("FECHA_TEXTO", capitalizar(fecha.format(FORMATO_FECHA)));
        parametros.put("PLATO_MAS_VENDIDO", platoMasVendido(delDia));
        parametros.put("PEDIDOS_SIN_TERMINAR", contarSinTerminar(todos, fecha));
        parametros.put("REPORT_LOCALE", new Locale("es", "ES"));

        // 4. Relleno y exporto
        JRBeanCollectionDataSource fuente = new JRBeanCollectionDataSource(filas);
        JasperPrint impreso = JasperFillManager.fillReport(getInforme(), parametros, fuente);
        JasperExportManager.exportReportToPdfFile(impreso, destino.toString());

        return filas.size();
    }

    List<Pedido> filtrarPorFecha(List<Pedido> todos, LocalDate fecha) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido p : todos) {
            boolean mismaFecha = p.getHoraEntrada().toLocalDate().equals(fecha);
            if (mismaFecha && p.getEstado() == EstadoPedido.LISTO) {
                resultado.add(p);
            }
        }
        resultado.sort(Comparator.comparing(Pedido::getHoraEntrada));
        return resultado;
    }

    String calcularFranja(Pedido p) {
        return p.getHoraEntrada().getHour() < HORA_INICIO_CENA ? "Comida" : "Cena";
    }

    /** Suma unidades por plato y devuelve el que más se ha vendido. */
    String platoMasVendido(List<Pedido> pedidos) {
        Map<String, Integer> unidades = new HashMap<>();
        for (Pedido p : pedidos) {
            for (LineaPedido l : p.getLineas()) {
                unidades.merge(l.getPlato(), l.getCantidad(), Integer::sum);
            }
        }
        String mejor = "-";
        int maximo = 0;
        for (Map.Entry<String, Integer> e : unidades.entrySet()) {
            if (e.getValue() > maximo) {
                maximo = e.getValue();
                mejor = e.getKey() + " (" + e.getValue() + " uds.)";
            }
        }
        return mejor;
    }

    private int contarSinTerminar(List<Pedido> todos, LocalDate fecha) {
        int n = 0;
        for (Pedido p : todos) {
            if (p.getHoraEntrada().toLocalDate().equals(fecha) && p.getEstado() != EstadoPedido.LISTO) {
                n++;
            }
        }
        return n;
    }

    private JasperReport getInforme() throws JRException {
        if (informeCompilado == null) {
            InputStream plantilla = getClass().getResourceAsStream(PLANTILLA);
            if (plantilla == null) {
                throw new JRException("No se encuentra la plantilla " + PLANTILLA);
            }
            informeCompilado = JasperCompileManager.compileReport(plantilla);
        }
        return informeCompilado;
    }

    private String capitalizar(String texto) {
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
