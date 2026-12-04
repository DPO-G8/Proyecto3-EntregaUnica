package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import controlador.Club;
import logica.tienda.Articulo;
import logica.tienda.Bebida;
import logica.tienda.Producto;
import logica.tienda.Snack;
import logica.tienda.Venta;
import logica.usuarios.Bono;
import logica.usuarios.Socio;
import logica.usuarios.Usuario;

public class DialogoCompra extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String AGREGAR = "Agregar";
	private static final String QUITAR = "Quitar";
	private static final String COMPRAR = "Comprar";
	private static final String CANCELAR = "Cancelar";

	private Club club;
	private Usuario usuario;
	private Map<Integer, Integer> pedido;
	private List<Integer> idsPedido;
	private List<Bono> bonosDisponibles;
	private Venta venta;

	private TablaPanel tablaProductos;
	private TablaPanel tablaPedido;
	private JLabel etiquetaSubtotal;
	private JTextField campoPropina;
	private JTextField campoPuntos;
	private JComboBox<String> comboBono;

	public DialogoCompra(Component padre, Club club, Usuario usuario) {
		super(padre == null ? null : SwingUtilities.getWindowAncestor(padre), "Tienda y cafeteria",
				ModalityType.APPLICATION_MODAL);
		this.club = club;
		this.usuario = usuario;
		this.pedido = new LinkedHashMap<Integer, Integer>();
		this.idsPedido = new ArrayList<Integer>();

		setLayout(new BorderLayout(10, 10));
		setSize(960, 720);
		setLocationRelativeTo(padre);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));
		centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 0));

		tablaProductos = new TablaPanel(new String[] { "Id", "Nombre", "Tipo", "Precio", "Disp." });
		tablaProductos.anchoColumna(0, 40);
		tablaProductos.anchoColumna(1, 200);
		tablaProductos.anchoColumna(4, 50);
		centro.add(crearBloque(tablaProductos, crearBoton("Agregar al pedido", AGREGAR)));

		tablaPedido = new TablaPanel(new String[] { "Producto", "Cant.", "Subtotal" });
		tablaPedido.anchoColumna(0, 200);
		centro.add(crearBloque(tablaPedido, crearBoton("Quitar", QUITAR)));

		add(centro, BorderLayout.CENTER);

		JPanel este = new JPanel(new BorderLayout(10, 10));
		este.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

		JPanel datos = new JPanel(new GridLayout(0, 1, 5, 5));
		etiquetaSubtotal = new JLabel();
		datos.add(etiquetaSubtotal);
		if (usuario.getPorcentajeDescuento() > 0) {
			datos.add(new JLabel("Descuento " + Math.round(usuario.getPorcentajeDescuento() * 100)
					+ "% incluido en el total"));
		}
		datos.add(new JLabel("Propina (cafeteria) %"));
		campoPropina = new JTextField("10");
		datos.add(campoPropina);
		datos.add(new JLabel("Puntos a redimir (disponibles: " + usuario.getPuntosFidelidad() + ")"));
		campoPuntos = new JTextField("0");
		datos.add(campoPuntos);
		datos.add(new JLabel("Bono de torneo (no acumulable)"));
		comboBono = new JComboBox<String>();
		comboBono.addItem("Ninguno");
		bonosDisponibles = new ArrayList<Bono>();
		if (usuario instanceof Socio && usuario.getPorcentajeDescuento() == 0) {
			for (Bono bono : ((Socio) usuario).getBonos()) {
				if (!bono.isUsado()) {
					bonosDisponibles.add(bono);
					comboBono.addItem("Bono " + Math.round(bono.getPorcentaje() * 100) + "%");
				}
			}
		}
		comboBono.setEnabled(!bonosDisponibles.isEmpty());
		datos.add(comboBono);
		este.add(datos, BorderLayout.NORTH);
		este.setPreferredSize(new Dimension(280, 0));

		JPanel botones = new JPanel(new FlowLayout());
		botones.add(crearBoton("Comprar", COMPRAR));
		botones.add(crearBoton("Cancelar", CANCELAR));
		este.add(botones, BorderLayout.SOUTH);

		add(este, BorderLayout.EAST);

		cargarProductos();
		actualizarPedido();
	}

	private JPanel crearBloque(TablaPanel tabla, JButton boton) {
		JPanel bloque = new JPanel(new BorderLayout(5, 5));
		bloque.add(tabla, BorderLayout.CENTER);
		JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
		sur.add(boton);
		bloque.add(sur, BorderLayout.SOUTH);
		return bloque;
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	public Venta getVenta() {
		return venta;
	}

	private void cargarProductos() {
		List<Object[]> filas = new ArrayList<Object[]>();
		for (Producto p : club.getGestorVentas().getProductos().values()) {
			String tipo = p instanceof Articulo ? "ARTICULO" : (p instanceof Bebida ? "BEBIDA" : "SNACK");
			Object disponible = p instanceof Articulo ? (Object) ((Articulo) p).getCantidadDisponible() : "-";
			filas.add(new Object[] { p.getIdProducto(), p.getNombre(), tipo, Math.round(p.getPrecio()), disponible });
		}
		tablaProductos.setDatos(filas);
	}

	private void actualizarPedido() {
		List<Object[]> filas = new ArrayList<Object[]>();
		idsPedido = new ArrayList<Integer>(pedido.keySet());
		double subtotal = 0;
		for (Integer id : idsPedido) {
			Producto p = club.getGestorVentas().getProductos().get(id);
			int cantidad = pedido.get(id);
			double parcial = p.getPrecio() * cantidad;
			subtotal += parcial;
			filas.add(new Object[] { p.getNombre(), cantidad, Math.round(parcial) });
		}
		tablaPedido.setDatos(filas);
		etiquetaSubtotal.setText("Subtotal: $" + Math.round(subtotal));
		campoPropina.setEnabled(hayCafeteria());
	}

	private boolean hayCafeteria() {
		for (Integer id : pedido.keySet()) {
			if (!(club.getGestorVentas().getProductos().get(id) instanceof Articulo)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(AGREGAR)) {
			agregar();
		} else if (comando.equals(QUITAR)) {
			quitar();
		} else if (comando.equals(COMPRAR)) {
			comprar();
		} else if (comando.equals(CANCELAR)) {
			dispose();
		}
	}

	private void agregar() {
		Object valor = tablaProductos.valorSeleccionado(0);
		if (valor == null) {
			Mensajes.error(this, new Exception("Elija un producto de la lista"));
			return;
		}
		try {
			int id = (Integer) valor;
			Producto elegido = club.getGestorVentas().buscarProducto(id);
			boolean esArticulo = elegido instanceof Articulo;
			if (!pedido.isEmpty() && esArticulo == hayCafeteria()) {
				throw new Exception("No se pueden mezclar articulos de la tienda con productos de la cafeteria");
			}
			if (elegido instanceof Snack) {
				List<String> alergenos = ((Snack) elegido).getAlergenos();
				String texto = alergenos.isEmpty() ? "ninguno registrado" : String.join(", ", alergenos);
				if (!Mensajes.confirmar(this, "Alergenos de " + elegido.getNombre() + ": " + texto + ". Agregar al pedido?")) {
					return;
				}
			}
			Formulario formulario = new Formulario(this, "Cantidad de " + elegido.getNombre());
			formulario.agregarNumero("Cantidad");
			if (!formulario.mostrar()) {
				return;
			}
			int cantidad = formulario.entero(0);
			if (cantidad <= 0) {
				throw new Exception("La cantidad debe ser positiva");
			}
			int actual = pedido.containsKey(id) ? pedido.get(id) : 0;
			pedido.put(id, actual + cantidad);
			actualizarPedido();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void quitar() {
		int fila = tablaPedido.filaSeleccionada();
		if (fila < 0) {
			Mensajes.error(this, new Exception("Elija una linea del pedido"));
			return;
		}
		pedido.remove(idsPedido.get(fila));
		actualizarPedido();
	}

	private void comprar() {
		try {
			double propina = 0;
			if (hayCafeteria()) {
				propina = Double.parseDouble(campoPropina.getText().trim()) / 100;
			}
			int puntos = Integer.parseInt(campoPuntos.getText().trim());
			Bono bono = null;
			if (comboBono.getSelectedIndex() > 0) {
				bono = bonosDisponibles.get(comboBono.getSelectedIndex() - 1);
				if (puntos > 0) {
					throw new Exception("El bono no es acumulable con la redencion de puntos");
				}
			}
			venta = club.getGestorVentas().comprar(usuario, pedido, propina, puntos);
			if (bono != null) {
				club.getGestorVentas().redimirBono((Socio) usuario, bono, venta);
			}
			Mensajes.info(this, "Compra realizada. Total: $" + Math.round(venta.calcularTotal())
					+ (usuario.getPorcentajeDescuento() > 0
							? "\nDescuento aplicado: " + Math.round(usuario.getPorcentajeDescuento() * 100) + "%"
							: "")
					+ "\nPuntos de fidelidad: " + usuario.getPuntosFidelidad());
			dispose();
		} catch (NumberFormatException ex) {
			Mensajes.error(this, new Exception("La propina y los puntos deben ser numeros"));
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}
}