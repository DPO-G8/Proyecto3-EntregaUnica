package interfaz;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import controlador.Club;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Instalacion;
import logica.deportes.Partido;
import logica.deportes.PartidoCompetencia;
import logica.deportes.PartidoInterno;
import logica.deportes.PartidoPractica;
import logica.deportes.Reserva;
import logica.deportes.SesionEntrenamiento;

public class PanelHistoriales extends JPanel{
	private static final long serialVersionUID = 1L;
	
	private Club club;
	private JLabel etiquetaTitulo;
	private JButton botonActualizar;
	private JTabbedPane pestanas;
	private TablaPanel tablaReservas;
	private TablaPanel tablaPartidos;
	private TablaPanel tablaSesiones;
	
	public PanelHistoriales(Club club) {
		this.club = club;
		setLayout(new BorderLayout(10,10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		// NORTH
		JPanel norte = new JPanel(new BorderLayout());
		etiquetaTitulo = new JLabel("Historiales");
		botonActualizar = new JButton("Actualizar");
		botonActualizar.addActionListener(e -> cargarDatos());
		norte.add(etiquetaTitulo, BorderLayout.WEST);
		norte.add(botonActualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		// CENTER
		tablaReservas = new TablaPanel(new String[] { "Fecha", "Hora inicio", "Hora fin", "Instalacion", "Socio","Modalidad", "Jugadores" });
		tablaPartidos = new TablaPanel(new String[] { "Fecha", "Tipo", "Detalle", "Marcador" });
		tablaPartidos.anchoColumna(2, 350);
		tablaSesiones = new TablaPanel(new String[] { "Fecha", "Hora", "Duracion (min)", "Tipo", "Entrenador", "Equipo","Instalacion", "Asistencias" });
		pestanas = new JTabbedPane();
		pestanas.addTab("Reservas", tablaReservas);
		pestanas.addTab("Partidos", tablaPartidos);
		pestanas.addTab("Sesiones", tablaSesiones);
		add(pestanas, BorderLayout.CENTER);

		cargarDatos();
		}
	private void cargarDatos() {
		cargarReservas();
		cargarPartidos();
		cargarSesiones();
	}
	private void cargarReservas() {
		List<Object[]> filas = new ArrayList<Object[]>();
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			for (Instalacion i : d.getInstalaciones()) {
				for (Reserva r : i.getReservas()) {
					filas.add(new Object[] { r.getFecha(), r.getHoraInicio(), r.getHoraFin(), i.getNombre(),r.getSocio().getLogin(), r.getModalidad(), r.getCantidadJugadores() });
				}
			}
		}
		tablaReservas.setDatos(filas);
	}

	private void cargarPartidos() {
		List<Object[]> filas = new ArrayList<Object[]>();
		for (Partido p : club.getGestorCompetencias().getPartidos()) {
			String tipo;
			String detalle;
			if (p instanceof PartidoCompetencia) {
				PartidoCompetencia pc = (PartidoCompetencia) p;
				tipo = "Competencia";
				detalle = pc.getEquipo().getNombre() + " vs " + pc.getInstitucionRival() + " ("+ pc.getCompetencia().getNombre() + ", " + pc.getEscenario() + ")";
			} else if (p instanceof PartidoInterno) {
				PartidoInterno pi = (PartidoInterno) p;
				tipo = "Interno";
				detalle = pi.getLocal().getNombre() + " vs " + pi.getVisitante().getNombre();
			} else {
				PartidoPractica pp = (PartidoPractica) p;
				tipo = "Practica";
				detalle = pp.getDisciplina().getNombre() + " " + pp.getModalidad() + ", " + pp.getJugadores().size()+ " jugadores";
			}
			String marcador;
			if (p.tieneMarcador()) {
				marcador = p.getMarcador();
			} else {
				marcador = "sin resultado";
			}
			filas.add(new Object[] { p.getFecha(), tipo, detalle, marcador });
		}
		tablaPartidos.setDatos(filas);
	}

	private void cargarSesiones() {
		List<Object[]> filas = new ArrayList<Object[]>();
		for (SesionEntrenamiento s : club.getGestorEntrenamientos().getSesiones()) {
			String equipo;
			if (s.getEquipo() != null) {
				equipo = s.getEquipo().getNombre();
			} else {
				equipo = "sin equipo";
			}
			String instalacion;
			if (s.getInstalacion() != null) {
				instalacion = s.getInstalacion().getNombre();
			} else {
				instalacion = "sin instalacion";
			}
			filas.add(new Object[] { s.getFecha(), s.getHora(), s.getDuracion(), s.getTipo(),s.getEntrenador().getLogin(), equipo, instalacion, s.getAsistencias().size() });
		}
		tablaSesiones.setDatos(filas);
	}

}
