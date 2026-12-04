package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.usuarios.Bono;
import logica.usuarios.Socio;

public class PanelPerfil extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";

	private Club club;
	private Socio socio;

	private JLabel valorLogin;
	private JLabel valorEdad;
	private JLabel valorEstado;
	private JLabel valorPuntos;
	private JLabel valorDescuento;
	private TablaPanel tablaBonos;

	public PanelPerfil(Club club, Socio socio) {
		this.club = club;
		this.socio = socio;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Mi perfil");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		JButton actualizar = new JButton("Actualizar");
		actualizar.setActionCommand(ACTUALIZAR);
		actualizar.addActionListener(this);
		norte.add(actualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(5, 2, 10, 10));
		valorLogin = crearValor();
		valorEdad = crearValor();
		valorEstado = crearValor();
		valorPuntos = crearValor();
		valorDescuento = crearValor();
		agregarFila(centro, "Login", valorLogin);
		agregarFila(centro, "Edad", valorEdad);
		agregarFila(centro, "Estado", valorEstado);
		agregarFila(centro, "Puntos de fidelidad", valorPuntos);
		agregarFila(centro, "Descuento", valorDescuento);
		JPanel contenedor = new JPanel(new BorderLayout());
		contenedor.add(centro, BorderLayout.NORTH);
		add(contenedor, BorderLayout.CENTER);

		JPanel sur = new JPanel(new BorderLayout(5, 5));
		sur.add(new JLabel("Mis bonos de descuento"), BorderLayout.NORTH);
		tablaBonos = new TablaPanel(new String[] { "Bono", "Estado" });
		sur.add(tablaBonos, BorderLayout.CENTER);
		sur.setPreferredSize(new Dimension(0, 200));
		add(sur, BorderLayout.SOUTH);

		cargarDatos();
	}

	private JLabel crearValor() {
		JLabel valor = new JLabel();
		valor.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY),
				BorderFactory.createEmptyBorder(2, 8, 2, 8)));
		return valor;
	}

	private void agregarFila(JPanel panel, String nombre, JLabel valor) {
		panel.add(new JLabel(nombre));
		panel.add(valor);
	}

	private void cargarDatos() {
		valorLogin.setText(socio.getLogin());
		valorEdad.setText(String.valueOf(socio.getEdad()));
		valorEstado.setText(club.getGestorUsuarios().estadoDe(socio));
		valorPuntos.setText(String.valueOf(socio.getPuntosFidelidad()));
		String descuento = Math.round(socio.getPorcentajeDescuento() * 100) + "%";
		if (socio.tieneDescuentoCompartido()) {
			descuento += " (codigo de " + socio.getEmpleadoDescuento().getLogin() + ")";
		}
		valorDescuento.setText(descuento);

		List<Object[]> filas = new ArrayList<Object[]>();
		for (Bono bono : socio.getBonos()) {
			filas.add(new Object[] { Math.round(bono.getPorcentaje() * 100) + "%", bono.isUsado() ? "usado" : "disponible" });
		}
		tablaBonos.setDatos(filas);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(ACTUALIZAR)) {
			cargarDatos();
		}
	}
}