package interfaz;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import controlador.Club;
import logica.usuarios.Empleado;

public class VentanaEmpleado extends JFrame {
	private static final long serialVersionUID = 1L;
	private Club club;
	private Empleado empleado;

	public VentanaEmpleado(Club club, Empleado empleado) {
		this.club = club;
		this.empleado = empleado;
		setTitle("Club Deportivo Seneca - Empleado " + empleado.getLogin());
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(900, 600);
		setLocationRelativeTo(null);
		add(new JLabel("Ventana del empleado - Esqueleto", SwingConstants.CENTER));
	}
}