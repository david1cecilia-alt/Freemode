package com.freemode.modelo;

/**
 * Una línea del pedido: un plato y cuántas unidades.
 * Guardo el precio en el momento del pedido para que el informe
 * no cambie si mañana se modifica la carta.
 */
public class LineaPedido {

    private String plato;
    private int cantidad;
    private double precioUnitario;

    public LineaPedido() {
        // constructor vacío para Gson
    }

    public LineaPedido(String plato, int cantidad, double precioUnitario) {
        this.plato = plato;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public double getSubtotal() {
        return cantidad * precioUnitario;
    }

    public String getPlato() { return plato; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }

    @Override
    public String toString() {
        return cantidad + "× " + plato;
    }
}
