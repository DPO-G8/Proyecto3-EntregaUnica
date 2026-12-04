package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import logica.usuarios.Usuario;

public class PanelTienda extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String COMPRAR = "Comprar";

	private Club club;
	private Usuario usuario;
	private TablaPanel tablaCatalogo;

	public PanelTienda(Club club, Usuario usuario) {
		this.club = club;
		this.usuario = usuario;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Tienda y cafeteria");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		norte.add(crearBoton("Actualizar", ACTUALIZAR), BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		tablaCatalogo = new TablaPanel(new String[] { "Id", "Nombre", "Tipo", "Precio", "Disp." });
		tablaCatalogo.anchoColumna(0, 40);
		tablaCatalogo.anchoColumna(1, 250);
		tablaCatalogo.anchoColumna(4, 60);
		add(tablaCatalogo, BorderLayout.CENTER);

		JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
		sur.add(crearBoton("Comprar", COMPRAR));
		add(sur, BorderLayout.SOUTH);

		cargarCatalogo();
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	private void cargarCatalogo() {
		List<Object[]> filas = new ArrayList<Object[]>();
		for (Producto p : club.getGestorVentas().getProductos().values()) {
			String tipo = p instanceof Articulo ? "ARTICULO" : (p instanceof Bebida ? "BEBIDA" : "SNACK");
			Object disponible = p instanceof Articulo ? (Object) ((Articulo) p).getCantidadDisponible() : "-";
			filas.add(new Object[] { p.getIdProducto(), p.getNombre(), tipo, Math.round(p.getPrecio()), disponible });
		}
		tablaCatalogo.setDatos(filas);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(COMPRAR)) {
			new DialogoCompra(this, club, usuario).setVisible(true);
			cargarCatalogo();
		} else if (comando.equals(ACTUALIZAR)) {
			cargarCatalogo();
		}
	}
}