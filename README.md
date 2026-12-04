# Parcial Final POO — Reserva de Vuelo (Avión Privado)

Aplicación orientada a objetos desarrollada en **Java 17** con interfaz gráfica en **Java Swing** para gestionar las reservas y operación de un avión privado de 10 asientos.

## Funcionalidades Implementadas

1. **Dos secciones de cabina**: VIP (sillas 1, 2 y 3) y General (sillas 4 hasta la 10).
2. **Silla VIP (De Lujo)**: Cojinería de cuero de lujo, centro de entretenimiento y silla reclinable (`SillaVIP`).
3. **Silla General**: Cojinería de cuero, sin centro de entretenimiento y silla fija (`SillaGeneral`).
4. **Realizar reservas de sillas** con datos del pasajero (nombre, nacionalidad y documento opcional).
5. **Cancelar reservas de sillas** liberando el asiento seleccionado.
6. **Control de tope máximo**: Al completar las 10 sillas (`10/10`), el sistema impide realizar más reservas.
7. **Silla #1 preasignada**: Inicia reservada al pasajero **Antonio Hernández**, nacionalidad **Argentina**.
8. **Hora de Partida y Hora de Llegada** visibles y editables mientras el vuelo está programado.
9. **Origen y Destino del Vuelo** visibles y editables mientras el vuelo está programado.
10. **Método `despegarVuelo()`**: Cambia el vuelo a estado `EN_VUELO` y bloquea modificaciones de sillas.
11. **Método `aterrizarVuelo()`**: Cambia el vuelo de `EN_VUELO` a `ATERRIZADO`.
12. **Método `cancelarVuelo()`**: Cancela el vuelo programado registrando las reservas afectadas en la bitácora.

## Estructura del Proyecto

```text
ParcialFinalPOO/
├── pom.xml
├── README.md
├── docs/
│   └── diagrama_clases.md
└── src/main/java/com/poo/parcialfinal/
    ├── app/
    │   └── Main.java
    ├── model/
    │   ├── Avion.java
    │   ├── EstadoVuelo.java
    │   ├── OperacionesVuelo.java
    │   ├── Pasajero.java
    │   ├── ReservaException.java
    │   ├── Silla.java
    │   ├── SillaGeneral.java
    │   ├── SillaVIP.java
    │   └── Vuelo.java
    └── view/
        └── VentanaReservaVuelo.java
```

## Cómo Compilar y Ejecutar

### Con `javac` y `java` (Java 17+)
```powershell
javac -encoding UTF-8 -d target\classes (Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName })
java -cp target\classes com.poo.parcialfinal.app.Main
```

### Con Maven (si tienes `mvn` instalado)
```powershell
mvn compile exec:java
```

### Desde NetBeans / IntelliJ IDEA / Eclipse / VS Code
Abre la carpeta `ParcialFinalPOO` como proyecto Maven y ejecuta la clase `com.poo.parcialfinal.app.Main`.
