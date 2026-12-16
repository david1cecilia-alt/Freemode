package com.freemode.informes;

/**
 * Una fila del informe (un pedido) ya preparada para JasperReports.
 * Jasper lee los campos por sus getters, así que el nombre de cada
 * getter tiene que coincidir con el <field> del .jrxml.
 */
public class FilaInforme {

    private final int numero;
    private final String hora;
    private final String franja;
    private final String platos;
    private final int minutosEspera;
    private final double importe;

    public FilaInforme(int numero, String hora, String franja, String platos,
                       int minutosEspera, double importe) {
        this.numero = numero;
        this.hora = hora;
        this.franja = franja;
        this.platos = platos;
        this.minutosEspera = minutosEspera;
        this.importe = importe;
    }

    public Integer getNumero() { return numero; }
    public String getHora() { return hora; }
    public String getFranja() { return franja; }
    public String getPlatos() { return platos; }
    public Integer getMinutosEspera() { return minutosEspera; }
    public Double getImporte() { return importe; }
}
