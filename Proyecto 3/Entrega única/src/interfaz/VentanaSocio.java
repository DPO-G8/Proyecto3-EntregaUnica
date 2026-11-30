package interfaz;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import controlador.Club;
import logica.usuarios.Socio;

public class VentanaSocio extends JFrame {
	private static final long serialVersionUID = 1L;
	private Club club;
	private Socio socio;

	public VentanaSocio(Club club, Socio socio) {
		this.club = club;
		this.socio = socio;
		setTitle("Club Deportivo Seneca - Socio " + socio.getLogin());
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(900, 600);
		setLocationRelativeTo(null);
		add(new JLabel("Ventana del socio - Esqueleto", SwingConstants.CENTER));
	}
}