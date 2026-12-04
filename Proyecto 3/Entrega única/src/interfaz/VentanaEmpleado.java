package interfaz;

import controlador.Club;
import logica.usuarios.Empleado;

public class VentanaEmpleado extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaEmpleado(Club club, Empleado empleado) {
		super(club, "Club Deportivo Seneca - Empleado " + empleado.getLogin(), empleado.getLogin());
		agregarSeccion("Mi perfil", new PanelPerfilEmpleado(club, empleado));
		agregarSeccion("Turnos", new PanelTurnos(club, empleado));
		agregarSeccion("Sugerencias", new PanelSugerencias(club, empleado));
		agregarSeccion("Tienda", new PanelTienda(club, empleado));
		agregarSeccion("Torneos", new PanelTorneos(club, empleado));
	}
}