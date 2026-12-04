package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.tienda.Articulo;
import logica.tienda.Bebida;
import logica.tienda.Producto;
import logica.tienda.Snack;
import logica.tienda.Sugerencia;
import logica.usuarios.Empleado;

public class PanelSugerencias extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String PROPONER = "Proponer";

	private Club club;
	private Empleado empleado;

	private TablaPanel tablaSugerencias;

	public PanelSugerencias(Club club, Empleado empleado) {
		this.club = club;
		this.empleado = empleado;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Sugerencias de productos");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		norte.add(crearBoton("Actualizar", ACTUALIZAR), BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new BorderLayout(5, 5));
		centro.add(new JLabel("Mis sugerencias"), BorderLayout.NORTH);
		tablaSugerencias = new TablaPanel(new String[] { "Producto", "Tipo", "Precio", "Detalle", "Estado" });
		centro.add(tablaSugerencias, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		JPanel este = new JPanel(new BorderLayout());
		este.add(crearBoton("Proponer producto", PROPONER), BorderLayout.NORTH);
		este.setPreferredSize(new Dimension(190, 0));
		add(este, BorderLayout.EAST);

		cargarDatos();
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	private void cargarDatos() {
		List<Object[]> filas = new ArrayList<Object[]>();
		try {
			for (Sugerencia s : club.getGestorInventario().consultarSugerencias(empleado)) {
				Producto p = s.getProducto();
				String tipo;
				String detalle;
				if (p instanceof Articulo) {
					tipo = "Articulo";
					detalle = ((Articulo) p).getCategoria();
				} else if (p instanceof Bebida) {
					tipo = "Bebida";
					detalle = ((Bebida) p).isCaliente() ? "caliente" : "fria";
				} else {
					tipo = "Snack";
					List<String> alergenos = ((Snack) p).getAlergenos();
					detalle = String.join(", ", alergenos);
				}
				filas.add(new Object[] { p.getNombre(), tipo, String.format("$%,.0f", p.getPrecio()), detalle,
						s.getEstado() });
			}
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
		tablaSugerencias.setDatos(filas);
	}

	private void proponer() {
		Formulario f = new Formulario(this, "Proponer producto");
		f.agregarOpciones("Tipo", new String[] { "Articulo", "Bebida", "Snack" });
		f.agregarTexto("Nombre");
		f.agregarNumero("Precio");
		if (!f.mostrar()) {
			return;
		}
		try {
			String tipo = f.valor(0);
			String nombre = f.valor(1);
			double precio = f.decimal(2);
			int id = club.getGestorInventario().siguienteIdProducto();

			Formulario g = new Formulario(this, "Proponer " + tipo.toLowerCase());
			if (tipo.equals("Articulo")) {
				g.agregarTexto("Categoria");
			} else if (tipo.equals("Bebida")) {
				g.agregarOpciones("Es caliente", new String[] { "Si", "No" });
			} else {
				g.agregarTexto("Alergenos (separados por coma, o ninguno)");
			}
			if (!g.mostrar()) {
				return;
			}

			Producto producto;
			if (tipo.equals("Articulo")) {
				producto = new Articulo(id, nombre, precio, g.valor(0), 0, "Bodega");
			} else if (tipo.equals("Bebida")) {
				producto = new Bebida(id, nombre, precio, g.valor(0).equals("Si"));
			} else {
				List<String> alergenos = new ArrayList<String>();
				for (String a : g.valor(0).split(",")) {
					if (!a.trim().isEmpty()) {
						alergenos.add(a.trim());
					}
				}
				producto = new Snack(id, nombre, precio, alergenos);
			}
			club.getGestorInventario().proponerProducto(empleado, producto);
			Mensajes.info(this, "Sugerencia enviada, queda PENDIENTE");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (ACTUALIZAR.equals(comando)) {
			cargarDatos();
		} else if (PROPONER.equals(comando)) {
			proponer();
		}
	}
}