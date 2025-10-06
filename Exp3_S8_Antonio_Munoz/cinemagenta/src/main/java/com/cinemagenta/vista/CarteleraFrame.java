package com.cinemagenta.vista;

import com.cinemagenta.dao.PeliculaDAO;
import com.cinemagenta.modelo.Pelicula;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CarteleraFrame extends JFrame {
    
    //Campos del formulario
    private final JTextField txtId       = new JTextField(3);
    private final JTextField txtTitulo   = new JTextField(15);
    private final JTextField txtDirector = new JTextField(15);
    private final JTextField txtAnio     = new JTextField(5);
    private final JTextField txtAnioDesde = new JTextField(5);
    private final JTextField txtAnioHasta = new JTextField(5);
    private final JTextField txtDuracion = new JTextField(5);
    private final JTextField txtGenero   = new JTextField(15);
    
    //Botones de la tabla
    private final JButton btnInsertar  = new JButton("Insertar");
    private final JButton btnListar    = new JButton("Listar");
    private final JButton btnModificar = new JButton("Modificar");
    private final JButton btnEliminar  = new JButton("Eliminar");
    private final JButton btnBuscar    = new JButton("Buscar");
    private final JButton btnLimpiar   = new JButton("Limpiar");

    
    //Tabla para mostrar la cartelera
    private final DefaultTableModel modelo =
        new DefaultTableModel(new String[]{"ID","Título","Director","Año","Duración","Género"}, 0) {
            @Override 
            public boolean isCellEditable(int r, int c){ 
                return false; //Override para no permitir que se puedan editar directamente las celdas de la tabla
                              //Se debe editar unicamente desde los campos del formulario
            }
        };
    private final JTable tabla = new JTable(modelo);

    //DAO que permitira la interaccion con la base de datos
    private final PeliculaDAO dao = new PeliculaDAO();
    
    //Constructor
    public CarteleraFrame() {
        setTitle("Cartelera de Cine Magenta");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 500);
        setLocationRelativeTo(null);
        
        //Panel del formulario
        JPanel form = new JPanel(new FlowLayout());
        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Título:")); form.add(txtTitulo);
        form.add(new JLabel("Director:")); form.add(txtDirector);
        form.add(new JLabel("Año:")); form.add(txtAnio);
        form.add(new JLabel("Desde:")); form.add(txtAnioDesde);
        form.add(new JLabel("Hasta:")); form.add(txtAnioHasta);
        form.add(new JLabel("Duración:")); form.add(txtDuracion);
        form.add(new JLabel("Género:")); form.add(txtGenero);
        
        //Panel de botones
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(btnInsertar);
        botones.add(btnListar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnBuscar);
        botones.add(btnLimpiar);
        
        //Agregamos los paneles al frame
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        txtId.setEditable(true); //ID editable para poder realizar busqueda de peliculas por id

        //Listeners
        btnInsertar.addActionListener(e -> insertar());
        btnListar.addActionListener(e -> listar(dao.listar()));
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnBuscar.addActionListener(e -> buscar());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        //Permitir llenar los datos del formulario seleccionando una fila de la tabla con el mouse
        //Se agrega solo por comodidad
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tabla.getSelectedRow();
                if (fila >= 0) {
                    txtId.setText(tabla.getValueAt(fila, 0).toString());
                    txtTitulo.setText(tabla.getValueAt(fila, 1).toString());
                    txtDirector.setText(tabla.getValueAt(fila, 2).toString());
                    txtAnio.setText(tabla.getValueAt(fila, 3).toString());
                    txtDuracion.setText(tabla.getValueAt(fila, 4).toString());
                    txtGenero.setText(tabla.getValueAt(fila, 5).toString());
                }
            }
        });
        
        listar(dao.listar());
    }

    private Pelicula leerFormulario(boolean requiereId) {
        if (requiereId && txtId.getText().trim().isEmpty()){
            throw new IllegalArgumentException("ID requerido");
        }
        String titulo = txtTitulo.getText().trim();
        String director = txtDirector.getText().trim();
        String genero = txtGenero.getText().trim();

        if (titulo.isEmpty() || director.isEmpty()){
            throw new IllegalArgumentException("Título y Director son obligatorios");
        }
        int anio = Integer.parseInt(txtAnio.getText().trim());
        int duracion = Integer.parseInt(txtDuracion.getText().trim());
        int id = requiereId ? Integer.parseInt(txtId.getText().trim()) : 0;

        return new Pelicula(id, titulo, director, anio, duracion, genero);
    }
    //Agregar una nueva pelicula a la cartelera
    private void insertar() {
        try {
            Pelicula p = leerFormulario(false);
            if (dao.insertar(p)) {
                JOptionPane.showMessageDialog(this, "Película insertada correctamente");
                limpiarCampos();
                listar(dao.listar());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Año y duración deben ser números enteros");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    //Modificar una pelicula en la cartelera
    private void modificar() {
        try {
            Pelicula p = leerFormulario(true);
            if (dao.modificar(p)) {
                JOptionPane.showMessageDialog(this, "Película modificada correctamente");
                limpiarCampos();
                listar(dao.listar());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, año y duración deben ser números enteros");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    //Eliminar pelicula de la cartelera
    private void eliminar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            int confirm = JOptionPane.showConfirmDialog(this,"¿Eliminar ID " + id + "?","Confirmar",JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (dao.eliminar(id)) {
                    JOptionPane.showMessageDialog(this, "Película eliminada correctamente");
                    limpiarCampos();
                    listar(dao.listar());
                } else {
                    JOptionPane.showMessageDialog(this, "No se encontró la película");
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido");
        }
    }
    
    //Listar peliculas de la cartelera
    private void listar(List<Pelicula> lista) {
        modelo.setRowCount(0);
        for (Pelicula p : lista) {
            modelo.addRow(new Object[]{ p.getId(), p.getTitulo(), p.getDirector(), p.getAnio(), p.getDuracion(), p.getGenero() });
        }
    }
    private void buscar() {
    // Leer ID si se ingresó
        Integer id = null, anioMin = null, anioMax = null;
        try {
            if (!txtId.getText().trim().isEmpty()){
                id = Integer.parseInt(txtId.getText().trim());
            }
            if (!txtAnioDesde.getText().trim().isEmpty()){
                anioMin = Integer.parseInt(txtAnioDesde.getText().trim());
            }
            if (!txtAnioHasta.getText().trim().isEmpty()){
                anioMax = Integer.parseInt(txtAnioHasta.getText().trim());
            }
        }catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Los campos de año deben ser numéricos");
            return;
        }

        // Leer los demás campos
        String titulo = txtTitulo.getText().trim();
        String director = txtDirector.getText().trim();
        String genero = txtGenero.getText().trim();
        // Llamar al DAO
        listar(dao.buscar(
            id,
            titulo.isEmpty() ? null : titulo,
            director.isEmpty() ? null : director,
            txtAnio.getText().trim().isEmpty() ? null : Integer.parseInt(txtAnio.getText().trim()),
            txtAnioDesde.getText().trim().isEmpty() ? null : Integer.parseInt(txtAnioDesde.getText().trim()),
            txtAnioHasta.getText().trim().isEmpty() ? null : Integer.parseInt(txtAnioHasta.getText().trim()),
            genero.isEmpty() ? null : genero
        ));
    }
    
    private void limpiarCampos() {
        txtId.setText("");
        txtTitulo.setText("");
        txtDirector.setText("");
        txtAnio.setText("");
        txtDuracion.setText("");
        txtGenero.setText("");
        txtAnioDesde.setText("");
        txtAnioHasta.setText("");
    }
}