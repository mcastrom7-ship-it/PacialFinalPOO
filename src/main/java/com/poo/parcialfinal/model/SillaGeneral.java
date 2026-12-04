package com.poo.parcialfinal.model;

/**
 * Representa una silla de la sección General (sillas 4 hasta 10).
 * Hereda de {@link Silla} y define sus características estándar:
 * cojinería de cuero, sin centro de entretenimiento y silla fija.
 */
public class SillaGeneral extends Silla {

    private final boolean centroEntretenimiento;
    private final boolean reclinable;

    public SillaGeneral(int numero) {
        super(numero, "Cuero");
        this.centroEntretenimiento = false;
        this.reclinable = false;
    }

    @Override
    public String getTipoSeccion() {
        return "GENERAL";
    }

    @Override
    public String getCategoria() {
        return "Estándar";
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
        return "Silla General (Cojinería de Cuero, Sin Centro de Entretenimiento, Silla Fija)";
    }
}
