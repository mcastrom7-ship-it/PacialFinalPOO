# Diagrama de Clases UML — Reserva de Vuelo (Avión Privado)

Este documento presenta el **Diagrama de Clases UML** completo del proyecto **Parcial Final POO** y explica cómo se aplica cada concepto de la Programación Orientada a Objetos.

## Diagrama de Clases (Mermaid)

```mermaid
classDiagram
    class OperacionesVuelo {
        <<interface>>
        +despegarVuelo() String
        +aterrizarVuelo() String
        +cancelarVuelo() String
    }

    class EstadoVuelo {
        <<enumeration>>
        PROGRAMADO
        EN_VUELO
        ATERRIZADO
        CANCELADO
        -String descripcion
        +getDescripcion() String
    }

    class ReservaException {
        <<exception>>
        +ReservaException(String mensaje)
    }

    class Pasajero {
        -String nombre
        -String nacionalidad
        -String documento
        +Pasajero(String nombre, String nacionalidad)
        +Pasajero(String nombre, String nacionalidad, String documento)
        +getNombre() String
        +setNombre(String nombre) void
        +getNacionalidad() String
        +setNacionalidad(String nacionalidad) void
        +getDocumento() String
        +setDocumento(String documento) void
        +toString() String
    }

    class Silla {
        <<abstract>>
        -int numero
        -String cojineria
        -Pasajero pasajero
        #Silla(int numero, String cojineria)
        +getNumero() int
        +getCojineria() String
        +getPasajero() Pasajero
        +estaOcupada() boolean
        +asignarPasajero(Pasajero pasajero) void
        +liberarSilla() Pasajero
        +getTipoSeccion()* String
        +getCategoria()* String
        +tieneCentroEntretenimiento()* boolean
        +esReclinable()* boolean
        +getCaracteristicas()* String
        +getEstadoTexto() String
    }

    class SillaVIP {
        -boolean centroEntretenimiento
        -boolean reclinable
        +SillaVIP(int numero)
        +getTipoSeccion() String
        +getCategoria() String
        +tieneCentroEntretenimiento() boolean
        +esReclinable() boolean
        +getCaracteristicas() String
    }

    class SillaGeneral {
        -boolean centroEntretenimiento
        -boolean reclinable
        +SillaGeneral(int numero)
        +getTipoSeccion() String
        +getCategoria() String
        +tieneCentroEntretenimiento() boolean
        +esReclinable() boolean
        +getCaracteristicas() String
    }

    class Avion {
        +int CAPACIDAD_MAXIMA = 10$
        +int CANTIDAD_SILLAS_VIP = 3$
        -String modelo
        -String matricula
        -List~Silla~ sillas
        +Avion(String modelo, String matricula)
        +inicializarSillas() void
        +getSillas() List~Silla~
        +getSilla(int numero) Silla
        +contarOcupadas() int
        +contarDisponibles() int
        +estaLleno() boolean
        +reservarSilla(int numeroSilla, Pasajero pasajero) void
        +cancelarReserva(int numeroSilla) Pasajero
    }

    class Vuelo {
        -String codigoVuelo
        -String origen
        -String destino
        -String horaPartida
        -String horaLlegada
        -Avion avion
        -EstadoVuelo estado
        -List~String~ bitacora
        +Vuelo(String codigoVuelo, String origen, String destino, String horaPartida, String horaLlegada, Avion avion)
        +actualizarDatosVuelo(String origen, String destino, String horaPartida, String horaLlegada) void
        +reservarSilla(int numeroSilla, Pasajero pasajero) void
        +cancelarReservaSilla(int numeroSilla) Pasajero
        +despegarVuelo() String
        +aterrizarVuelo() String
        +cancelarVuelo() String
        +reiniciarVuelo() void
    }

    class VentanaReservaVuelo {
        -Vuelo vuelo
        -int sillaSeleccionada
        +VentanaReservaVuelo(Vuelo vuelo)
    }

    class Main {
        +main(String[] args)$ void
    }

    Silla <|-- SillaVIP : Herencia
    Silla <|-- SillaGeneral : Herencia
    Avion *-- "10" Silla : Composición
    Silla o-- "0..1" Pasajero : Agregación
    OperacionesVuelo <|.. Vuelo : Implementa
    Vuelo --> "1" Avion : Asocia
    Vuelo --> "1" EstadoVuelo : Usa
    Vuelo ..> ReservaException : Lanza
    Avion ..> ReservaException : Lanza
    Silla ..> ReservaException : Lanza
    VentanaReservaVuelo --> "1" Vuelo : Controla
    Main ..> VentanaReservaVuelo : Inicia
    Main ..> Vuelo : Crea
    Main ..> Avion : Crea
```

## Conceptos de POO aplicados

| Concepto POO | Dónde se aplica en el proyecto |
|---|---|
| **Encapsulamiento** | Atributos `private` en todas las clases (`Pasajero`, `Silla`, `Avion`, `Vuelo`) con getters/setters validados y listas devueltas como `Collections.unmodifiableList(...)`. |
| **Abstracción** | Clase abstracta `Silla` (define el contrato común de cualquier asiento) e interfaz `OperacionesVuelo` (`despegarVuelo`, `aterrizarVuelo`, `cancelarVuelo`). |
| **Herencia** | `SillaVIP` y `SillaGeneral` heredan de `Silla`, compartiendo atributos/lógica común y especializando sus comodidades. |
| **Polimorfismo** | `Avion` administra una lista `List<Silla>` con instancias de `SillaVIP` (1–3) y `SillaGeneral` (4–10). Al consultar `getTipoSeccion()`, `tieneCentroEntretenimiento()`, `esReclinable()` y `getCaracteristicas()`, cada objeto responde según su clase real. |
| **Composición** | `Avion *-- Silla`: las 10 sillas se crean dentro del avión y pertenecen a su ciclo de vida. |
| **Agregación** | `Silla o-- Pasajero`: un pasajero puede asociarse (reservar) o desasociarse (cancelar) de una silla sin destruir la silla ni al pasajero. |
| **Manejo de Excepciones** | `ReservaException` valida las reglas del dominio (tope de 10 sillas, silla ya ocupada, transiciones inválidas de vuelo). |
| **Enum** | `EstadoVuelo` modela los estados finitos del vuelo (`PROGRAMADO`, `EN_VUELO`, `ATERRIZADO`, `CANCELADO`). |
| **Separación Modelo / Vista** | Paquete `model` independiente de la interfaz Swing en `view`, iniciado desde `app.Main`. |
