package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.Texto;
import logica.deportes.Competencia;
import logica.deportes.Equipo;
import logica.deportes.Estadistica;
import logica.deportes.EstadisticaBaloncesto;
import logica.deportes.EstadisticaFutbol;
import logica.deportes.EstadisticaVoleibol;
import logica.deportes.InscripcionCompetencia;
import logica.deportes.Partido;
import logica.deportes.PartidoCompetencia;
import logica.deportes.PartidoPractica;
import logica.usuarios.Entrenador;
import logica.usuarios.Socio;
import logica.usuarios.Usuario;

public class PanelCompetencias extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String INSCRIBIR = "Inscribir";
	private static final String PROGRAMAR = "Programar";
	private static final String CONVOCAR = "Convocar";
	private static final String RESULTADO = "Resultado";
	private static final String ESTADISTICA = "Estadistica";
	private static final String PRACTICA = "Practica";

	private Club club;
	private Entrenador entrenador;

	private TablaPanel tablaCompetencias;
	private TablaPanel tablaPartidos;
	private TablaPanel tablaPracticas;
	private List<Competencia> competencias;
	private List<PartidoCompetencia> partidos;
	private List<PartidoPractica> practicas;

	public PanelCompetencias(Club club, Entrenador entrenador) {
		this.club = club;
		this.entrenador = entrenador;
		this.competencias = new ArrayList<Competencia>();
		this.partidos = new ArrayList<PartidoCompetencia>();
		this.practicas = new ArrayList<PartidoPractica>();

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Competencias y partidos");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		norte.add(crearBoton("Actualizar", ACTUALIZAR), BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(3, 1, 10, 10));

		tablaCompetencias = new TablaPanel(new String[] { "Competencia", "Deporte", "Categoria", "Mis equipos inscritos" });
		centro.add(crearBloque("Competencias", tablaCompetencias, crearBoton("Inscribir equipo", INSCRIBIR),
				crearBoton("Programar partido", PROGRAMAR)));

		tablaPartidos = new TablaPanel(new String[] { "Fecha", "Competencia", "Equipo", "Rival", "Fase", "Marcador" });
		centro.add(crearBloque("Partidos de mis equipos", tablaPartidos, crearBoton("Convocar alineacion", CONVOCAR),
				crearBoton("Registrar resultado", RESULTADO), crearBoton("Agregar estadistica", ESTADISTICA)));

		tablaPracticas = new TablaPanel(new String[] { "Fecha", "Disciplina", "Modalidad", "Lado A", "Lado B" });
		centro.add(crearBloque("Partidos de practica donde soy rival", tablaPracticas,
				crearBoton("Registrar resultado de practica", PRACTICA)));

		add(centro, BorderLayout.CENTER);

		cargarDatos();
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	private JPanel crearBloque(String titulo, TablaPanel tabla, JButton... botones) {
		JPanel bloque = new JPanel(new BorderLayout(5, 5));
		bloque.add(new JLabel(titulo), BorderLayout.NORTH);
		bloque.add(tabla, BorderLayout.CENTER);
		JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
		for (JButton b : botones) {
			sur.add(b);
		}
		bloque.add(sur, BorderLayout.SOUTH);
		return bloque;
	}

	private void cargarDatos() {
		competencias.clear();
		List<Object[]> filas = new ArrayList<Object[]>();
		for (Competencia c : club.getGestorCompetencias().getCompetencias()) {
			competencias.add(c);
			filas.add(new Object[] { c.getNombre(), c.getDeporte().getNombre(), c.getCategoriaHabilitada(),
					nombres(equiposInscritos(c)) });
		}
		tablaCompetencias.setDatos(filas);

		partidos.clear();
		practicas.clear();
		List<Object[]> filasPartidos = new ArrayList<Object[]>();
		List<Object[]> filasPracticas = new ArrayList<Object[]>();
		for (Partido p : club.getGestorCompetencias().getPartidos()) {
			if (p instanceof PartidoCompetencia) {
				PartidoCompetencia pc = (PartidoCompetencia) p;
				if (entrenador.dirige(pc.getEquipo())) {
					partidos.add(pc);
					filasPartidos.add(new Object[] { pc.getFecha().toString(), pc.getCompetencia().getNombre(),
							pc.getEquipo().getNombre(), pc.getInstitucionRival(), pc.getFase(),
							pc.tieneMarcador() ? pc.getMarcador() : "pendiente" });
				}
			} else if (p instanceof PartidoPractica) {
				PartidoPractica pp = (PartidoPractica) p;
				if (!pp.tieneMarcador() && pp.getRival() == entrenador) {
					practicas.add(pp);
					String ladoB = logins(pp.getLadoB());
					filasPracticas.add(new Object[] { pp.getFecha().toString(), pp.getDisciplina().getNombre(),
							pp.getModalidad(), logins(pp.getLadoA()), ladoB.isEmpty() ? "yo" : ladoB + " y yo" });
				}
			}
		}
		tablaPartidos.setDatos(filasPartidos);
		tablaPracticas.setDatos(filasPracticas);
	}

	private List<Equipo> equiposInscritos(Competencia c) {
		List<Equipo> lista = new ArrayList<Equipo>();
		for (InscripcionCompetencia i : c.getInscripciones()) {
			if (entrenador.dirige(i.getEquipo())) {
				lista.add(i.getEquipo());
			}
		}
		return lista;
	}

	private String nombres(List<Equipo> equipos) {
		StringBuilder texto = new StringBuilder();
		for (Equipo e : equipos) {
			if (texto.length() > 0) {
				texto.append(", ");
			}
			texto.append(e.getNombre());
		}
		return texto.toString();
	}

	private String logins(List<Socio> socios) {
		StringBuilder texto = new StringBuilder();
		for (Socio s : socios) {
			if (texto.length() > 0) {
				texto.append(", ");
			}
			texto.append(s.getLogin());
		}
		return texto.toString();
	}

	private String[] arreglo(List<Equipo> equipos) {
		String[] nombres = new String[equipos.size()];
		for (int i = 0; i < nombres.length; i++) {
			nombres[i] = equipos.get(i).getNombre();
		}
		return nombres;
	}

	private List<String> lista(String texto) {
		List<String> logins = new ArrayList<String>();
		for (String login : texto.split(",")) {
			if (!login.trim().isEmpty()) {
				logins.add(login.trim());
			}
		}
		return logins;
	}

	private LocalDate leerFecha(String texto) throws Exception {
		try {
			return LocalDate.parse(texto);
		} catch (DateTimeParseException e) {
			throw new Exception("La fecha debe tener el formato AAAA-MM-DD");
		}
	}

	private Competencia competenciaSeleccionada() {
		int fila = tablaCompetencias.filaSeleccionada();
		if (fila < 0) {
			Mensajes.error(this, new Exception("Selecciona una competencia de la tabla"));
			return null;
		}
		return competencias.get(fila);
	}

	private PartidoCompetencia partidoSeleccionado() {
		int fila = tablaPartidos.filaSeleccionada();
		if (fila < 0) {
			Mensajes.error(this, new Exception("Selecciona un partido de la tabla de partidos de mis equipos"));
			return null;
		}
		return partidos.get(fila);
	}

	private void inscribir() {
		Competencia c = competenciaSeleccionada();
		if (c == null) {
			return;
		}
		List<Equipo> posibles = new ArrayList<Equipo>();
		for (Equipo e : entrenador.getEquipos()) {
			if (Texto.iguales(e.getDeporte().getNombre(), c.getDeporte().getNombre())) {
				posibles.add(e);
			}
		}
		if (posibles.isEmpty()) {
			Mensajes.error(this, new Exception("No diriges ningun equipo de " + c.getDeporte().getNombre()));
			return;
		}
		Formulario f = new Formulario(this, "Inscribir equipo en " + c.getNombre());
		f.agregarOpciones("Equipo", arreglo(posibles));
		f.agregarTexto("Logins de la nomina (separados por coma)");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorCompetencias().inscribirEquipo(entrenador, f.valor(0), c.getNombre(), lista(f.valor(1)));
			Mensajes.info(this, "Equipo inscrito en " + c.getNombre());
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void programar() {
		Competencia c = competenciaSeleccionada();
		if (c == null) {
			return;
		}
		List<Equipo> inscritos = equiposInscritos(c);
		if (inscritos.isEmpty()) {
			Mensajes.error(this, new Exception("Ninguno de tus equipos esta inscrito en " + c.getNombre()));
			return;
		}
		Formulario f = new Formulario(this, "Programar partido en " + c.getNombre());
		f.agregarOpciones("Equipo", arreglo(inscritos));
		f.agregarTexto("Fecha (AAAA-MM-DD)");
		f.agregarTexto("Institucion rival");
		f.agregarTexto("Escenario");
		f.agregarTexto("Fase");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorCompetencias().programarPartido(entrenador, f.valor(0), c.getNombre(), leerFecha(f.valor(1)),
					f.valor(2), f.valor(3), f.valor(4));
			Mensajes.info(this, "Partido programado");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void convocar() {
		PartidoCompetencia p = partidoSeleccionado();
		if (p == null) {
			return;
		}
		Formulario f = new Formulario(this, "Convocar alineacion");
		f.agregarTexto("Logins de los jugadores (separados por coma)");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorCompetencias().convocar(entrenador, p, lista(f.valor(0)));
			Mensajes.info(this, "Alineacion registrada");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void registrarResultado() {
		PartidoCompetencia p = partidoSeleccionado();
		if (p == null) {
			return;
		}
		Formulario f = new Formulario(this, "Registrar resultado");
		f.agregarNumero("Marcador a favor");
		f.agregarNumero("Marcador en contra");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorCompetencias().registrarResultado(entrenador, p, f.entero(0), f.entero(1));
			Mensajes.info(this, "Resultado registrado");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void agregarEstadistica() {
		PartidoCompetencia p = partidoSeleccionado();
		if (p == null) {
			return;
		}
		String deporte = p.getEquipo().getDeporte().getNombre();
		Formulario f = new Formulario(this, "Agregar estadistica (" + deporte + ")");
		f.agregarTexto("Login del jugador");
		if (Texto.iguales(deporte, "Futbol")) {
			f.agregarNumero("Goles");
			f.agregarNumero("Asistencias");
			f.agregarNumero("Tarjetas amarillas");
			f.agregarNumero("Tarjetas rojas");
		} else if (Texto.iguales(deporte, "Baloncesto")) {
			f.agregarNumero("Puntos");
			f.agregarNumero("Rebotes");
		} else if (Texto.iguales(deporte, "Voleibol")) {
			f.agregarNumero("Puntos");
			f.agregarNumero("Aces");
			f.agregarNumero("Bloqueos");
		} else {
			Mensajes.error(this, new Exception("No hay estadisticas definidas para " + deporte));
			return;
		}
		if (!f.mostrar()) {
			return;
		}
		try {
			Usuario u = club.getGestorUsuarios().getUsuarios().get(f.valor(0));
			if (!(u instanceof Socio)) {
				throw new Exception("No existe un socio con login '" + f.valor(0) + "'");
			}
			Socio socio = (Socio) u;
			Estadistica e;
			if (Texto.iguales(deporte, "Futbol")) {
				e = new EstadisticaFutbol(socio, p, f.entero(1), f.entero(2), f.entero(3), f.entero(4));
			} else if (Texto.iguales(deporte, "Baloncesto")) {
				e = new EstadisticaBaloncesto(socio, p, f.entero(1), f.entero(2));
			} else {
				e = new EstadisticaVoleibol(socio, p, f.entero(1), f.entero(2), f.entero(3));
			}
			club.getGestorCompetencias().registrarEstadistica(entrenador, p, e);
			Mensajes.info(this, "Estadistica registrada");
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void registrarPractica() {
		int fila = tablaPracticas.filaSeleccionada();
		if (fila < 0) {
			Mensajes.error(this, new Exception("Selecciona un partido de practica de la tabla"));
			return;
		}
		PartidoPractica p = practicas.get(fila);
		Formulario f = new Formulario(this, "Resultado de practica");
		f.agregarNumero("Marcador lado A (" + logins(p.getLadoA()) + ")");
		f.agregarNumero("Marcador lado B (rival: yo)");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorCompetencias().registrarResultadoPractica(entrenador, p, f.entero(0), f.entero(1));
			Mensajes.info(this, "Resultado registrado y ranking actualizado");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (ACTUALIZAR.equals(comando)) {
			cargarDatos();
		} else if (INSCRIBIR.equals(comando)) {
			inscribir();
		} else if (PROGRAMAR.equals(comando)) {
			programar();
		} else if (CONVOCAR.equals(comando)) {
			convocar();
		} else if (RESULTADO.equals(comando)) {
			registrarResultado();
		} else if (ESTADISTICA.equals(comando)) {
			agregarEstadistica();
		} else if (PRACTICA.equals(comando)) {
			registrarPractica();
		}
	}
}