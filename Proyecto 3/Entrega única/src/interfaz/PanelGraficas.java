package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import controlador.Club;
import controlador.GestorEstadisticas;
import logica.deportes.Competencia;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Equipo;
import logica.deportes.InscripcionEquipo;
import logica.deportes.Resultado;
import logica.usuarios.Administrador;
import logica.usuarios.Entrenador;
import logica.usuarios.Socio;
import logica.usuarios.Usuario;

public class PanelGraficas extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String GENERAR = "Generar";
	private static final String CAMBIO_GRAFICA = "CambioGrafica";
	private static final String CAMBIO_EQUIPO = "CambioEquipo";

	private static final String TODOS = "Todos";
	private static final String RESULTADOS_EQUIPO = "Resultados de equipo";
	private static final String RESULTADOS_JUGADOR = "Resultados de jugador";
	private static final String ESTADISTICA_JUGADORES = "Estadistica por jugador";
	private static final String ASISTENCIA = "Asistencia por semana";
	private static final String VENTAS = "Ventas por dia";

	private Club club;
	private Usuario usuario;
	private boolean cargando;

	private JComboBox<String> comboGrafica;
	private JComboBox<String> comboEquipo;
	private JComboBox<String> comboCompetencia;
	private JComboBox<String> comboJugador;
	private JComboBox<String> comboDisciplina;
	private JComboBox<String> comboRubro;
	private JTextField textoDesde;
	private JTextField textoHasta;

	private JPanel areaGrafica;
	private PanelGraficaPastel pastel;
	private PanelGraficaBarras barras;
	private PanelGraficaLineas lineas;

	public PanelGraficas(Club club, Usuario usuario) {
		this.club = club;
		this.usuario = usuario;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout(10, 10));
		JPanel filtros = crearFiltros();
		JPanel encabezado = new JPanel(new BorderLayout(10, 0));
		JLabel titulo = new JLabel("Graficas");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		encabezado.add(titulo, BorderLayout.WEST);
		JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		selector.add(new JLabel("Grafica"));
		selector.add(comboGrafica);
		encabezado.add(selector, BorderLayout.CENTER);
		encabezado.add(crearBoton("Actualizar", ACTUALIZAR), BorderLayout.EAST);
		norte.add(encabezado, BorderLayout.NORTH);
		norte.add(filtros, BorderLayout.CENTER);
		add(norte, BorderLayout.NORTH);

		pastel = new PanelGraficaPastel();
		barras = new PanelGraficaBarras();
		lineas = new PanelGraficaLineas();
		areaGrafica = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		add(areaGrafica, BorderLayout.CENTER);

		cargarDatos();
	}

	private JPanel crearFiltros() {
		comboGrafica = new JComboBox<String>();
		comboGrafica.addItem(RESULTADOS_EQUIPO);
		if (usuario instanceof Administrador) {
			comboGrafica.addItem(RESULTADOS_JUGADOR);
		}
		comboGrafica.addItem(ESTADISTICA_JUGADORES);
		comboGrafica.addItem(ASISTENCIA);
		if (usuario instanceof Administrador) {
			comboGrafica.addItem(VENTAS);
		}
		comboGrafica.setActionCommand(CAMBIO_GRAFICA);
		comboGrafica.addActionListener(this);

		comboEquipo = new JComboBox<String>();
		comboEquipo.setActionCommand(CAMBIO_EQUIPO);
		comboEquipo.addActionListener(this);
		comboCompetencia = new JComboBox<String>();
		comboJugador = new JComboBox<String>();
		comboDisciplina = new JComboBox<String>();
		comboRubro = new JComboBox<String>(new String[] { "TIENDA", "CAFETERIA" });
		textoDesde = new JTextField();
		textoHasta = new JTextField();

		JPanel filtros = new JPanel(new GridLayout(2, 8, 6, 4));
		filtros.add(new JLabel("Equipo"));
		filtros.add(new JLabel("Competencia"));
		filtros.add(new JLabel("Jugador"));
		filtros.add(new JLabel("Disciplina"));
		filtros.add(new JLabel("Rubro"));
		filtros.add(new JLabel("<html>Desde<br><small>AAAA-MM-DD</small></html>"));
		filtros.add(new JLabel("<html>Hasta<br><small>AAAA-MM-DD</small></html>"));
		filtros.add(new JLabel(""));
		filtros.add(comboEquipo);
		filtros.add(comboCompetencia);
		filtros.add(comboJugador);
		filtros.add(comboDisciplina);
		filtros.add(comboRubro);
		filtros.add(textoDesde);
		filtros.add(textoHasta);
		filtros.add(crearBoton("Generar", GENERAR));
		return filtros;
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	private void cargarDatos() {
		cargando = true;
		comboEquipo.removeAllItems();
		for (Equipo e : equiposVisibles()) {
			comboEquipo.addItem(e.getNombre());
		}
		comboDisciplina.removeAllItems();
		comboDisciplina.addItem(TODOS);
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			comboDisciplina.addItem(d.getNombre());
		}
		cargando = false;
		actualizarFiltros();
	}

	private List<Equipo> equiposVisibles() {
		if (usuario instanceof Entrenador) {
			return ((Entrenador) usuario).getEquipos();
		}
		return club.getGestorEquipos().getEquipos();
	}

	private void actualizarFiltros() {
		String grafica = (String) comboGrafica.getSelectedItem();
		boolean porEquipo = !RESULTADOS_JUGADOR.equals(grafica) && !VENTAS.equals(grafica);
		comboEquipo.setEnabled(porEquipo);
		comboCompetencia.setEnabled(RESULTADOS_EQUIPO.equals(grafica) || ESTADISTICA_JUGADORES.equals(grafica));
		comboJugador.setEnabled(!RESULTADOS_EQUIPO.equals(grafica) && !VENTAS.equals(grafica));
		comboDisciplina.setEnabled(RESULTADOS_JUGADOR.equals(grafica));
		comboRubro.setEnabled(VENTAS.equals(grafica));
		areaGrafica.removeAll();
		areaGrafica.repaint();
		cargarListasDependientes();
	}

	private void cargarListasDependientes() {
		cargando = true;
		String grafica = (String) comboGrafica.getSelectedItem();
		comboJugador.removeAllItems();
		comboCompetencia.removeAllItems();
		comboCompetencia.addItem(TODOS);
		if (RESULTADOS_JUGADOR.equals(grafica)) {
			for (Usuario u : club.getGestorUsuarios().getUsuarios().values()) {
				if (u instanceof Socio) {
					comboJugador.addItem(u.getLogin());
				}
			}
		} else {
			comboJugador.addItem(TODOS);
			Equipo equipo = equipoSeleccionado();
			if (equipo != null) {
				for (InscripcionEquipo i : equipo.getPlantilla()) {
					comboJugador.addItem(i.getSocio().getLogin());
				}
				for (Competencia c : club.getGestorCompetencias().competenciasDe(equipo)) {
					comboCompetencia.addItem(c.getNombre());
				}
			}
		}
		cargando = false;
	}

	private Equipo equipoSeleccionado() {
		String nombre = (String) comboEquipo.getSelectedItem();
		for (Equipo e : equiposVisibles()) {
			if (e.getNombre().equals(nombre)) {
				return e;
			}
		}
		return null;
	}

	private void generar() {
		try {
			GestorEstadisticas estadisticas = club.getGestorEstadisticas();
			String grafica = (String) comboGrafica.getSelectedItem();
			LocalDate desde = leerFecha(textoDesde, "Desde");
			LocalDate hasta = leerFecha(textoHasta, "Hasta");
			String equipo = (String) comboEquipo.getSelectedItem();
			String competencia = filtro(comboCompetencia);
			String jugador = filtro(comboJugador);
			if (RESULTADOS_EQUIPO.equals(grafica)) {
				Map<Resultado, Integer> datos = estadisticas.resultadosEquipo(usuario, equipo, competencia, desde, hasta);
				pastel.setDatos("Resultados de " + equipo + sufijo(competencia), etiquetas(datos));
				mostrar(pastel);
			} else if (RESULTADOS_JUGADOR.equals(grafica)) {
				String disciplina = filtro(comboDisciplina);
				Map<Resultado, Integer> datos = estadisticas.resultadosJugador(usuario, jugador, disciplina, desde, hasta);
				pastel.setDatos("Resultados de " + jugador + sufijo(disciplina), etiquetas(datos));
				mostrar(pastel);
			} else if (ESTADISTICA_JUGADORES.equals(grafica)) {
				Map<String, Integer> datos = estadisticas.estadisticaPorJugador(usuario, equipo, competencia, jugador,
						desde, hasta);
				String estadistica = estadisticas.nombreEstadistica(equipo);
				barras.setDatos(estadistica + " por jugador - " + equipo + sufijo(competencia), datos);
				mostrar(barras);
			} else if (ASISTENCIA.equals(grafica)) {
				Map<LocalDate, Integer> datos = estadisticas.asistenciaPorSemana(usuario, equipo, jugador, desde, hasta);
				lineas.setDinero(false);
				lineas.setDatos("Asistencia por semana - " + equipo + sufijo(jugador), fechas(datos));
				mostrar(lineas);
			} else if (VENTAS.equals(grafica)) {
				String rubro = (String) comboRubro.getSelectedItem();
				Map<LocalDate, Double> datos = estadisticas.ventasPorDia(usuario, rubro, desde, hasta);
				lineas.setDinero(true);
				lineas.setDatos("Ventas por dia - " + rubro.charAt(0) + rubro.substring(1).toLowerCase(), fechas(datos));
				mostrar(lineas);
			}
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void mostrar(PanelGrafica grafica) {
		areaGrafica.removeAll();
		areaGrafica.add(grafica);
		areaGrafica.revalidate();
		areaGrafica.repaint();
	}

	private String filtro(JComboBox<String> combo) {
		String valor = (String) combo.getSelectedItem();
		return valor == null || TODOS.equals(valor) ? null : valor;
	}

	private String sufijo(String filtro) {
		return filtro == null ? "" : " - " + filtro;
	}

	private Map<String, Integer> etiquetas(Map<Resultado, Integer> datos) {
		Map<String, Integer> resultado = new LinkedHashMap<String, Integer>();
		for (Map.Entry<Resultado, Integer> e : datos.entrySet()) {
			resultado.put(e.getKey().getEtiqueta(), e.getValue());
		}
		return resultado;
	}

	private <T extends Number> Map<String, T> fechas(Map<LocalDate, T> datos) {
		Map<String, T> resultado = new LinkedHashMap<String, T>();
		for (Map.Entry<LocalDate, T> e : datos.entrySet()) {
			resultado.put(e.getKey().toString(), e.getValue());
		}
		return resultado;
	}

	private LocalDate leerFecha(JTextField campo, String nombre) throws Exception {
		String texto = campo.getText().trim();
		if (texto.isEmpty()) {
			return null;
		}
		try {
			return LocalDate.parse(texto);
		} catch (Exception e) {
			throw new Exception("La fecha \"" + nombre + "\" debe tener el formato AAAA-MM-DD (por ejemplo 2026-12-04)");
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (cargando) {
			return;
		}
		String comando = e.getActionCommand();
		if (comando.equals(GENERAR)) {
			generar();
		} else if (comando.equals(ACTUALIZAR)) {
			cargarDatos();
		} else if (comando.equals(CAMBIO_GRAFICA)) {
			actualizarFiltros();
		} else if (comando.equals(CAMBIO_EQUIPO)) {
			cargarListasDependientes();
		}
	}
}
