package interfaz;

import controlador.Club;
import logica.usuarios.Entrenador;

public class VentanaEntrenador extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaEntrenador(Club club, Entrenador entrenador) {
		super(club, "Club Deportivo Seneca - Entrenador " + entrenador.getLogin(), entrenador.getLogin());
		agregarSeccion("Mi perfil", new PanelPerfilEmpleado(club, entrenador));
		agregarSeccion("Turnos", new PanelTurnos(club, entrenador));
		agregarSeccion("Sugerencias", new PanelSugerencias(club, entrenador));
		agregarSeccion("Tienda", new PanelTienda(club, entrenador));
		agregarSeccion("Torneos", new PanelTorneos(club, entrenador));
		agregarSeccion("Competencias", new PanelCompetencias(club, entrenador));
		agregarSeccion("Entrenamiento", new PanelEntrenador(club, entrenador));
		agregarSeccion("Graficas", new PanelGraficas(club, entrenador));
	}
}