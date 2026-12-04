package interfaz;

import controlador.Club;
import logica.usuarios.Socio;

public class VentanaSocio extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaSocio(Club club, Socio socio) {
		super(club, "Club Deportivo Seneca - Socio " + socio.getLogin(), socio.getLogin());
		agregarSeccion("Mi perfil", new PanelPerfil(club, socio));
		agregarSeccion("Reservas", new PanelReservas(club, socio));
		agregarSeccion("Equipos y academias", new PanelEquiposAcademias(club, socio));
		agregarSeccion("Partidos de practica", new PanelPartidosPractica(club, socio));
		agregarSeccion("Tienda", new PanelTienda(club, socio));
		agregarSeccion("Mi desempeno", new PanelDesempeno(club, socio));
		agregarSeccion("Torneos", new PanelTorneos(club, socio));
	}
}