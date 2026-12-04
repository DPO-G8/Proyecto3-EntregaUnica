package interfaz;

import controlador.Club;
import logica.usuarios.Socio;

public class VentanaSocio extends VentanaBase {
	private static final long serialVersionUID = 1L;

	public VentanaSocio(Club club, Socio socio) {
		super(club, "Club Deportivo Seneca - Socio " + socio.getLogin(), socio.getLogin());
		agregarSeccion("Tienda", new PanelTienda(club, socio));
		agregarSeccion("Torneos", new PanelTorneos(club, socio));
	}
}