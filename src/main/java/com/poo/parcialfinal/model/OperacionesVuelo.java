package com.poo.parcialfinal.model;

/**
 * Interfaz que define el contrato de operaciones principales de un vuelo.
 * Demuestra el concepto de Abstracción e Interfaces en POO.
 */
public interface OperacionesVuelo {

    /**
     * Inicia el despegue del vuelo si se encuentra programado.
     *
     * @return mensaje descriptivo del despegue.
     * @throws ReservaException si el vuelo no puede despegar en su estado actual.
     */
    String despegarVuelo() throws ReservaException;

    /**
     * Finaliza el vuelo aterrizando el avión si se encuentra en vuelo.
     *
     * @return mensaje descriptivo del aterrizaje.
     * @throws ReservaException si el vuelo no está en el aire.
     */
    String aterrizarVuelo() throws ReservaException;

    /**
     * Cancela el vuelo si aún no ha despegado ni aterrizado.
     *
     * @return mensaje descriptivo de la cancelación.
     * @throws ReservaException si el vuelo no puede ser cancelado en su estado actual.
     */
    String cancelarVuelo() throws ReservaException;
}
