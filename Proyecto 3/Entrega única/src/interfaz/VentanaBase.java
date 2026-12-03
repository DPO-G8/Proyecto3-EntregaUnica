package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import controlador.Club;
//*Se apoya en la IAG para crear este archivo  */
public class VentanaBase extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final Color FONDO_ARRIBA = new Color(28, 42, 74);
	private static final Color FONDO_ABAJO = new Color(16, 24, 46);
	private static final Color SELECCION = new Color(52, 84, 150);

	protected Club club;

	private CardLayout tarjetas;
	private JPanel contenido;
	private JPanel panelBotones;
	private List<JButton> botones;
	private JButton seleccionado;

	public VentanaBase(Club club, String titulo, String nombreUsuario) {
		this.club = club;
		this.botones = new ArrayList<JButton>();

		setTitle(titulo);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1000, 650);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());

		add(crearBarraLateral(nombreUsuario), BorderLayout.WEST);

		tarjetas = new CardLayout();
		contenido = new JPanel(tarjetas);
		contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		add(contenido, BorderLayout.CENTER);
	}

	private JPanel crearBarraLateral(String nombreUsuario) {
		JPanel barra = new JPanel(new BorderLayout(0, 10)) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setPaint(new GradientPaint(0, 0, FONDO_ARRIBA, 0, getHeight(), FONDO_ABAJO));
				g2.fillRect(0, 0, getWidth(), getHeight());
				g2.dispose();
			}
		};
		barra.setPreferredSize(new Dimension(190, 0));
		barra.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

		JPanel norte = new JPanel(new GridLayout(2, 1));
		norte.setOpaque(false);
		JLabel club = new JLabel("Club Deportivo Seneca");
		club.setForeground(Color.WHITE);
		club.setFont(club.getFont().deriveFont(Font.BOLD, 14f));
		JLabel usuario = new JLabel(nombreUsuario);
		usuario.setForeground(new Color(170, 185, 215));
		norte.add(club);
		norte.add(usuario);
		barra.add(norte, BorderLayout.NORTH);

		panelBotones = new JPanel(new GridLayout(0, 1, 0, 6));
		panelBotones.setOpaque(false);
		JPanel envoltorio = new JPanel(new BorderLayout());
		envoltorio.setOpaque(false);
		envoltorio.add(panelBotones, BorderLayout.NORTH);
		barra.add(envoltorio, BorderLayout.CENTER);

		JButton cerrar = crearBoton("Cerrar sesion");
		cerrar.addActionListener(e -> cerrarSesion());
		barra.add(cerrar, BorderLayout.SOUTH);

		return barra;
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.setHorizontalAlignment(SwingConstants.LEFT);
		boton.setForeground(Color.WHITE);
		boton.setContentAreaFilled(false);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
		boton.setOpaque(false);
		boton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
		return boton;
	}

	public void agregarSeccion(String nombre, JComponent panel) {
		contenido.add(panel, nombre);

		JButton boton = crearBoton(nombre);
		boton.addActionListener(e -> mostrarSeccion(nombre, boton));
		botones.add(boton);
		panelBotones.add(boton);

		if (seleccionado == null) {
			mostrarSeccion(nombre, boton);
		}
	}

	private void mostrarSeccion(String nombre, JButton boton) {
		tarjetas.show(contenido, nombre);
		for (JButton otro : botones) {
			otro.setOpaque(false);
			otro.setFont(otro.getFont().deriveFont(Font.PLAIN));
		}
		boton.setOpaque(true);
		boton.setBackground(SELECCION);
		boton.setFont(boton.getFont().deriveFont(Font.BOLD));
		seleccionado = boton;
		panelBotones.repaint();
	}

	private void cerrarSesion() {
		dispose();
		new VentanaLogin(club).setVisible(true);
	}
}