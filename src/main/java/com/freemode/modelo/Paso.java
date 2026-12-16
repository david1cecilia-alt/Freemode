package com.freemode.modelo;

/**
 * Un paso de una receta. Si el paso no necesita temporizador, minutos vale 0.
 */
public class Paso {

    private String texto;
    private int minutos;

    public Paso() {
        // constructor vacío para Gson
    }

    public Paso(String texto, int minutos) {
        this.texto = texto;
        this.minutos = minutos;
    }

    public boolean tieneTemporizador() {
        return minutos > 0;
    }

    public String getTexto() { return texto; }
    public int getMinutos() { return minutos; }
}
