package interfaz;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import controlador.Club;
import logica.usuarios.Administrador;

public class VentanaAdministrador extends JFrame {
	private static final long serialVersionUID = 1L;
	private Club club;
	private Administrador administrador;

	public VentanaAdministrador(Club club, Administrador administrador) {
		this.club = club;
		this.administrador = administrador;
		setTitle("Club Deportivo Seneca - Administrador " + administrador.getLogin());
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(900, 600);
		setLocationRelativeTo(null);
		add(new JLabel("Ventana del administrador - esqueleto", SwingConstants.CENTER));
	}
}