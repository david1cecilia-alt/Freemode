package com.freemode.app;

/**
 * Punto de entrada. Como el proyecto no usa module-info.java (JasperReports y Vosk
 * dan problemas con los módulos), JavaFX no arranca si la clase main hereda de
 * Application. Por eso esta clase solo llama a App.
 */
public class Lanzador {
    public static void main(String[] args) {
        App.main(args);
    }
}
