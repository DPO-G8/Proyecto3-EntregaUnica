package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.usuarios.Empleado;
import logica.usuarios.Entrenador;
import logica.usuarios.Fisioterapeuta;

public class PanelPerfilEmpleado extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String COMPARTIR = "Compartir";

	private Club club;
	private Empleado empleado;

	private JLabel valorLogin;
	private JLabel valorRol;
	private JLabel valorCodigo;
	private JLabel valorDescuento;
	private JLabel valorPuntos;

	public PanelPerfilEmpleado(Club club, Empleado empleado) {
		this.club = club;
		this.empleado = empleado;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Mi perfil");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		norte.add(crearBoton("Actualizar", ACTUALIZAR), BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(5, 2, 10, 10));
		valorLogin = crearValor();
		valorRol = crearValor();
		valorCodigo = crearValor();
		valorDescuento = crearValor();
		valorPuntos = crearValor();
		agregarFila(centro, "Login", valorLogin);
		agregarFila(centro, "Rol", valorRol);
		agregarFila(centro, "Codigo de descuento", valorCodigo);
		agregarFila(centro, "Descuento propio", valorDescuento);
		agregarFila(centro, "Puntos de fidelidad", valorPuntos);
		JPanel contenedor = new JPanel(new BorderLayout());
		contenedor.add(centro, BorderLayout.NORTH);
		add(contenedor, BorderLayout.CENTER);

		JPanel sur = new JPanel(new BorderLayout(5, 5));
		sur.add(new JLabel("Compartir mi codigo con un socio (le da 8% de descuento)"), BorderLayout.NORTH);
		JPanel boton = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
		boton.add(crearBoton("Compartir mi codigo", COMPARTIR));
		sur.add(boton, BorderLayout.CENTER);
		add(sur, BorderLayout.SOUTH);

		cargarDatos();
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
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
		String rol = "Empleado";
		if (empleado instanceof Entrenador) {
			rol = "Entrenador";
		} else if (empleado instanceof Fisioterapeuta) {
			rol = "Fisioterapeuta";
		}
		valorLogin.setText(empleado.getLogin());
		valorRol.setText(rol);
		valorCodigo.setText(empleado.getCodigoDescuento());
		valorDescuento.setText(Math.round(empleado.getPorcentajeDescuento() * 100) + "%");
		valorPuntos.setText(String.valueOf(empleado.getPuntosFidelidad()));
	}

	private void compartir() {
		Formulario f = new Formulario(this, "Compartir mi codigo");
		f.agregarTexto("Login del socio");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorUsuarios().compartirCodigo(empleado, f.valor(0));
			Mensajes.info(this, "Codigo compartido: " + f.valor(0) + " tendra 8% de descuento");
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (ACTUALIZAR.equals(comando)) {
			cargarDatos();
		} else if (COMPARTIR.equals(comando)) {
			compartir();
		}
	}
}