package interfaz;

import controlador.Club;
import logica.usuarios.Administrador;

public class VentanaAdministrador extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaAdministrador(Club club, Administrador administrador) {
		super(club, "Club Deportivo Seneca - Administrador " + administrador.getLogin(), administrador.getLogin());
		agregarSeccion("Torneos", new PanelTorneos(club, administrador));
		agregarSeccion("Historiales", new PanelHistoriales(club));
		agregarSeccion("Ventas", new PanelVentas(club, administrador));
		agregarSeccion("Ranking",new PanelRanking(club));
		agregarSeccion("Turnos", new PanelTurnosAdmin(club,administrador));
		agregarSeccion("Inventario",new PanelInventarioAdmin(club,administrador));
		agregarSeccion("Graficas", new PanelGraficas(club, administrador));
		agregarSeccion("Equipos",new PanelEquiposAdmin(club,administrador));
	}
}