package interfaz;

import controlador.Club;
import logica.usuarios.Entrenador;

public class VentanaEntrenador extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaEntrenador(Club club, Entrenador entrenador) {
		super(club, "Club Deportivo Seneca - Entrenador " + entrenador.getLogin(), entrenador.getLogin());
		agregarSeccion("Competencias", new PanelCompetencias(club, entrenador));
		agregarSeccion("Graficas", new PanelGraficas(club, entrenador));
	}
}