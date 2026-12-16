package com.freemode.modelo;

import java.util.ArrayList;
import java.util.List;

/** Un plato de la carta con su receta paso a paso. */
public class Plato {

    private String nombre;
    private double precio;
    private String categoria;
    private List<Paso> receta = new ArrayList<>();

    public Plato() {
        // constructor vacío para Gson
    }

    public Plato(String nombre, double precio, String categoria) {
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public void anadirPaso(Paso paso) {
        receta.add(paso);
    }

    public int getNumeroPasos() {
        return receta.size();
    }

    /** Suma de los minutos de los pasos con temporizador. */
    public int getMinutosTotales() {
        int total = 0;
        for (Paso paso : receta) {
            total += paso.getMinutos();
        }
        return total;
    }

    /** Devuelve el paso por su número empezando en 1, o null si no existe. */
    public Paso getPaso(int numero) {
        if (numero < 1 || numero > receta.size()) {
            return null;
        }
        return receta.get(numero - 1);
    }

    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public String getCategoria() { return categoria; }
    public List<Paso> getReceta() { return receta; }
}
