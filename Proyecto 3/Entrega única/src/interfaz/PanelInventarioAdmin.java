package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.tienda.Articulo;
import logica.tienda.Producto;
import logica.tienda.Sugerencia;
import logica.usuarios.Administrador;

public class PanelInventarioAdmin extends JPanel{
	private static final long serialVersionUID = 1L;
	private Club club;
    private Administrador administrador;
    private TablaPanel tablaInventario;
    private TablaPanel tablaSugerencias;
    private List<Producto> productos;
    private List<Sugerencia> sugerencias;
    
    public PanelInventarioAdmin(Club club, Administrador administrador) {
    	this.club = club;
    	this.administrador = administrador;
    	this.productos = new ArrayList<Producto>();
    	this.sugerencias = new ArrayList<Sugerencia>();
    	setLayout(new BorderLayout(10,10));
    	setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
    	
    	//NORTH
    	JPanel norte = new JPanel(new BorderLayout());
        norte.add(new JLabel("Inventario y sugerencias"), BorderLayout.WEST);
        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.addActionListener(e -> actualizar());
        norte.add(botonActualizar, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);
        
        //CENTER
        tablaInventario = new TablaPanel(new String[] { "Id", "Nombre","Tipo", "Precio", "Categoria", "Cantidad", "Ubicacion" });
        tablaSugerencias = new TablaPanel(new String[] { "Id", "Nombre","Tipo", "Precio" });
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(new JLabel("Productos"), BorderLayout.NORTH);
        arriba.add(tablaInventario, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(new JLabel("Sugerencias pendientes"), BorderLayout.NORTH);
        abajo.add(tablaSugerencias, BorderLayout.CENTER);
        JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));
        centro.add(arriba);
        centro.add(abajo);
        add(centro, BorderLayout.CENTER);
        
        //SOUTH
        JPanel sur = new JPanel(new FlowLayout());
        JButton botonReponer = new JButton("Reponer");
        JButton botonMover = new JButton("Mover Producto");
        JButton botonAprobar = new JButton("Aprobar sugerencia");
        JButton botonRechazar = new JButton("Rechazar sugerencia");
        botonReponer.addActionListener(e -> reponer());
        botonMover.addActionListener(e -> mover());
        botonAprobar.addActionListener(e -> resolverSugerencia(true));
        botonRechazar.addActionListener(e -> resolverSugerencia(false));
        sur.add(botonReponer);
        sur.add(botonMover);
        sur.add(botonAprobar);
        sur.add(botonRechazar);
        add(sur, BorderLayout.SOUTH);

        actualizar();
    }
    private void actualizar() {
        try {
            cargarInventario();
            cargarSugerencias();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    private void cargarInventario() throws Exception {
        productos = club.getGestorInventario().listarProductos(administrador);
        List<Object[]> filas = new ArrayList<Object[]>();
        for (Producto p : productos) {
            String tipo = p.getClass().getSimpleName();
            String precio = "$" + String.format("%,.0f", p.getPrecio());
            if (p instanceof Articulo) {
                Articulo a = (Articulo) p;
                filas.add(new Object[] { p.getIdProducto(), p.getNombre(), tipo, precio,a.getCategoria(), a.getCantidadDisponible(), a.getUbicacion() });
            } else {
                filas.add(new Object[] { p.getIdProducto(), p.getNombre(), tipo, precio, "-", "-", "-" });
            }
        }
        tablaInventario.setDatos(filas);
    }
    
    private void cargarSugerencias() throws Exception {
        sugerencias = club.getGestorInventario().sugerenciasPendientes(administrador);
        List<Object[]> filas = new ArrayList<Object[]>();
        for (Sugerencia s : sugerencias) {
            Producto p = s.getProducto();
            String tipo = p.getClass().getSimpleName();
            String precio = "$" + String.format("%,.0f", p.getPrecio());
            filas.add(new Object[] { p.getIdProducto(), p.getNombre(), tipo, precio });
        }
        tablaSugerencias.setDatos(filas);
    }
    
    private Articulo articuloSeleccionado() throws Exception {
        int fila = tablaInventario.filaSeleccionada();
        if (fila < 0) {
            throw new Exception("Seleccione un articulo de la tabla de inventario");
        }
        Producto p = productos.get(fila);
        if (!(p instanceof Articulo)) {
            throw new Exception("Solo los articulos tienen unidades en inventario, seleccione un articulo");
        }
        return (Articulo) p;
    }
    
    
    //Dialogo para reponer articulos
    private void reponer() {
        try {
            Articulo articulo = articuloSeleccionado();
            Formulario f = new Formulario(this, "Reponer");
            f.agregarNumero("Unidades a agregar");
            if (!f.mostrar()) {
                return;
            }
            club.getGestorInventario().reponerInventario(administrador, articulo.getIdProducto(), f.entero(0));
            actualizar();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    //Dialogo para mover articulos
    private void mover() {
        try {
            Articulo articulo = articuloSeleccionado();
            Formulario f = new Formulario(this, "Mover");
            f.agregarTexto("Nueva ubicacion");
            if (!f.mostrar()) {
                return;
            }
            club.getGestorInventario().moverArticulo(administrador, articulo.getIdProducto(), f.valor(0));
            actualizar();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    private void resolverSugerencia(boolean aprobar) {
        int fila = tablaSugerencias.filaSeleccionada();
        if (fila < 0) {
            Mensajes.error(this, new Exception("Seleccione una sugerencia de la tabla"));
            return;
        }
        try {
            club.getGestorInventario().resolverSugerencia(administrador, sugerencias.get(fila), aprobar);
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
        actualizar();
    }
    
	

}
