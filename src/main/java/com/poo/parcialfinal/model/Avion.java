package com.poo.parcialfinal.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa el avión privado con capacidad fija de 10 asientos.
 * Demuestra Composición (el avión crea y contiene sus 10 sillas) y Polimorfismo
 * (almacena instancias de {@link SillaVIP} y {@link SillaGeneral} en una lista de tipo {@link Silla}).
 */
public class Avion {

    public static final int CAPACIDAD_MAXIMA = 10;

    /**
     * Según la funcionalidad #1 del parcial:
     * VIP corresponde a las sillas 1, 2 y 3; General desde la 4 hasta la 10.
     * (Si se requiere ajustar la distribución, basta con modificar esta constante).
     */
    public static final int CANTIDAD_SILLAS_VIP = 3;

    private final String modelo;
    private final String matricula;
    private final List<Silla> sillas;

    public Avion(String modelo, String matricula) {
        this.modelo = modelo;
        this.matricula = matricula;
        this.sillas = new ArrayList<>(CAPACIDAD_MAXIMA);
        inicializarSillas();
    }

    /**
     * Crea las 10 sillas del avión (1-3 VIP, 4-10 General) y asigna la silla #1
     * al pasajero Antonio Hernández de nacionalidad Argentina (Funcionalidad #7).
     */
    public final void inicializarSillas() {
        sillas.clear();
        for (int numero = 1; numero <= CAPACIDAD_MAXIMA; numero++) {
            if (numero <= CANTIDAD_SILLAS_VIP) {
                sillas.add(new SillaVIP(numero));
            } else {
                sillas.add(new SillaGeneral(numero));
            }
        }
        // Funcionalidad #7: La Silla Uno es del Pasajero Antonio Hernández, Nacionalidad Argentina.
        try {
            Pasajero titular = new Pasajero("Antonio Hernández", "Argentina", "ARG-001");
            sillas.get(0).asignarPasajero(titular);
        } catch (ReservaException ignored) {
            // La silla 1 siempre inicia vacía justo antes de asignarse.
        }
    }

    public String getModelo() {
        return modelo;
    }

    public String getMatricula() {
        return matricula;
    }

    public List<Silla> getSillas() {
        return Collections.unmodifiableList(sillas);
    }

    public Silla getSilla(int numero) throws ReservaException {
        if (numero < 1 || numero > CAPACIDAD_MAXIMA) {
            throw new ReservaException("Número de silla inválido. Debe estar entre 1 y " + CAPACIDAD_MAXIMA + ".");
        }
        return sillas.get(numero - 1);
    }

    public int contarOcupadas() {
        int ocupadas = 0;
        for (Silla silla : sillas) {
            if (silla.estaOcupada()) {
                ocupadas++;
            }
        }
        return ocupadas;
    }

    public int contarDisponibles() {
        return CAPACIDAD_MAXIMA - contarOcupadas();
    }

    public boolean estaLleno() {
        return contarOcupadas() >= CAPACIDAD_MAXIMA;
    }

    public void reservarSilla(int numeroSilla, Pasajero pasajero) throws ReservaException {
        // Funcionalidad #6: Cuando las reservas llegan al tope, no se puede reservar sillas.
        if (estaLleno()) {
            throw new ReservaException(
                "Las reservas han llegado al tope (" + CAPACIDAD_MAXIMA + "/" + CAPACIDAD_MAXIMA
                + "). No se pueden reservar más sillas."
            );
        }
        Silla silla = getSilla(numeroSilla);
        silla.asignarPasajero(pasajero);
    }

    public Pasajero cancelarReserva(int numeroSilla) throws ReservaException {
        Silla silla = getSilla(numeroSilla);
        return silla.liberarSilla();
    }
}
