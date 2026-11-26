/*
 * Ventana jdlCotizacion (puntos 11 al 24)
 * Diseño hecho con el GUI Builder de NetBeans (archivo jdlCotizacion.form)
 */
package com.mycompany.cotizacion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Calendar;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class jdlCotizacion extends javax.swing.JDialog {

    // jdlCotizacion esta compuesta por un objeto Cotizacion y un objeto CotizacionDb
    private Cotizacion cotizacion;
    private CotizacionDb db;

    /**
     * Creates new form jdlCotizacion
     */
    public jdlCotizacion(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setSize(1000, 700);
        this.setLocationRelativeTo(parent);
        this.cotizacion = new Cotizacion();
        this.db = new CotizacionDb();
        this.limpiar();
        this.deshabilitar();
        this.actualizarTabla();
    }

    // ================= Metodos de utileria =================

    // Punto 13: restablecer los campos del formulario
    public void limpiar() {
        this.jdcFecha.setDate(Calendar.getInstance().getTime());   // se agrego esta linea
        this.txtDescripcion.setText("");
        this.txtNumCotizacion.setText("");
        this.txtPrecio.setText("");
        this.rdb12.setSelected(true);
        this.spnPorcentaje.setValue(0);   // se agrego esta linea
        this.lblPagoInicial.setText("$ 0.0");
        this.lblPagoMensual.setText("$ 0.0");
        this.lblTotalFin.setText("$ 0.0");
        this.txtNumCotizacion.requestFocus();
    }

    // Punto 14: activar los componentes para capturar informacion
    public void habilitar() {
        this.txtNumCotizacion.setEnabled(true);   // se agrego esta linea
        this.txtDescripcion.setEnabled(true);
        this.txtPrecio.setEnabled(true);
        this.spnPorcentaje.setEnabled(true);      // se agrego esta linea
        this.jdcFecha.setEnabled(true);
        this.rdb12.setEnabled(true);
        this.rdb24.setEnabled(true);
        this.rdb36.setEnabled(true);
        this.rdb48.setEnabled(true);
        this.btnGuardar.setEnabled(true);
    }

    // Punto 15: bloquear los componentes de captura
    public void deshabilitar() {
        this.txtNumCotizacion.setEnabled(!true);  // se agrego esta linea
        this.txtDescripcion.setEnabled(!true);
        this.txtPrecio.setEnabled(!true);
        this.spnPorcentaje.setEnabled(!true);     // se agrego esta linea
        this.jdcFecha.setEnabled(!true);
        this.rdb12.setEnabled(!true);
        this.rdb24.setEnabled(!true);
        this.rdb36.setEnabled(!true);
        this.rdb48.setEnabled(!true);
        this.btnGuardar.setEnabled(!true);
        this.btnDeshabilitar.setEnabled(false);
        this.btnHabilitar.setEnabled(false);
    }

    // Punto 16: comprobar que los campos obligatorios tengan informacion
    public boolean validar() {
        boolean exito = false;
        if (this.txtNumCotizacion.getText().trim().isEmpty()
                || this.txtDescripcion.getText().trim().isEmpty()
                || this.txtPrecio.getText().trim().isEmpty()
                || this.jdcFecha.getDate() == null) {
            exito = false;
        } else {
            exito = true;
        }
        // el precio debe ser un numero
        if (exito) {
            try {
                Float.parseFloat(this.txtPrecio.getText().trim());
            } catch (NumberFormatException e) {
                exito = false;
            }
        }
        return exito;
    }

    // Punto 17: crear un objeto Cotizacion con los datos capturados
    public Cotizacion llenarObjeto() {
        int plazos = 0;
        Cotizacion con = new Cotizacion();
        con.setNumCotizacion(this.txtNumCotizacion.getText().trim());
        con.setDescripcion(this.txtDescripcion.getText().trim());
        con.setPrecio(Float.parseFloat(this.txtPrecio.getText().trim()));
        con.setPorcentaje(Float.parseFloat(this.spnPorcentaje.getValue().toString()));

        // fechas
        java.util.Date fecha = this.jdcFecha.getDate();
        con.setFecha(new java.sql.Date(fecha.getTime()));

        if (this.rdb12.isSelected()) plazos = 12;
        if (this.rdb24.isSelected()) plazos = 24;
        if (this.rdb36.isSelected()) plazos = 36;
        if (this.rdb48.isSelected()) plazos = 48;
        con.setPlazos(plazos);
        return con;
    }

    // Punto 18: presentar la informacion de una cotizacion en la interfaz
    public void mostrarDatos(Cotizacion con) {
        this.txtNumCotizacion.setText(con.getNumCotizacion());
        this.txtDescripcion.setText(con.getDescripcion());
        this.txtPrecio.setText(String.valueOf(con.getPrecio()));
        this.spnPorcentaje.setValue(Math.round(con.getPorcentaje()));
        switch (con.getPlazos()) {
            case 12: this.rdb12.setSelected(true); break;
            case 24: this.rdb24.setSelected(true); break;
            case 36: this.rdb36.setSelected(true); break;
            case 48: this.rdb48.setSelected(true); break;
        }

        this.jdcFecha.setDate(con.getFecha());
        this.lblPagoInicial.setText("$ " + String.format("%.2f", con.calcularPagoInicial()));
        this.lblTotalFin.setText("$ " + String.format("%.2f", con.calcularTotalFin()));
        this.lblPagoMensual.setText("$ " + String.format("%.2f", con.calcularPagoMensual()));
    }

    // Punto 19: mostrar mensajes informativos al usuario
    public void mostrarMensaje(String msg, String titulo) {
        JOptionPane.showMessageDialog(this, msg, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    // Llena la tabla "Mis Cotizaciones" con las cotizaciones activas o no activas
    public void actualizarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) this.tbDatos.getModel();
        modelo.setRowCount(0);
        ResultSet registros;
        if (this.cmbStatus.getSelectedIndex() == 0) {
            registros = this.db.buscarActivos();
        } else {
            registros = this.db.buscarNoActivos();
        }
        if (registros == null) {
            return;   // no hay conexion con la base de datos
        }
        try {
            while (registros.next()) {
                modelo.addRow(new Object[]{
                    registros.getString("numCotizacion"),
                    registros.getString("descripcion"),
                    registros.getFloat("precio"),
                    registros.getInt("plazos")
                });
            }
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
        } finally {
            this.db.cerrar();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jLabel1 = new javax.swing.JLabel();
        txtNumCotizacion = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jdcFecha = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        txtDescripcion = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        spnPorcentaje = new javax.swing.JSpinner();
        jLabel5 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        rdb12 = new javax.swing.JRadioButton();
        rdb24 = new javax.swing.JRadioButton();
        rdb36 = new javax.swing.JRadioButton();
        rdb48 = new javax.swing.JRadioButton();
        btnNuevo = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnDeshabilitar = new javax.swing.JButton();
        btnHabilitar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        lblPagoInicial = new javax.swing.JLabel();
        lblTotalFin = new javax.swing.JLabel();
        lblPagoMensual = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbDatos = new javax.swing.JTable();
        btnLimpiar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle(":: Cotizacion ::");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Num. Cotización");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(40, 40, 140, 25);

        getContentPane().add(txtNumCotizacion);
        txtNumCotizacion.setBounds(190, 40, 150, 25);

        btnBuscar.setText("Buscar");
        getContentPane().add(btnBuscar);
        btnBuscar.setBounds(360, 38, 100, 30);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Fecha");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(610, 25, 60, 25);

        jdcFecha.setDateFormatString("dd/MM/yyyy");
        getContentPane().add(jdcFecha);
        jdcFecha.setBounds(670, 25, 170, 28);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Descripción");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(40, 80, 140, 25);

        getContentPane().add(txtDescripcion);
        txtDescripcion.setBounds(190, 80, 330, 25);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Porcentaje");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(40, 120, 140, 25);

        spnPorcentaje.setModel(new javax.swing.SpinnerNumberModel(0, 0, 100, 1));
        getContentPane().add(spnPorcentaje);
        spnPorcentaje.setBounds(190, 120, 80, 25);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Precio");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(40, 160, 140, 25);

        getContentPane().add(txtPrecio);
        txtPrecio.setBounds(190, 160, 150, 25);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Plazos");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(40, 200, 140, 25);

        buttonGroup1.add(rdb12);
        rdb12.setSelected(true);
        rdb12.setText("12 Meses");
        getContentPane().add(rdb12);
        rdb12.setBounds(190, 200, 100, 25);

        buttonGroup1.add(rdb24);
        rdb24.setText("24 Meses");
        getContentPane().add(rdb24);
        rdb24.setBounds(300, 200, 100, 25);

        buttonGroup1.add(rdb36);
        rdb36.setText("36 Meses");
        getContentPane().add(rdb36);
        rdb36.setBounds(410, 200, 100, 25);

        buttonGroup1.add(rdb48);
        rdb48.setText("48 Meses");
        getContentPane().add(rdb48);
        rdb48.setBounds(520, 200, 100, 25);

        btnNuevo.setText("Nuevo");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });
        getContentPane().add(btnNuevo);
        btnNuevo.setBounds(800, 75, 140, 40);

        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        getContentPane().add(btnGuardar);
        btnGuardar.setBounds(800, 130, 140, 40);

        btnDeshabilitar.setText("Deshabilitar");
        getContentPane().add(btnDeshabilitar);
        btnDeshabilitar.setBounds(800, 185, 140, 40);

        btnHabilitar.setText("Habilitar");
        getContentPane().add(btnHabilitar);
        btnHabilitar.setBounds(800, 240, 140, 40);

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));
        jPanel1.setLayout(null);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Pago Inicial");
        jPanel1.add(jLabel7);
        jLabel7.setBounds(40, 15, 180, 25);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Total a Financiar");
        jPanel1.add(jLabel8);
        jLabel8.setBounds(260, 15, 180, 25);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Pago Mensual");
        jPanel1.add(jLabel9);
        jLabel9.setBounds(480, 15, 180, 25);

        lblPagoInicial.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPagoInicial.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPagoInicial.setText("$ 0.0");
        jPanel1.add(lblPagoInicial);
        lblPagoInicial.setBounds(40, 55, 180, 25);

        lblTotalFin.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalFin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalFin.setText("$ 0.0");
        jPanel1.add(lblTotalFin);
        lblTotalFin.setBounds(260, 55, 180, 25);

        lblPagoMensual.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPagoMensual.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPagoMensual.setText("$ 0.0");
        jPanel1.add(lblPagoMensual);
        lblPagoMensual.setBounds(480, 55, 180, 25);

        getContentPane().add(jPanel1);
        jPanel1.setBounds(40, 250, 700, 100);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Mis Cotizaciones");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(300, 370, 160, 25);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activas", "No Activas" }));
        cmbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusActionPerformed(evt);
            }
        });
        getContentPane().add(cmbStatus);
        cmbStatus.setBounds(520, 370, 150, 26);

        tbDatos.setModel(new javax.swing.table.DefaultTableModel(
    new Object [][] {

    },
    new String [] {
        "Num. Cotización", "Descripción", "Precio", "Plazos"
    }
));
        jScrollPane1.setViewportView(tbDatos);

        getContentPane().add(jScrollPane1);
        jScrollPane1.setBounds(40, 405, 700, 160);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        getContentPane().add(btnLimpiar);
        btnLimpiar.setBounds(80, 590, 110, 35);

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        getContentPane().add(btnCancelar);
        btnCancelar.setBounds(240, 590, 110, 35);

        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarActionPerformed(evt);
            }
        });
        getContentPane().add(btnCerrar);
        btnCerrar.setBounds(400, 590, 110, 35);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Punto 21: boton Limpiar
    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        this.limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    // Punto 22: boton Cancelar
    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
        this.limpiar();
        this.deshabilitar();
    }//GEN-LAST:event_btnCancelarActionPerformed

    // Punto 23: boton Cerrar
    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        // TODO add your handling code here:
        if (JOptionPane.YES_OPTION == JOptionPane.showConfirmDialog(this, "¿Deseas salir?",
                "Cotizacion", JOptionPane.YES_NO_OPTION)) {
            this.dispose();
        }
    }//GEN-LAST:event_btnCerrarActionPerformed

    // Punto 24: boton Nuevo
    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        // TODO add your handling code here:
        this.limpiar();
        this.habilitar();
        this.txtNumCotizacion.requestFocus();
    }//GEN-LAST:event_btnNuevoActionPerformed

    // Boton Guardar: inserta una cotizacion nueva o actualiza una existente
    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:
        if (!this.validar()) {
            this.mostrarMensaje("Faltan datos por capturar o el precio no es un numero", "Cotizacion");
            return;
        }
        this.cotizacion = this.llenarObjeto();
        int res;
        Cotizacion existente = (Cotizacion) this.db.buscar(this.cotizacion.getNumCotizacion());

        if (existente == null) {
            // cotizacion nueva
            this.cotizacion.setStatus(0);
            res = this.db.insertar(this.cotizacion);
            if (res > 0) {
                this.cotizacion.setIdCotizacion(res);
                this.mostrarMensaje("Se guardo la cotizacion", "Cotizacion");
            }
        } else {
            // ya existe ese numero de cotizacion: se pregunta si se actualiza
            if (JOptionPane.YES_OPTION != JOptionPane.showConfirmDialog(this,
                    "La cotizacion " + existente.getNumCotizacion() + " ya existe. ¿Deseas actualizarla?",
                    "Cotizacion", JOptionPane.YES_NO_OPTION)) {
                return;
            }
            this.cotizacion.setIdCotizacion(existente.getIdCotizacion());
            this.cotizacion.setStatus(existente.getStatus());
            res = this.db.actualizar(this.cotizacion);
            if (res > 0) {
                this.mostrarMensaje("Se actualizo la cotizacion", "Cotizacion");
            }
        }

        if (res <= 0) {
            this.mostrarMensaje("No se pudo guardar. Revisa la conexion con MySQL", "Cotizacion");
            return;
        }
        this.mostrarDatos(this.cotizacion);   // muestra pago inicial, total y pago mensual
        this.deshabilitar();
        this.actualizarTabla();
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Combo Activas / No Activas: vuelve a llenar la tabla
    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
        this.actualizarTabla();
    }//GEN-LAST:event_cmbStatusActionPerformed

    // La X de la ventana tambien pide confirmacion, igual que el boton Cerrar
    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        // TODO add your handling code here:
        this.btnCerrar.doClick();
    }//GEN-LAST:event_formWindowClosing

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(jdlCotizacion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                jdlCotizacion dialog = new jdlCotizacion(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnDeshabilitar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnHabilitar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private com.toedter.calendar.JDateChooser jdcFecha;
    private javax.swing.JLabel lblPagoInicial;
    private javax.swing.JLabel lblPagoMensual;
    private javax.swing.JLabel lblTotalFin;
    private javax.swing.JRadioButton rdb12;
    private javax.swing.JRadioButton rdb24;
    private javax.swing.JRadioButton rdb36;
    private javax.swing.JRadioButton rdb48;
    private javax.swing.JSpinner spnPorcentaje;
    private javax.swing.JTable tbDatos;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtNumCotizacion;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
