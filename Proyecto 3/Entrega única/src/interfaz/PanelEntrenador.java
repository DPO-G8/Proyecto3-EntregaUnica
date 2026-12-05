package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.deportes.Asistencia;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Equipo;
import logica.deportes.Estadistica;
import logica.deportes.InscripcionEquipo;
import logica.deportes.Instalacion;
import logica.deportes.PartidoCompetencia;
import logica.deportes.SesionEntrenamiento;
import logica.usuarios.Entrenador;

public class PanelEntrenador extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String CREAR_SESION = "CrearSesion";
	private static final String ASISTENCIA = "Asistencia";

	private static final String[] TIPOS_SESION = { "Tecnica", "Fisica", "Tactica", "Partido de practica" };
	private static final String[] ESTADOS = { Asistencia.ASISTIO, Asistencia.FALTO, Asistencia.LLEGO_TARDE };
	private static final String[] NOTAS = { "Sin nota", "1", "2", "3", "4", "5" };

	private Club club;
	private Entrenador entrenador;
	private List<Equipo> equipos;
	private List<SesionEntrenamiento> sesiones;

	private TablaPanel tablaEquipos;
	private TablaPanel tablaPlantilla;
	private TablaPanel tablaSesiones;
	private TablaPanel tablaEstadisticas;

	public PanelEntrenador(Club club, Entrenador entrenador) {
		this.club = club;
		this.entrenador = entrenador;
		this.equipos = new ArrayList<Equipo>();
		this.sesiones = new ArrayList<SesionEntrenamiento>();

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Entrenamiento");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		norte.add(crearBoton("Actualizar", ACTUALIZAR), BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(3, 1, 10, 10));

		tablaEquipos = new TablaPanel(new String[] { "Equipo", "Deporte", "Categoria", "Jugadores" });
		tablaPlantilla = new TablaPanel(new String[] { "Jugador", "Posicion", "Camiseta" });
		tablaEquipos.alSeleccionar(e -> {
			if (!e.getValueIsAdjusting()) {
				mostrarEquipo();
			}
		});
		JPanel equiposYPlantilla = new JPanel(new GridLayout(1, 2, 10, 0));
		equiposYPlantilla.add(tablaEquipos);
		equiposYPlantilla.add(tablaPlantilla);
		centro.add(crearBloque("Mis equipos (selecciona uno para ver su plantilla y estadisticas)", equiposYPlantilla,
				crearBoton("Crear sesion", CREAR_SESION)));

		tablaSesiones = new TablaPanel(
				new String[] { "Fecha", "Hora", "Duracion", "Tipo", "Equipo", "Instalacion", "Asistencias" });
		centro.add(crearBloque("Mis sesiones de entrenamiento", tablaSesiones,
				crearBoton("Registrar asistencia", ASISTENCIA)));

		tablaEstadisticas = new TablaPanel(new String[] { "Jugador", "Fecha", "Rival", "Principal", "Detalle" });
		tablaEstadisticas.anchoColumna(4, 260);
		centro.add(crearBloque("Estadisticas del equipo seleccionado", tablaEstadisticas));

		add(centro, BorderLayout.CENTER);

		cargarDatos();
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	private JPanel crearBloque(String titulo, JComponent contenido, JButton... botones) {
		JPanel bloque = new JPanel(new BorderLayout(5, 5));
		bloque.add(new JLabel(titulo), BorderLayout.NORTH);
		bloque.add(contenido, BorderLayout.CENTER);
		if (botones.length > 0) {
			JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
			for (JButton b : botones) {
				sur.add(b);
			}
			bloque.add(sur, BorderLayout.SOUTH);
		}
		return bloque;
	}

	private void cargarDatos() {
		Equipo seleccionado = equipoSeleccionado();
		equipos = new ArrayList<Equipo>(entrenador.getEquipos());
		List<Object[]> filasEquipos = new ArrayList<Object[]>();
		for (Equipo e : equipos) {
			filasEquipos.add(new Object[] { e.getNombre(), e.getDeporte().getNombre(), e.getCategoria(),
					e.getPlantilla().size() + "/" + e.getCupoMaximo() });
		}
		tablaEquipos.setDatos(filasEquipos);
		tablaPlantilla.setDatos(new ArrayList<Object[]>());
		tablaEstadisticas.setDatos(new ArrayList<Object[]>());

		sesiones = club.getGestorEntrenamientos().sesionesDe(entrenador);
		List<Object[]> filasSesiones = new ArrayList<Object[]>();
		for (SesionEntrenamiento s : sesiones) {
			filasSesiones.add(new Object[] { s.getFecha().toString(), s.getHora().toString(), s.getDuracion() + " min",
					s.getTipo(), s.getEquipo() == null ? "-" : s.getEquipo().getNombre(), s.getInstalacion().getNombre(),
					s.getAsistencias().size() });
		}
		tablaSesiones.setDatos(filasSesiones);

		int fila = equipos.indexOf(seleccionado);
		if (fila >= 0) {
			tablaEquipos.seleccionarFila(fila);
		}
	}

	private void mostrarEquipo() {
		Equipo equipo = equipoSeleccionado();
		List<Object[]> filasPlantilla = new ArrayList<Object[]>();
		List<Object[]> filasEstadisticas = new ArrayList<Object[]>();
		if (equipo != null) {
			for (InscripcionEquipo i : equipo.getPlantilla()) {
				filasPlantilla.add(new Object[] { i.getSocio().getLogin(), i.getPosicion(), i.getNumeroCamiseta() });
			}
			try {
				String nombreEstadistica = equipo.getDeporte().getNombreEstadistica();
				for (Estadistica e : club.getGestorCompetencias().estadisticasDeEquipo(entrenador, equipo.getNombre())) {
					String rival = e.getPartido() instanceof PartidoCompetencia
							? ((PartidoCompetencia) e.getPartido()).getInstitucionRival()
							: "-";
					filasEstadisticas.add(new Object[] { e.getSocio().getLogin(), e.getPartido().getFecha().toString(),
							rival, nombreEstadistica + " " + e.valorPrincipal(), e.detalle() });
				}
			} catch (Exception ex) {
				Mensajes.error(this, ex);
			}
		}
		tablaPlantilla.setDatos(filasPlantilla);
		tablaEstadisticas.setDatos(filasEstadisticas);
	}

	private Equipo equipoSeleccionado() {
		int fila = tablaEquipos.filaSeleccionada();
		return fila < 0 ? null : equipos.get(fila);
	}

	private void crearSesion() {
		Equipo equipo = equipoSeleccionado();
		if (equipo == null) {
			Mensajes.error(this, new Exception("Selecciona un equipo de la tabla de mis equipos"));
			return;
		}
		if (equipo.getPlantilla().isEmpty()) {
			Mensajes.error(this, new Exception("El equipo " + equipo.getNombre() + " no tiene jugadores"));
			return;
		}
		Formulario f = new Formulario(this, "Crear sesion para " + equipo.getNombre());
		f.agregarTexto("Fecha (AAAA-MM-DD)");
		f.agregarTexto("Hora (HH:mm)");
		f.agregarNumero("Duracion (minutos)");
		f.agregarOpciones("Tipo", TIPOS_SESION);
		f.agregarOpciones("Instalacion", instalaciones());
		if (!f.mostrar()) {
			return;
		}
		try {
			int idInstalacion = Integer.parseInt(f.valor(4).split(" - ")[0]);
			club.getGestorEntrenamientos().crearSesion(entrenador, leerFecha(f.valor(0)), leerHora(f.valor(1)),
					f.entero(2), f.valor(3), idInstalacion, equipo.getNombre());
			Mensajes.info(this, "Sesion creada para " + equipo.getNombre());
			cargarDatos();
		} catch (NumberFormatException ex) {
			Mensajes.error(this, new Exception("Selecciona una instalacion"));
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private String[] instalaciones() {
		List<String> opciones = new ArrayList<String>();
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			for (Instalacion i : d.getInstalaciones()) {
				opciones.add(i.getId() + " - " + i.getNombre());
			}
		}
		return opciones.toArray(new String[0]);
	}

	private void registrarAsistencia() {
		int fila = tablaSesiones.filaSeleccionada();
		if (fila < 0) {
			Mensajes.error(this, new Exception("Selecciona una sesion de la tabla de sesiones"));
			return;
		}
		SesionEntrenamiento sesion = sesiones.get(fila);
		if (sesion.getEquipo() == null) {
			Mensajes.error(this, new Exception("La sesion no tiene un equipo asignado"));
			return;
		}
		List<String> jugadores = new ArrayList<String>();
		for (InscripcionEquipo i : sesion.getEquipo().getPlantilla()) {
			jugadores.add(i.getSocio().getLogin());
		}
		if (jugadores.isEmpty()) {
			Mensajes.error(this, new Exception("El equipo " + sesion.getEquipo().getNombre() + " no tiene jugadores"));
			return;
		}
		Formulario f = new Formulario(this, "Asistencia - " + sesion.getEquipo().getNombre() + " " + sesion.getFecha());
		f.agregarOpciones("Jugador", jugadores.toArray(new String[0]));
		f.agregarOpciones("Estado", ESTADOS);
		f.agregarOpciones("Nota", NOTAS);
		f.agregarTexto("Comentario");
		if (!f.mostrar()) {
			return;
		}
		try {
			int nota = NOTAS[0].equals(f.valor(2)) ? 0 : Integer.parseInt(f.valor(2));
			club.getGestorEntrenamientos().registrarAsistencia(entrenador, sesion, f.valor(0), f.valor(1), nota,
					f.valor(3));
			Mensajes.info(this, "Asistencia registrada para " + f.valor(0));
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private LocalDate leerFecha(String texto) throws Exception {
		try {
			return LocalDate.parse(texto);
		} catch (DateTimeParseException e) {
			throw new Exception("La fecha debe tener el formato AAAA-MM-DD");
		}
	}

	private LocalTime leerHora(String texto) throws Exception {
		try {
			return LocalTime.parse(texto);
		} catch (DateTimeParseException e) {
			throw new Exception("La hora debe tener el formato HH:mm");
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (ACTUALIZAR.equals(comando)) {
			cargarDatos();
		} else if (CREAR_SESION.equals(comando)) {
			crearSesion();
		} else if (ASISTENCIA.equals(comando)) {
			registrarAsistencia();
		}
	}
}
