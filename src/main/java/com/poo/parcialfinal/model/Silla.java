package com.poo.parcialfinal.model;

/**
 * Clase abstracta que representa una silla genérica del avión privado.
 * Demuestra Abstracción, Encapsulamiento y sirve como base para la Herencia y Polimorfismo.
 */
public abstract class Silla {

    private final int numero;
    private final String cojineria;
    private Pasajero pasajero;

    protected Silla(int numero, String cojineria) {
        if (numero < 1) {
            throw new IllegalArgumentException("El número de silla debe ser mayor o igual a 1.");
        }
        this.numero = numero;
        this.cojineria = cojineria;
        this.pasajero = null;
    }

    public int getNumero() {
        return numero;
    }

    public String getCojineria() {
        return cojineria;
    }

    public Pasajero getPasajero() {
        return pasajero;
    }

    public boolean estaOcupada() {
        return pasajero != null;
    }

    public void asignarPasajero(Pasajero pasajero) throws ReservaException {
        if (pasajero == null) {
            throw new ReservaException("Debe proporcionar los datos del pasajero.");
        }
        if (estaOcupada()) {
            throw new ReservaException("La silla #" + numero + " ya está reservada por " + this.pasajero.getNombre() + ".");
        }
        this.pasajero = pasajero;
    }

    public Pasajero liberarSilla() throws ReservaException {
        if (!estaOcupada()) {
            throw new ReservaException("La silla #" + numero + " ya se encuentra disponible.");
        }
        Pasajero anterior = this.pasajero;
        this.pasajero = null;
        return anterior;
    }

    /**
     * Métodos abstractos que cada subclase implementa de forma polimórfica.
     */
    public abstract String getTipoSeccion();

    public abstract String getCategoria();

    public abstract boolean tieneCentroEntretenimiento();

    public abstract boolean esReclinable();

    public abstract String getCaracteristicas();

    public String getEstadoTexto() {
        return estaOcupada() ? "Reservada" : "Disponible";
    }

    @Override
    public String toString() {
        String infoPasajero = estaOcupada() ? pasajero.toString() : "Disponible";
        return "Silla #" + numero + " [" + getTipoSeccion() + "] - " + infoPasajero;
    }
}
