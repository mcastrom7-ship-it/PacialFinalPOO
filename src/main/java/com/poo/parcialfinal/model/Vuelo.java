package com.poo.parcialfinal.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un vuelo privado con origen, destino, horarios, avión asociado y ciclo de vida.
 * Implementa la interfaz {@link OperacionesVuelo} (Despegar, Aterrizar y Cancelar Vuelo).
 */
public class Vuelo implements OperacionesVuelo {

    private static final DateTimeFormatter FORMATO_HORA_LOG = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String codigoVuelo;
    private String origen;
    private String destino;
    private String horaPartida;
    private String horaLlegada;
    private final Avion avion;
    private EstadoVuelo estado;
    private final List<String> bitacora;

    public Vuelo(String codigoVuelo, String origen, String destino,
                 String horaPartida, String horaLlegada, Avion avion) {
        this.codigoVuelo = codigoVuelo;
        this.avion = avion;
        this.bitacora = new ArrayList<>();
        this.estado = EstadoVuelo.PROGRAMADO;
        setOrigen(origen);
        setDestino(destino);
        setHoraPartida(horaPartida);
        setHoraLlegada(horaLlegada);
        registrarEvento("Vuelo " + codigoVuelo + " inicializado (" + this.origen + " -> " + this.destino + ").");
        registrarEvento("Silla #1 (VIP) preasignada al pasajero Antonio Hernández (Argentina).");
    }

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen del vuelo es obligatorio.");
        }
        this.origen = origen.trim();
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("El destino del vuelo es obligatorio.");
        }
        this.destino = destino.trim();
    }

    public String getHoraPartida() {
        return horaPartida;
    }

    public void setHoraPartida(String horaPartida) {
        if (horaPartida == null || horaPartida.trim().isEmpty()) {
            throw new IllegalArgumentException("La hora de partida es obligatoria.");
        }
        this.horaPartida = horaPartida.trim();
    }

    public String getHoraLlegada() {
        return horaLlegada;
    }

    public void setHoraLlegada(String horaLlegada) {
        if (horaLlegada == null || horaLlegada.trim().isEmpty()) {
            throw new IllegalArgumentException("La hora de llegada es obligatoria.");
        }
        this.horaLlegada = horaLlegada.trim();
    }

    public Avion getAvion() {
        return avion;
    }

    public EstadoVuelo getEstado() {
        return estado;
    }

    public List<String> getBitacora() {
        return Collections.unmodifiableList(bitacora);
    }

    public void actualizarDatosVuelo(String origen, String destino, String horaPartida, String horaLlegada)
            throws ReservaException {
        if (estado != EstadoVuelo.PROGRAMADO) {
            throw new ReservaException("Solo se pueden editar los datos cuando el vuelo está PROGRAMADO.");
        }
        if (origen == null || origen.trim().isEmpty() || destino == null || destino.trim().isEmpty()) {
            throw new ReservaException("El origen y el destino del vuelo son obligatorios.");
        }
        if (origen.trim().equalsIgnoreCase(destino.trim())) {
            throw new ReservaException("El origen y el destino no pueden ser iguales.");
        }
        if (horaPartida == null || horaPartida.trim().isEmpty() || horaLlegada == null || horaLlegada.trim().isEmpty()) {
            throw new ReservaException("La hora de partida y la hora de llegada son obligatorias.");
        }

        this.origen = origen.trim();
        this.destino = destino.trim();
        this.horaPartida = horaPartida.trim();
        this.horaLlegada = horaLlegada.trim();
        registrarEvento("Datos del vuelo actualizados: " + this.origen + " -> " + this.destino
                + " | Partida: " + this.horaPartida + " | Llegada: " + this.horaLlegada + ".");
    }

    public void reservarSilla(int numeroSilla, Pasajero pasajero) throws ReservaException {
        validarModificacionReservas();
        avion.reservarSilla(numeroSilla, pasajero);
        Silla silla = avion.getSilla(numeroSilla);
        registrarEvento("Reserva confirmada en Silla #" + numeroSilla + " [" + silla.getTipoSeccion()
                + "] para " + pasajero.getNombre() + " (" + pasajero.getNacionalidad() + ").");
        if (avion.estaLleno()) {
            registrarEvento("AVISO: El avión alcanzó el tope máximo de reservas ("
                    + Avion.CAPACIDAD_MAXIMA + "/" + Avion.CAPACIDAD_MAXIMA + ").");
        }
    }

    public Pasajero cancelarReservaSilla(int numeroSilla) throws ReservaException {
        validarModificacionReservas();
        Silla silla = avion.getSilla(numeroSilla);
        Pasajero liberado = avion.cancelarReserva(numeroSilla);
        registrarEvento("Reserva cancelada en Silla #" + numeroSilla + " [" + silla.getTipoSeccion()
                + "] (Pasajero: " + liberado.getNombre() + ").");
        return liberado;
    }

    private void validarModificacionReservas() throws ReservaException {
        if (estado == EstadoVuelo.EN_VUELO) {
            throw new ReservaException("No se pueden modificar reservas mientras el avión está EN VUELO.");
        }
        if (estado == EstadoVuelo.ATERRIZADO) {
            throw new ReservaException("El vuelo ya ha ATERRIZADO. Reinicie el vuelo para nuevas reservas.");
        }
        if (estado == EstadoVuelo.CANCELADO) {
            throw new ReservaException("El vuelo está CANCELADO. No se permiten reservas ni cancelaciones.");
        }
    }

    @Override
    public String despegarVuelo() throws ReservaException {
        if (estado == EstadoVuelo.EN_VUELO) {
            throw new ReservaException("El vuelo " + codigoVuelo + " ya se encuentra en el aire.");
        }
        if (estado == EstadoVuelo.ATERRIZADO) {
            throw new ReservaException("El vuelo " + codigoVuelo + " ya aterrizó. Debe iniciar un nuevo vuelo.");
        }
        if (estado == EstadoVuelo.CANCELADO) {
            throw new ReservaException("No se puede despegar un vuelo que fue cancelado.");
        }
        if (avion.contarOcupadas() == 0) {
            throw new ReservaException("Debe haber al menos un pasajero reservado para despegar el vuelo.");
        }

        this.estado = EstadoVuelo.EN_VUELO;
        String mensaje = "DESPEGUE EXITOSO: Vuelo " + codigoVuelo + " despegó desde " + origen
                + " rumbo a " + destino + " (Hora partida: " + horaPartida
                + ", Pasajeros a bordo: " + avion.contarOcupadas() + "/" + Avion.CAPACIDAD_MAXIMA + ").";
        registrarEvento(mensaje);
        return mensaje;
    }

    @Override
    public String aterrizarVuelo() throws ReservaException {
        if (estado == EstadoVuelo.PROGRAMADO) {
            throw new ReservaException("El vuelo aún no ha despegado. Primero ejecute Despegar Vuelo.");
        }
        if (estado == EstadoVuelo.ATERRIZADO) {
            throw new ReservaException("El vuelo " + codigoVuelo + " ya aterrizó en " + destino + ".");
        }
        if (estado == EstadoVuelo.CANCELADO) {
            throw new ReservaException("El vuelo fue cancelado y nunca despegó.");
        }

        this.estado = EstadoVuelo.ATERRIZADO;
        String mensaje = "ATERRIZAJE EXITOSO: Vuelo " + codigoVuelo + " aterrizó en " + destino
                + " (Hora llegada: " + horaLlegada + ", Pasajeros: " + avion.contarOcupadas() + ").";
        registrarEvento(mensaje);
        return mensaje;
    }

    @Override
    public String cancelarVuelo() throws ReservaException {
        if (estado == EstadoVuelo.EN_VUELO) {
            throw new ReservaException("No se puede cancelar el vuelo mientras el avión está EN VUELO.");
        }
        if (estado == EstadoVuelo.ATERRIZADO) {
            throw new ReservaException("No se puede cancelar un vuelo que ya ATERRIZÓ.");
        }
        if (estado == EstadoVuelo.CANCELADO) {
            throw new ReservaException("El vuelo " + codigoVuelo + " ya se encuentra cancelado.");
        }

        int pasajerosAfectados = avion.contarOcupadas();
        this.estado = EstadoVuelo.CANCELADO;
        String mensaje = "VUELO CANCELADO: El vuelo " + codigoVuelo + " (" + origen + " -> " + destino
                + ") ha sido cancelado. Reservas afectadas: " + pasajerosAfectados + ".";
        registrarEvento(mensaje);
        return mensaje;
    }

    public void reiniciarVuelo() {
        this.estado = EstadoVuelo.PROGRAMADO;
        this.avion.inicializarSillas();
        this.bitacora.clear();
        registrarEvento("Vuelo " + codigoVuelo + " reiniciado a estado PROGRAMADO.");
        registrarEvento("Silla #1 (VIP) preasignada al pasajero Antonio Hernández (Argentina).");
    }

    private void registrarEvento(String evento) {
        String hora = LocalTime.now().format(FORMATO_HORA_LOG);
        bitacora.add("[" + hora + "] " + evento);
    }
}
