package com.poo.parcialfinal.model;

/**
 * Representa a un pasajero que ocupa o reserva una silla en el avión privado.
 * Aplica encapsulamiento mediante atributos privados y validaciones en setters.
 */
public class Pasajero {

    private String nombre;
    private String nacionalidad;
    private String documento;

    public Pasajero(String nombre, String nacionalidad) {
        this(nombre, nacionalidad, "No registrado");
    }

    public Pasajero(String nombre, String nacionalidad, String documento) {
        setNombre(nombre);
        setNacionalidad(nacionalidad);
        setDocumento(documento);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del pasajero es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        if (nacionalidad == null || nacionalidad.trim().isEmpty()) {
            throw new IllegalArgumentException("La nacionalidad del pasajero es obligatoria.");
        }
        this.nacionalidad = nacionalidad.trim();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.trim().isEmpty()) {
            this.documento = "No registrado";
        } else {
            this.documento = documento.trim();
        }
    }

    @Override
    public String toString() {
        return nombre + " (" + nacionalidad + ")";
    }
}
