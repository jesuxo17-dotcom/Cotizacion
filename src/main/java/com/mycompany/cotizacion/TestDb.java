/*
 * Clase de prueba (opcional): verifica los calculos de Cotizacion y los
 * metodos insertar, actualizar, habilitar y deshabilitar de CotizacionDb.
 * Para ejecutarla en NetBeans: clic derecho sobre el archivo > Run File.
 * Requiere que la base de datos "sistemas" y la tabla "cotizacion" existan.
 */
package com.mycompany.cotizacion;

import java.sql.Date;

public class TestDb {

    public static void main(String[] args) {
        // 1. prueba de los metodos de calculo
        Cotizacion cot = new Cotizacion(0, "C001", "Laptop", 20.0f, 12000.0f, 12,
                new Date(System.currentTimeMillis()), 0);

        System.out.println("Pago inicial      : " + cot.calcularPagoInicial());  // 2400.0
        System.out.println("Total a financiar : " + cot.calcularTotalFin());     // 9600.0
        System.out.println("Pago mensual      : " + cot.calcularPagoMensual());  // 800.0

        // 2. prueba de la conexion y de los metodos de la base de datos
        CotizacionDb db = new CotizacionDb();
        if (db.abrir()) {
            System.out.println("Conexion exitosa con la base de datos");
            db.cerrar();
        } else {
            System.out.println("No se pudo conectar. Revisa usuario y password en CotizacionDb");
            return;
        }

        int id = db.insertar(cot);
        System.out.println("insertar     -> id generado: " + id);

        if (id > 0) {
            cot.setIdCotizacion(id);
            cot.setDescripcion("Laptop actualizada");
            cot.setPlazos(24);
            System.out.println("actualizar   -> registros: " + db.actualizar(cot));
            System.out.println("deshabilitar -> registros: " + db.deshabilitar(id));
            System.out.println("habilitar    -> registros: " + db.habilitar(id));
        }
    }
}
