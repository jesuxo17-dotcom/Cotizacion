/*
 * Clase CotizacionDb (puntos 6, 7, 8 y 9)
 * Implementa la interface dbMetodos y realiza la conexion con MySQL usando JDBC.
 *
 * Convencion del campo status (igual que en el documento del proyecto):
 *   0 = cotizacion habilitada (activa)
 *   1 = cotizacion deshabilitada (no activa)
 */
package com.mycompany.cotizacion;

import java.sql.*;

public class CotizacionDb implements dbMetodos {

    private String MYSQLDRIVE;
    private String SQLURLDB;
    private Connection conexion;
    private PreparedStatement sqlConsulta;
    private ResultSet registro;
    private String consulta;

    // constructor
    public CotizacionDb() {
        this.MYSQLDRIVE = "com.mysql.cj.jdbc.Driver";
        // Usuario de MySQL creado solo para este proyecto (acceso solo a la base sistemas).
        // IMPORTANTE: cambia ESCRIBE_TU_CONTRASENA por la contrasena que le pusiste en Workbench
        this.SQLURLDB = "jdbc:mysql://localhost:3306/sistemas?user=cotizacion&password=123456";
    }

    // implementar los metodos de la interface de dbMetodos
    @Override
    public boolean abrir() {
        boolean exito = false;
        try {
            // abrir la base de datos
            Class.forName(this.MYSQLDRIVE);
            this.conexion = DriverManager.getConnection(this.SQLURLDB);
            exito = true;
        } catch (ClassNotFoundException e) {
            System.err.println("No se encontro el driver de MySQL " + e.getMessage());
            exito = false;
        } catch (SQLException e) {
            System.err.println("Surgio un error al conectar " + e.getMessage());
            exito = false;
        }
        return exito;
    }

    @Override
    public boolean cerrar() {
        boolean exito = false;
        try {
            if (this.conexion != null && !this.conexion.isClosed()) {
                this.conexion.close();
                exito = true;
            }
        } catch (SQLException e) {
            exito = false;
        }
        return exito;
    }

    @Override
    public int insertar(Object obj) {
        Cotizacion cot = (Cotizacion) obj;
        int id = 0;
        try {
            if (!this.abrir()) {
                return -1;
            }
            this.consulta = "INSERT INTO cotizacion(numCotizacion, descripcion, "
                    + "precio, porcentaje, plazos, fecha, status) "
                    + "VALUES(?, ?, ?, ?, ?, ?, ?)";

            this.sqlConsulta = this.conexion.prepareStatement(this.consulta,
                    Statement.RETURN_GENERATED_KEYS);
            // agregar valores a la consulta
            this.sqlConsulta.setString(1, cot.getNumCotizacion());
            this.sqlConsulta.setString(2, cot.getDescripcion());
            this.sqlConsulta.setFloat(3, cot.getPrecio());
            this.sqlConsulta.setFloat(4, cot.getPorcentaje());
            this.sqlConsulta.setInt(5, cot.getPlazos());
            this.sqlConsulta.setDate(6, cot.getFecha());
            // nota: la fecha debe de ser del paquete java.sql.Date
            this.sqlConsulta.setInt(7, cot.getStatus());

            id = this.sqlConsulta.executeUpdate();

            // regresar el identificador generado por AUTO_INCREMENT
            this.registro = this.sqlConsulta.getGeneratedKeys();
            if (this.registro.next()) {
                id = this.registro.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            id = -1;
        } finally {
            this.cerrar();
        }
        return id;
    }

    @Override
    public int actualizar(Object obj) {
        Cotizacion cot = (Cotizacion) obj;
        int id = 0;
        try {
            if (!this.abrir()) {
                return -1;
            }
            this.consulta = "UPDATE cotizacion SET numCotizacion = ?, descripcion = ?, "
                    + "precio = ?, porcentaje = ?, plazos = ?, "
                    + "fecha = ?, status = ? WHERE idCotizacion = ?";

            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            // agregar valores a la consulta
            this.sqlConsulta.setString(1, cot.getNumCotizacion());
            this.sqlConsulta.setString(2, cot.getDescripcion());
            this.sqlConsulta.setFloat(3, cot.getPrecio());
            this.sqlConsulta.setFloat(4, cot.getPorcentaje());
            this.sqlConsulta.setInt(5, cot.getPlazos());
            this.sqlConsulta.setDate(6, cot.getFecha());
            // nota: la fecha debe de ser del paquete java.sql.Date
            this.sqlConsulta.setInt(7, cot.getStatus());
            this.sqlConsulta.setInt(8, cot.getIdCotizacion());

            id = this.sqlConsulta.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            id = -1;
        } finally {
            this.cerrar();
        }
        return id;
    }

    @Override
    public int habilitar(int id) {
        int idres = 0;
        try {
            if (!this.abrir()) {
                return -1;
            }
            this.consulta = "UPDATE cotizacion SET status = ? WHERE idCotizacion = ?";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, 0);
            this.sqlConsulta.setInt(2, id);
            idres = this.sqlConsulta.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            idres = -1;
        } finally {
            this.cerrar();
        }
        return idres;
    }

