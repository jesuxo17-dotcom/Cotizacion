# Proyecto Cotización usando Base de Datos (puntos 1 al 24)

Proyecto Maven de NetBeans en Java Swing + MySQL (JDBC).

![Diagrama de clases](diagrama_clases.png)

Diagrama de clases hecho en Lucidchart: https://lucid.app/lucidchart/1388562b-ea26-47eb-a3e0-9f7e2807208d/view

## Contenido

| Punto | Actividad | Archivo |
|---|---|---|
| 1 | Diagrama de clases (Lucidchart) | `diagrama_clases.png` |
| 2–3 | Clase Cotizacion, get/set y cálculos | `Cotizacion.java` |
| 4 | Dependencia JDBC (mysql-connector-j 9.5.0) | `pom.xml` |
| 5 | Interface dbMetodos | `dbMetodos.java` |
| 6–9 | CotizacionDb: conexión, insertar, actualizar, habilitar, deshabilitar | `CotizacionDb.java` |
| 10 | Tabla cotizacion | `cotizacion.sql` |
| 11–12 | Interfaz gráfica y JDateChooser (jcalendar 1.4) | `jdlCotizacion.java` / `jdlCotizacion.form` |
| 13–19 | limpiar, habilitar, deshabilitar, validar, llenarObjeto, mostrarDatos, mostrarMensaje | `jdlCotizacion.java` |
| 20 | Constructor de la ventana | `jdlCotizacion.java` |
| 21–24 | Botones Limpiar, Cancelar, Cerrar y Nuevo | `jdlCotizacion.java` |
| Menú | Opción Prácticas > Cotización | `jdgMenu.java` / `jdgMenu.form` |

`TestDb.java` es una clase de prueba opcional para los cálculos y la base de datos.

## Cómo ejecutarlo

1. **Base de datos:** en MySQL Workbench abrir y ejecutar `cotizacion.sql`
   (crea la base `sistemas` y la tabla `cotizacion`).
2. **Contraseña de MySQL:** en `CotizacionDb.java` cambiar `user=root&password=12345`
   por el usuario y la contraseña de tu MySQL.
3. **NetBeans:** File > Open Project > seleccionar la carpeta `Cotizacion`.
4. Clic derecho al proyecto > **Clean and Build** (descarga mysql-connector-j y jcalendar).
5. **Run** (F6). Se abre el menú principal: **Prácticas > Cotización**.

## Prueba de los botones

| Botón | Resultado esperado |
|---|---|
| (al abrir) | Campos bloqueados, fecha de hoy, 12 Meses, etiquetas en `$ 0.0` |
| **Nuevo** | Se activan los campos y el cursor queda en Num. Cotización |
| **Limpiar** | Borra lo capturado; los campos siguen activos |
| **Cancelar** | Borra lo capturado y bloquea los campos |
| **Cerrar** | Pregunta "¿Deseas salir?"; No = sigue abierta, Sí = se cierra |
| **Guardar** (extra) | Guarda en MySQL (o actualiza si el número ya existe), muestra los cálculos y llena la tabla Mis Cotizaciones |

Los botones Buscar, Deshabilitar y Habilitar se programan en los puntos siguientes.

## Status

`0` = cotización habilitada (activa), `1` = deshabilitada.
