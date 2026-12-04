package com.poo.parcialfinal.model;

/**
 * Excepción personalizada para manejar reglas de negocio en la reserva y operación de vuelos.
 */
public class ReservaException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReservaException(String mensaje) {
        super(mensaje);
    }
}