    @Override
    public int deshabilitar(int id) {
        int idres = 0;
        try {
            if (!this.abrir()) {
                return -1;
            }
            this.consulta = "UPDATE cotizacion SET status = ? WHERE idCotizacion = ?";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, 1);
            this.sqlConsulta.setInt(2, id);
            idres = this.sqlConsulta.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            idres = -1;
        } finally {
            this.cerrar();
        }
        return idres;
    }

    /*
     * Los siguientes metodos de la interface se usan en los puntos
     * posteriores al 24 (Buscar, Guardar y la tabla de Mis Cotizaciones).
     * Se dejan implementados para que la clase compile.
     */
    @Override
    public Object buscarId(int id) {
        Cotizacion cot = null;
        try {
            if (!this.abrir()) {
                return null;
            }
            this.consulta = "SELECT * FROM cotizacion WHERE idCotizacion = ?";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, id);
            this.registro = this.sqlConsulta.executeQuery();
            if (this.registro.next()) {
                cot = this.leerRegistro(this.registro);
            }
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
        } finally {
            this.cerrar();
        }
        return cot;
    }

    @Override
    public Object buscar(String num) {
        Cotizacion cot = null;
        try {
            if (!this.abrir()) {
                return null;
            }
            this.consulta = "SELECT * FROM cotizacion WHERE numCotizacion = ?";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setString(1, num);
            this.registro = this.sqlConsulta.executeQuery();
            if (this.registro.next()) {
                cot = this.leerRegistro(this.registro);
            }
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
        } finally {
            this.cerrar();
        }
        return cot;
    }

    // Nota: quien use el ResultSet debe llamar a cerrar() al terminar de leerlo
    @Override
    public ResultSet buscarActivos() {
        return this.buscarPorStatus(0);
    }

    @Override
    public ResultSet buscarNoActivos() {
        return this.buscarPorStatus(1);
    }

    @Override
    public int borrar(int id) {
        int idres = 0;
        try {
            if (!this.abrir()) {
                return -1;
            }
            this.consulta = "DELETE FROM cotizacion WHERE idCotizacion = ?";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, id);
            idres = this.sqlConsulta.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            idres = -1;
        } finally {
            this.cerrar();
        }
        return idres;
    }

    // metodos auxiliares
    private ResultSet buscarPorStatus(int status) {
        this.registro = null;
        try {
            if (!this.abrir()) {
                return null;
            }
            this.consulta = "SELECT * FROM cotizacion WHERE status = ? ORDER BY idCotizacion";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, status);
            this.registro = this.sqlConsulta.executeQuery();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            this.cerrar();
        }
        return this.registro;
    }

    private Cotizacion leerRegistro(ResultSet rs) throws SQLException {
        Cotizacion cot = new Cotizacion();
        cot.setIdCotizacion(rs.getInt("idCotizacion"));
        cot.setNumCotizacion(rs.getString("numCotizacion"));
        cot.setDescripcion(rs.getString("descripcion"));
        cot.setPrecio(rs.getFloat("precio"));
        cot.setPorcentaje(rs.getFloat("porcentaje"));
        cot.setPlazos(rs.getInt("plazos"));
        cot.setFecha(rs.getDate("fecha"));
        cot.setStatus(rs.getInt("status"));
        return cot;
    }
}
