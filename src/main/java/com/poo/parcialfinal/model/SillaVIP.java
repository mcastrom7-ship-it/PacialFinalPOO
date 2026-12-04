package com.poo.parcialfinal.model;

/**
 * Representa una silla de la sección VIP (sillas 1, 2 y 3).
 * Hereda de {@link Silla} y define las características de lujo:
 * cojinería de cuero, centro de entretenimiento y silla reclinable.
 */
public class SillaVIP extends Silla {

    private final boolean centroEntretenimiento;
    private final boolean reclinable;

    public SillaVIP(int numero) {
        super(numero, "Cuero de Lujo");
        this.centroEntretenimiento = true;
        this.reclinable = true;
    }

    @Override
    public String getTipoSeccion() {
        return "VIP";
    }

    @Override
    public String getCategoria() {
        return "De Lujo";
    }

    @Override
    public boolean tieneCentroEntretenimiento() {
        return centroEntretenimiento;
    }

    @Override
    public boolean esReclinable() {
        return reclinable;
    }

    @Override
    public String getCaracteristicas() {
        return "Silla de Lujo (Cojinería de Cuero, Centro de Entretenimiento, Silla Reclinable)";
    }
}
