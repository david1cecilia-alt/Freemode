package com.freemode.modelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Un pedido hecho en el quiosco. Se guarda en pedidos.json. */
public class Pedido {

    private int numero;
    private List<LineaPedido> lineas = new ArrayList<>();
    private LocalDateTime horaEntrada;
    private LocalDateTime horaListo;      // null mientras no esté listo
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    public Pedido() {
        // constructor vacío para Gson
    }

    public Pedido(int numero, LocalDateTime horaEntrada) {
        this.numero = numero;
        this.horaEntrada = horaEntrada;
    }

    public void anadirLinea(LineaPedido linea) {
        lineas.add(linea);
    }

    public void marcarListo(LocalDateTime hora) {
        this.horaListo = hora;
        this.estado = EstadoPedido.LISTO;
    }

    /** Suma de todas las líneas. */
    public double getTotal() {
        double total = 0;
        for (LineaPedido linea : lineas) {
            total += linea.getSubtotal();
        }
        return total;
    }

    /** Minutos desde que entró hasta que se marcó como listo (o hasta ahora si sigue abierto). */
    public long getMinutosEspera() {
        LocalDateTime fin = (horaListo != null) ? horaListo : LocalDateTime.now();
        return Duration.between(horaEntrada, fin).toMinutes();
    }

    /** Texto corto con los platos, por ejemplo "2× Hamburguesa, 1× Ensalada". */
    public String getResumenPlatos() {
        List<String> partes = new ArrayList<>();
        for (LineaPedido linea : lineas) {
            partes.add(linea.toString());
        }
        return String.join(", ", partes);
    }

    public int getNumero() { return numero; }
    public List<LineaPedido> getLineas() { return lineas; }
    public LocalDateTime getHoraEntrada() { return horaEntrada; }
    public LocalDateTime getHoraListo() { return horaListo; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
}
