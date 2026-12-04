package com.poo.parcialfinal.model;

/**
 * Representa los posibles estados del ciclo de vida de un vuelo.
 */
public enum EstadoVuelo {
    PROGRAMADO("Programado"),
    EN_VUELO("En Vuelo"),
    ATERRIZADO("Aterrizado"),
    CANCELADO("Cancelado");

    private final String descripcion;

    EstadoVuelo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
