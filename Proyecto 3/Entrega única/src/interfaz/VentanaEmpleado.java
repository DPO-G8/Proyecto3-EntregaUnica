package interfaz;

import controlador.Club;
import logica.usuarios.Empleado;

public class VentanaEmpleado extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaEmpleado(Club club, Empleado empleado) {
		super(club, "Club Deportivo Seneca - Empleado " + empleado.getLogin(), empleado.getLogin());
		agregarSeccion("Turnos", new PanelTurnos(club, empleado));
	}
}