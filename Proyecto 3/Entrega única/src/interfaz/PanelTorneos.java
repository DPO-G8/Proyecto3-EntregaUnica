package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import controlador.Club;
import controlador.GestorTorneos;
import logica.deportes.DeporteConjunto;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Equipo;
import logica.torneos.Encuentro;
import logica.torneos.InscripcionTorneo;
import logica.torneos.PersonaExterna;
import logica.torneos.Torneo;
import logica.torneos.TorneoIndividual;
import logica.usuarios.Administrador;
import logica.usuarios.Empleado;
import logica.usuarios.Entrenador;
import logica.usuarios.Socio;
import logica.usuarios.Usuario;

public class PanelTorneos extends JPanel implements ActionListener, ListSelectionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String CREAR = "Crear torneo";
	private static final String INSCRIBIR_EXTERNO = "Inscribir externo";
	private static final String RETIRAR_EXTERNO = "Retirar externo";
	private static final String INICIAR = "Iniciar";
	private static final String REGISTRAR_RESULTADO = "Registrar resultado";
	private static final String FINALIZAR = "Finalizar";
	private static final String INSCRIBIRME = "Inscribirme";
	private static final String SALIRME = "Salirme";
	private static final String INSCRIBIR_EQUIPO = "Inscribir equipo";
	private static final String RETIRAR_EQUIPO = "Retirar equipo";

	private Club club;
	private Usuario usuario;

	private JLabel etiquetaTitulo;
	private JButton botonActualizar;
	private TablaPanel tablaTorneos;
	private JTabbedPane pestanas;
	private DefaultListModel<String> modeloParticipantes;
	private DefaultListModel<String> modeloEncuentros;
	private DefaultListModel<String> modeloClasificacion;
	private JPanel panelBotones;

	public PanelTorneos(Club club, Usuario usuario) {
		this.club = club;
		this.usuario = usuario;

		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		etiquetaTitulo = new JLabel("Torneos");
		botonActualizar = crearBoton(ACTUALIZAR);
		norte.add(etiquetaTitulo, BorderLayout.WEST);
		norte.add(botonActualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));
		
        tablaTorneos = new TablaPanel(new String[] { "Id", "Torneo", "Tipo", "Estado", "Fecha", "Cupos libres" });
        tablaTorneos.anchoColumna(0, 40);
		tablaTorneos.anchoColumna(1, 200);
		tablaTorneos.anchoColumna(3, 160);
		tablaTorneos.alSeleccionar(this);
		centro.add(tablaTorneos);

		modeloParticipantes = new DefaultListModel<String>();
		modeloEncuentros = new DefaultListModel<String>();
		modeloClasificacion = new DefaultListModel<String>();
		pestanas = new JTabbedPane();
		pestanas.addTab("Participantes", new JScrollPane(new JList<String>(modeloParticipantes)));
		pestanas.addTab("Encuentros", new JScrollPane(new JList<String>(modeloEncuentros)));
		pestanas.addTab("Clasificacion", new JScrollPane(new JList<String>(modeloClasificacion)));
		centro.add(pestanas);
		add(centro, BorderLayout.CENTER);

		panelBotones = new JPanel(new GridLayout(0, 2, 8, 8));
		agregarBotonesSegunRol();
		add(panelBotones, BorderLayout.SOUTH);

		cargarTorneos();
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(texto);
		boton.addActionListener(this);
		return boton;
	}

	private void agregarBotonesSegunRol() {
		if (usuario instanceof Administrador) {
			panelBotones.add(crearBoton(CREAR));
			panelBotones.add(crearBoton(INSCRIBIR_EXTERNO));
			panelBotones.add(crearBoton(RETIRAR_EXTERNO));
			panelBotones.add(crearBoton(INICIAR));
			panelBotones.add(crearBoton(REGISTRAR_RESULTADO));
			panelBotones.add(crearBoton(FINALIZAR));
			return;
		}
		if (usuario instanceof Socio || usuario instanceof Empleado) {
			panelBotones.add(crearBoton(INSCRIBIRME));
			panelBotones.add(crearBoton(SALIRME));
		}
		if (usuario instanceof Entrenador) {
			panelBotones.add(crearBoton(INSCRIBIR_EQUIPO));
			panelBotones.add(crearBoton(RETIRAR_EQUIPO));
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			if (ACTUALIZAR.equals(comando)) {
				cargarTorneos();
			} else if (CREAR.equals(comando)) {
				crearTorneo();
			} else if (INSCRIBIR_EXTERNO.equals(comando)) {
				inscribirExterno();
			} else if (RETIRAR_EXTERNO.equals(comando)) {
				retirarExterno();
			} else if (INICIAR.equals(comando)) {
				iniciarTorneo();
			} else if (REGISTRAR_RESULTADO.equals(comando)) {
				registrarResultado();
			} else if (FINALIZAR.equals(comando)) {
				finalizarTorneo();
			} else if (INSCRIBIRME.equals(comando)) {
				inscribirme();
			} else if (SALIRME.equals(comando)) {
				salirme();
			} else if (INSCRIBIR_EQUIPO.equals(comando)) {
				inscribirEquipo();
			} else if (RETIRAR_EQUIPO.equals(comando)) {
				retirarEquipo();
			}
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (e.getValueIsAdjusting()) {
			return;
		}
		Torneo elegido = torneoElegido();
		if (elegido == null) {
			limpiarDetalle();
		} else {
			mostrarDetalle(elegido);
		}
	}

	private void cargarTorneos() {
		List<Object[]> filas = new ArrayList<Object[]>();
		for (Torneo t : club.getGestorTorneos().listar()) {
			filas.add(new Object[] { t.getId(), t.getNombre(), t.getTipo(), t.getEstadoTexto(), t.getFecha(),
					t.cuposLibres() });
		}
		tablaTorneos.setDatos(filas);
		limpiarDetalle();
	}

	private Torneo torneoElegido() {
		Object id = tablaTorneos.valorSeleccionado(0);
		if (id == null) {
			return null;
		}
		try {
			return club.getGestorTorneos().buscarTorneo((Integer) id);
		} catch (Exception e) {
			return null;
		}
	}

	private Torneo exigirTorneo() throws Exception {
		Torneo t = torneoElegido();
		if (t == null) {
			throw new Exception("Elija un torneo en la tabla");
		}
		return t;
	}

	private void limpiarDetalle() {
		modeloParticipantes.clear();
		modeloEncuentros.clear();
		modeloClasificacion.clear();
	}

	private void mostrarDetalle(Torneo t) {
		limpiarDetalle();
		modeloParticipantes.addElement("Cupos: " + t.cuposOcupados() + "/" + t.getCuposTotales() + " (libres "
				+ t.cuposLibres() + ")");
		if (t.esCompetitivo()) {
			modeloParticipantes.addElement("Tarifa: " + dinero(t.getTarifa()) + " | Recaudado: "
					+ dinero(t.totalRecaudado()));
		}
		for (InscripcionTorneo i : t.getParticipantes()) {
			modeloParticipantes.addElement(i.getNombre() + (i.isPreferencial() ? " [cupo preferencial]" : "")
					+ (i.esEmpleado() ? " [empleado]" : ""));
		}
		for (Encuentro p : t.getEncuentrosJugados()) {
			modeloEncuentros.addElement(textoEncuentro(p));
		}
		for (Encuentro p : t.getEncuentrosPendientes()) {
			modeloEncuentros.addElement(textoEncuentro(p));
		}
		if (Torneo.ABIERTO.equals(t.getEstado())) {
			return;
		}
		boolean finalizado = Torneo.FINALIZADO.equals(t.getEstado());
		List<InscripcionTorneo> tabla = finalizado ? t.getClasificacion() : t.getPosiciones();
		int puesto = 0;
		for (InscripcionTorneo i : tabla) {
			String linea = (puesto + 1) + ". " + i.getNombre() + "  " + i.getPuntos() + " pts";
			if (finalizado && t.esCompetitivo() && i.getPremio() > 0) {
				linea += "  premio " + dinero(i.getPremio());
			}
			if (finalizado && !t.esCompetitivo() && puesto < GestorTorneos.PREMIO_BONO.length) {
				linea += "  bono " + (int) Math.round(GestorTorneos.PREMIO_BONO[puesto] * 100) + "%";
			}
			modeloClasificacion.addElement(linea);
			puesto++;
		}
	}

	private void refrescar(Torneo t) {
		cargarTorneos();
		mostrarDetalle(t);
	}

	private void crearTorneo() throws Exception {
		Formulario clase = new Formulario(this, "Crear torneo");
		clase.agregarOpciones("Clase de torneo", new String[] { "Deporte de conjunto", "Disciplina individual" });
		if (!clase.mostrar()) {
			return;
		}
		boolean conjunto = clase.valor(0).startsWith("Deporte");
		Formulario f = new Formulario(this, "Datos del torneo");
		if (conjunto) {
			f.agregarOpciones("Deporte", nombresDeportes());
			f.agregarOpciones("Categoria", GestorTorneos.CATEGORIAS);
		} else {
			f.agregarOpciones("Disciplina", nombresDisciplinas());
			f.agregarOpciones("Nivel", GestorTorneos.NIVELES);
			f.agregarOpciones("Modalidad", new String[] { Torneo.SENCILLOS, Torneo.DOBLES });
		}
		f.agregarNumero("Cupos");
		f.agregarOpciones("Tipo", new String[] { Torneo.RECREATIVO, Torneo.COMPETITIVO });
		f.agregarNumero("Tarifa (si es competitivo)");
		f.agregarTexto("Fecha (AAAA-MM-DD)");
		if (!f.mostrar()) {
			return;
		}
		int base = conjunto ? 2 : 3;
		int cupos = f.entero(base);
		String tipo = f.valor(base + 1);
		double tarifa = Torneo.COMPETITIVO.equals(tipo) ? f.decimal(base + 2) : 0;
		LocalDate fecha = leerFecha(f.valor(base + 3));
		String modalidad = conjunto ? null : f.valor(2);
		Torneo t = club.getGestorTorneos().crearTorneo(usuario, f.valor(0), f.valor(1), cupos, tipo, modalidad, fecha,
				tarifa);
		cargarTorneos();
		Mensajes.info(this, "Torneo creado: " + t.getNombre() + "\nCupos: " + t.getCuposTotales() + " ("
				+ t.getCuposPreferenciales() + " preferenciales y " + t.getCuposRegulares() + " regulares)");
	}

	private void inscribirExterno() throws Exception {
		Torneo t = exigirTorneo();
		Formulario f = new Formulario(this, "Inscribir estudiante o persona externa");
		f.agregarTexto("Nombre");
		f.agregarTexto("Documento");
		f.agregarOpciones("Tipo", new String[] { PersonaExterna.ESTUDIANTE, PersonaExterna.EXTERNO });
		f.agregarTexto("Codigo estudiantil (solo estudiantes)");
		if (!f.mostrar()) {
			return;
		}
		String tipo = f.valor(2);
		String codigo = PersonaExterna.ESTUDIANTE.equals(tipo) ? f.valor(3) : null;
		club.getGestorTorneos().inscribirExterno(usuario, t, f.valor(0), f.valor(1), tipo, codigo);
		refrescar(t);
	}

	private void retirarExterno() throws Exception {
		Torneo t = exigirTorneo();
		Formulario f = new Formulario(this, "Retirar estudiante o persona externa");
		f.agregarTexto("Documento del participante");
		if (!f.mostrar()) {
			return;
		}
		club.getGestorTorneos().retirarExterno(usuario, t, f.valor(0));
		refrescar(t);
	}

	private void iniciarTorneo() throws Exception {
		Torneo t = exigirTorneo();
		club.getGestorTorneos().iniciar(usuario, t);
		refrescar(t);
		Mensajes.info(this, "Torneo en curso con " + t.getEncuentros().size() + " encuentros");
	}

	private void registrarResultado() throws Exception {
		Torneo t = exigirTorneo();
		List<Encuentro> pendientes = t.getEncuentrosPendientes();
		if (pendientes.isEmpty()) {
			throw new Exception("El torneo no tiene encuentros pendientes (esta " + t.getEstadoTexto() + ")");
		}
		String[] textos = new String[pendientes.size()];
		for (int i = 0; i < textos.length; i++) {
			textos[i] = textoEncuentro(pendientes.get(i));
		}
		Formulario elegir = new Formulario(this, "Registrar resultado");
		elegir.agregarOpciones("Encuentro", textos);
		if (!elegir.mostrar()) {
			return;
		}
		Encuentro encuentro = null;
		for (Encuentro p : pendientes) {
			if (textoEncuentro(p).equals(elegir.valor(0))) {
				encuentro = p;
			}
		}
		Formulario marcador = new Formulario(this, "Marcador");
		marcador.agregarNumero(encuentro.getParticipanteA().getNombre());
		marcador.agregarNumero(encuentro.getParticipanteB().getNombre());
		if (!marcador.mostrar()) {
			return;
		}
		club.getGestorTorneos().registrarResultado(usuario, t, encuentro, marcador.entero(0), marcador.entero(1));
		refrescar(t);
	}

	private void finalizarTorneo() throws Exception {
		Torneo t = exigirTorneo();
		if (!Mensajes.confirmar(this, "Finalizar " + t.getNombre() + " y entregar los premios?")) {
			return;
		}
		club.getGestorTorneos().finalizar(usuario, t);
		refrescar(t);
	}

	private void inscribirme() throws Exception {
		Torneo t = exigirTorneo();
		InscripcionTorneo inscripcion;
		if (usuario instanceof Socio) {
			String pareja = "";
			if (t instanceof TorneoIndividual && ((TorneoIndividual) t).esDobles()) {
				Formulario f = new Formulario(this, "Inscribirme en dobles");
				f.agregarTexto("Login de la pareja");
				if (!f.mostrar()) {
					return;
				}
				pareja = f.valor(0);
			}
			inscripcion = club.getGestorTorneos().inscribirJugador(usuario, t, pareja);
		} else {
			inscripcion = club.getGestorTorneos().inscribirEmpleado(usuario, t);
		}
		refrescar(t);
		Mensajes.info(this, "Inscrito con cupo " + (inscripcion.isPreferencial() ? "preferencial" : "regular")
				+ (t.esCompetitivo() && usuario instanceof Socio ? ". Tarifa pagada: " + dinero(t.getTarifa()) : ""));
	}

	private void salirme() throws Exception {
		Torneo t = exigirTorneo();
		club.getGestorTorneos().salirDeTorneo(usuario, t);
		refrescar(t);
	}

	private void inscribirEquipo() throws Exception {
		Torneo t = exigirTorneo();
		Equipo equipo = elegirEquipo("Inscribir equipo");
		if (equipo == null) {
			return;
		}
		InscripcionTorneo inscripcion = club.getGestorTorneos().inscribirEquipo(usuario, t, equipo);
		refrescar(t);
		Mensajes.info(this, "Equipo inscrito con cupo " + (inscripcion.isPreferencial() ? "preferencial" : "regular"));
	}

	private void retirarEquipo() throws Exception {
		Torneo t = exigirTorneo();
		Equipo equipo = elegirEquipo("Retirar equipo");
		if (equipo == null) {
			return;
		}
		club.getGestorTorneos().retirarEquipo(usuario, t, equipo);
		refrescar(t);
	}

	private Equipo elegirEquipo(String titulo) throws Exception {
		List<Equipo> equipos = ((Entrenador) usuario).getEquipos();
		if (equipos.isEmpty()) {
			throw new Exception("No dirige ningun equipo");
		}
		String[] nombres = new String[equipos.size()];
		for (int i = 0; i < nombres.length; i++) {
			nombres[i] = equipos.get(i).getNombre();
		}
		Formulario f = new Formulario(this, titulo);
		f.agregarOpciones("Equipo", nombres);
		if (!f.mostrar()) {
			return null;
		}
		return equipos.get(java.util.Arrays.asList(nombres).indexOf(f.valor(0)));
	}

	private String[] nombresDeportes() {
		List<DeporteConjunto> deportes = club.getGestorEquipos().getDeportes();
		String[] nombres = new String[deportes.size()];
		for (int i = 0; i < nombres.length; i++) {
			nombres[i] = deportes.get(i).getNombre();
		}
		return nombres;
	}

	private String[] nombresDisciplinas() {
		List<DisciplinaIndividual> disciplinas = club.getGestorReservas().getDisciplinas();
		String[] nombres = new String[disciplinas.size()];
		for (int i = 0; i < nombres.length; i++) {
			nombres[i] = disciplinas.get(i).getNombre();
		}
		return nombres;
	}

	private LocalDate leerFecha(String texto) throws Exception {
		try {
			return LocalDate.parse(texto);
		} catch (DateTimeParseException e) {
			throw new Exception("La fecha debe tener el formato AAAA-MM-DD");
		}
	}

	private String textoEncuentro(Encuentro p) {
		String resultado = p.isJugado() ? p.getMarcadorA() + "-" + p.getMarcadorB() : "pendiente";
		return "#" + p.getNumero() + " " + p.getParticipanteA().getNombre() + " vs " + p.getParticipanteB().getNombre()
				+ ": " + resultado;
	}

	private String dinero(double valor) {
		return "$" + String.format("%,.0f", valor);
	}
}