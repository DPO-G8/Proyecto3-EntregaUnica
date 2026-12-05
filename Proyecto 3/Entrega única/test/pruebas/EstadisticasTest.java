package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import controlador.Club;
import controlador.GestorEstadisticas;
import logica.deportes.Competencia;
import logica.deportes.DeporteConjunto;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.EstadisticaBaloncesto;
import logica.deportes.EstadisticaFutbol;
import logica.deportes.EstadisticaVoleibol;
import logica.deportes.Instalacion;
import logica.deportes.PartidoCompetencia;
import logica.deportes.PartidoPractica;
import logica.deportes.Resultado;
import logica.deportes.SesionEntrenamiento;
import logica.tienda.Articulo;
import logica.tienda.Bebida;
import logica.usuarios.Administrador;
import logica.usuarios.Entrenador;
import logica.usuarios.Socio;
import persistencia.RepositorioJSON;

public class EstadisticasTest {
	@TempDir
	Path carpeta;

	private Club club;
	private GestorEstadisticas estadisticas;
	private Administrador admin;
	private Entrenador entrenador;
	private Socio ana;
	private Socio beto;
	private Socio carla;

	@BeforeEach
	public void setUp() throws Exception {
		club = new Club(new RepositorioJSON(carpeta.toString()));
		estadisticas = club.getGestorEstadisticas();
		admin = new Administrador("admin", "1234");
		entrenador = new Entrenador("entrenador1", "1", "COD-E1");
		club.getGestorUsuarios().agregarUsuario(admin);
		club.getGestorUsuarios().agregarUsuario(entrenador);
		ana = club.getGestorUsuarios().registrarSocio("ana", "1001", 20);
		beto = club.getGestorUsuarios().registrarSocio("beto", "1002", 22);
		carla = club.getGestorUsuarios().registrarSocio("carla", "1003", 21);
		DeporteConjunto futbol = new DeporteConjunto("Futbol", 1);
		club.getGestorEquipos().agregarDeporte(futbol);
		club.getGestorEquipos().crearEquipo(admin, "Futbol", "Millos", "Mayores", 15, "entrenador1");
		DeporteConjunto baloncesto = new DeporteConjunto("Baloncesto", 1);
		club.getGestorEquipos().agregarDeporte(baloncesto);
		club.getGestorEquipos().crearEquipo(admin, "Baloncesto", "Tiburones", "Mayores", 12, "entrenador1");
		club.getGestorEquipos().agregarJugador(admin, "Millos", "ana", "Delantero", 9);
		club.getGestorEquipos().agregarJugador(admin, "Millos", "beto", "Defensa", 4);
		club.getGestorEquipos().agregarJugador(admin, "Tiburones", "ana", "Base", 7);
		club.getGestorCompetencias().agregarCompetencia(
				new Competencia("Liga", "Universidades", "2026", "Mayores", "Liga", 1, futbol));
		club.getGestorCompetencias().agregarCompetencia(
				new Competencia("Copa", "Universidades", "2026", "Mayores", "Liga", 1, baloncesto));
		club.getGestorCompetencias().inscribirEquipo(entrenador, "Millos", "Liga", logins("ana", "beto"));
		club.getGestorCompetencias().inscribirEquipo(entrenador, "Tiburones", "Copa", logins("ana"));
	}

	@AfterEach
	public void tearDown() {
		club = null;
		estadisticas = null;
		admin = null;
		entrenador = null;
		ana = null;
		beto = null;
		carla = null;
	}

	private PartidoCompetencia jugarPartido(String equipo, LocalDate fecha, int favor, int contra) throws Exception {
		String competencia = equipo.equals("Tiburones") ? "Copa" : "Liga";
		PartidoCompetencia partido = club.getGestorCompetencias().programarPartido(entrenador, equipo, competencia,
				fecha, "Los Andes", "Cancha 1", "Grupos");
		club.getGestorCompetencias().registrarResultado(entrenador, partido, favor, contra);
		return partido;
	}

	@Test
	public void testResultadosEquipo() throws Exception {
		LocalDate hoy = LocalDate.now();
		jugarPartido("Millos", hoy, 2, 1);
		jugarPartido("Millos", hoy, 3, 0);
		jugarPartido("Millos", hoy, 1, 1);
		jugarPartido("Millos", hoy, 0, 2);
		club.getGestorCompetencias().programarPartido(entrenador, "Millos", "Liga", hoy, "Javeriana", "Cancha 2",
				"Grupos");
		Map<Resultado, Integer> resultados = estadisticas.resultadosEquipo(entrenador, "Millos", null, null, null);
		assertEquals(2, resultados.get(Resultado.GANADO));
		assertEquals(1, resultados.get(Resultado.EMPATADO));
		assertEquals(1, resultados.get(Resultado.PERDIDO));
	}

	@Test
	public void testResultadosEquipoConFiltroDeFechas() throws Exception {
		LocalDate hoy = LocalDate.now();
		jugarPartido("Millos", hoy.minusMonths(2), 0, 3);
		jugarPartido("Millos", hoy, 2, 0);
		Map<Resultado, Integer> resultados = estadisticas.resultadosEquipo(entrenador, "Millos", null,
				hoy.minusDays(7), hoy);
		assertEquals(1, resultados.get(Resultado.GANADO));
		assertEquals(0, resultados.get(Resultado.PERDIDO));
	}

	@Test
	public void testEstadisticaPorJugador() throws Exception {
		PartidoCompetencia p1 = jugarPartido("Millos", LocalDate.now(), 2, 0);
		PartidoCompetencia p2 = jugarPartido("Millos", LocalDate.now(), 1, 0);
		club.getGestorCompetencias().convocar(entrenador, p1, logins("ana", "beto"));
		club.getGestorCompetencias().convocar(entrenador, p2, logins("ana", "beto"));
		club.getGestorCompetencias().registrarEstadistica(entrenador, p1, new EstadisticaFutbol(ana, p1, 2, 0, 0, 0));
		club.getGestorCompetencias().registrarEstadistica(entrenador, p2, new EstadisticaFutbol(ana, p2, 1, 0, 0, 0));
		Map<String, Integer> goles = estadisticas.estadisticaPorJugador(entrenador, "Millos", null, null, null, null);
		assertEquals(3, goles.get("ana"));
		assertEquals(0, goles.get("beto"));
	}

	@Test
	public void testEstadisticaPorJugadorSoloDelEquipo() throws Exception {
		PartidoCompetencia millos = jugarPartido("Millos", LocalDate.now(), 1, 0);
		PartidoCompetencia tiburones = jugarPartido("Tiburones", LocalDate.now(), 80, 70);
		club.getGestorCompetencias().convocar(entrenador, millos, logins("ana"));
		club.getGestorCompetencias().convocar(entrenador, tiburones, logins("ana"));
		club.getGestorCompetencias().registrarEstadistica(entrenador, millos,
				new EstadisticaFutbol(ana, millos, 1, 0, 0, 0));
		club.getGestorCompetencias().registrarEstadistica(entrenador, tiburones,
				new EstadisticaBaloncesto(ana, tiburones, 20, 5));
		assertEquals(1, estadisticas.estadisticaPorJugador(entrenador, "Millos", null, null, null, null).get("ana"));
		assertEquals(20, estadisticas.estadisticaPorJugador(entrenador, "Tiburones", null, null, null, null).get("ana"));
	}

	@Test
	public void testVoleibolUsaPuntosYSeGuardan() throws Exception {
		DeporteConjunto voleibol = new DeporteConjunto("Voleibol", 1);
		club.getGestorEquipos().agregarDeporte(voleibol);
		club.getGestorEquipos().crearEquipo(admin, "Voleibol", "Halcones", "Mayores", 12, "entrenador1");
		club.getGestorEquipos().agregarJugador(admin, "Halcones", "beto", "Opuesto", 2);
		club.getGestorCompetencias().agregarCompetencia(
				new Competencia("Copa Voley", "Universidades", "2026", "Mayores", "Liga", 1, voleibol));
		club.getGestorCompetencias().inscribirEquipo(entrenador, "Halcones", "Copa Voley", logins("beto"));
		PartidoCompetencia partido = club.getGestorCompetencias().programarPartido(entrenador, "Halcones",
				"Copa Voley", LocalDate.now(), "Los Andes", "Coliseo", "Grupos");
		club.getGestorCompetencias().registrarResultado(entrenador, partido, 3, 1);
		club.getGestorCompetencias().convocar(entrenador, partido, logins("beto"));
		club.getGestorCompetencias().registrarEstadistica(entrenador, partido,
				new EstadisticaVoleibol(beto, partido, 15, 2, 4));
		assertEquals(15, estadisticas.estadisticaPorJugador(entrenador, "Halcones", null, null, null, null).get("beto"));
		Club recargado = new Club(new RepositorioJSON(carpeta.toString()));
		Entrenador entrenadorRecargado = (Entrenador) recargado.getGestorUsuarios().getUsuarios().get("entrenador1");
		assertEquals(15, recargado.getGestorEstadisticas()
				.estadisticaPorJugador(entrenadorRecargado, "Halcones", null, null, null, null).get("beto"));
	}

	@Test
	public void testAsistenciaPorSemana() throws Exception {
		DisciplinaIndividual padel = new DisciplinaIndividual("Padel", 2);
		padel.agregarInstalacion(new Instalacion(1, "Cancha Padel 1", 4, false, "Padel"));
		club.getGestorReservas().agregarDisciplina(padel);
		LocalDate lunes = LocalDate.now().plusWeeks(1).with(DayOfWeek.MONDAY);
		SesionEntrenamiento s1 = club.getGestorEntrenamientos().crearSesion(entrenador, lunes, LocalTime.of(8, 0),
				60, "Tecnico", 1, "Millos");
		SesionEntrenamiento s2 = club.getGestorEntrenamientos().crearSesion(entrenador, lunes.plusDays(2),
				LocalTime.of(8, 0), 60, "Fisico", 1, "Millos");
		SesionEntrenamiento s3 = club.getGestorEntrenamientos().crearSesion(entrenador, lunes.plusWeeks(1),
				LocalTime.of(8, 0), 60, "Tecnico", 1, "Millos");
		club.getGestorEntrenamientos().registrarAsistencia(entrenador, s1, "ana", "ASISTIO", 4, "");
		club.getGestorEntrenamientos().registrarAsistencia(entrenador, s1, "beto", "FALTO", 1, "");
		club.getGestorEntrenamientos().registrarAsistencia(entrenador, s2, "ana", "LLEGO_TARDE", 3, "");
		club.getGestorEntrenamientos().registrarAsistencia(entrenador, s3, "beto", "ASISTIO", 5, "");
		Map<LocalDate, Integer> semanas = estadisticas.asistenciaPorSemana(entrenador, "Millos", null, null, null);
		assertEquals(2, semanas.size());
		assertEquals(2, semanas.get(lunes));
		assertEquals(1, semanas.get(lunes.plusWeeks(1)));
		assertEquals(1, estadisticas.asistenciaPorSemana(entrenador, "Millos", null, lunes.plusWeeks(1), null).size());
		Map<LocalDate, Integer> deBeto = estadisticas.asistenciaPorSemana(entrenador, "Millos", "beto", null, null);
		assertEquals(0, deBeto.get(lunes));
		assertEquals(1, deBeto.get(lunes.plusWeeks(1)));
	}

	@Test
	public void testResultadosJugadorEnPartidosDePractica() throws Exception {
		inscribirEnPadel();
		PartidoPractica gana = club.getGestorCompetencias().crearPartidoPractica(ana, "Padel", "Sencillos",
				LocalDate.now(), logins("carla"));
		club.getGestorCompetencias().registrarResultadoPractica(ana, gana, 6, 3);
		PartidoPractica pierde = club.getGestorCompetencias().crearPartidoPractica(carla, "Padel", "Sencillos",
				LocalDate.now(), logins("ana"));
		club.getGestorCompetencias().registrarResultadoPractica(carla, pierde, 6, 2);
		Map<Resultado, Integer> resultados = estadisticas.resultadosJugador(ana, "ana", null, null, null);
		assertEquals(1, resultados.get(Resultado.GANADO));
		assertEquals(1, resultados.get(Resultado.PERDIDO));
		assertEquals(0, resultados.get(Resultado.EMPATADO));
		assertEquals(1, estadisticas.resultadosJugador(admin, "carla", null, null, null).get(Resultado.GANADO));
	}

	@Test
	public void testResultadosJugadorEnDoblesLadoB() throws Exception {
		inscribirEnPadel();
		club.getGestorUsuarios().registrarSocio("dani", "1004", 23);
		club.getGestorReservas().inscribirEnDisciplina(beto, "Padel", "Principiante");
		club.getGestorReservas().inscribirEnDisciplina(club.getGestorUsuarios().buscarSocio("dani"), "Padel",
				"Principiante");
		PartidoPractica dobles = club.getGestorCompetencias().crearPartidoPractica(ana, "Padel", "Dobles",
				LocalDate.now(), logins("beto", "carla", "dani"));
		club.getGestorCompetencias().registrarResultadoPractica(ana, dobles, 3, 6);
		assertEquals(1, estadisticas.resultadosJugador(admin, "carla", null, null, null).get(Resultado.GANADO));
		assertEquals(1, estadisticas.resultadosJugador(admin, "dani", null, null, null).get(Resultado.GANADO));
		assertEquals(1, estadisticas.resultadosJugador(admin, "ana", null, null, null).get(Resultado.PERDIDO));
	}

	@Test
	public void testResultadosJugadorPorDisciplina() throws Exception {
		inscribirEnPadel();
		DisciplinaIndividual tenis = new DisciplinaIndividual("Tenis", 2);
		tenis.agregarInstalacion(new Instalacion(2, "Cancha Tenis 1", 4, false, "Tenis"));
		club.getGestorReservas().agregarDisciplina(tenis);
		club.getGestorReservas().inscribirEnDisciplina(ana, "Tenis", "Principiante");
		club.getGestorReservas().inscribirEnDisciplina(carla, "Tenis", "Intermedio");
		PartidoPractica padel = club.getGestorCompetencias().crearPartidoPractica(ana, "Padel", "Sencillos",
				LocalDate.now(), logins("carla"));
		club.getGestorCompetencias().registrarResultadoPractica(ana, padel, 6, 1);
		PartidoPractica enTenis = club.getGestorCompetencias().crearPartidoPractica(ana, "Tenis", "Sencillos",
				LocalDate.now(), logins("carla"));
		club.getGestorCompetencias().registrarResultadoPractica(ana, enTenis, 2, 6);
		Map<Resultado, Integer> soloPadel = estadisticas.resultadosJugador(ana, "ana", "Padel", null, null);
		assertEquals(1, soloPadel.get(Resultado.GANADO));
		assertEquals(0, soloPadel.get(Resultado.PERDIDO));
	}

	@Test
	public void testResultadosJugadorSoloElMismoOAdmin() {
		Exception e = assertThrows(Exception.class, () -> estadisticas.resultadosJugador(beto, "ana", null, null, null));
		assertTrue(e.getMessage().contains("administrador"));
	}

	@Test
	public void testFiltroDeCompetencia() throws Exception {
		DeporteConjunto futbol = club.getGestorEquipos().buscarDeporte("Futbol");
		club.getGestorCompetencias().agregarCompetencia(
				new Competencia("Copa Futbol", "Universidades", "2026", "Mayores", "Liga", 1, futbol));
		club.getGestorCompetencias().inscribirEquipo(entrenador, "Millos", "Copa Futbol", logins("ana"));
		PartidoCompetencia liga = jugarPartido("Millos", LocalDate.now(), 2, 0);
		PartidoCompetencia copa = club.getGestorCompetencias().programarPartido(entrenador, "Millos", "Copa Futbol",
				LocalDate.now(), "Javeriana", "Cancha 2", "Final");
		club.getGestorCompetencias().registrarResultado(entrenador, copa, 0, 1);
		club.getGestorCompetencias().convocar(entrenador, liga, logins("ana"));
		club.getGestorCompetencias().convocar(entrenador, copa, logins("ana"));
		club.getGestorCompetencias().registrarEstadistica(entrenador, liga, new EstadisticaFutbol(ana, liga, 2, 0, 0, 0));
		club.getGestorCompetencias().registrarEstadistica(entrenador, copa, new EstadisticaFutbol(ana, copa, 5, 0, 0, 0));
		Map<Resultado, Integer> soloLiga = estadisticas.resultadosEquipo(entrenador, "Millos", "Liga", null, null);
		assertEquals(1, soloLiga.get(Resultado.GANADO));
		assertEquals(0, soloLiga.get(Resultado.PERDIDO));
		assertEquals(2, estadisticas.estadisticaPorJugador(entrenador, "Millos", "Liga", null, null, null).get("ana"));
		assertEquals(7, estadisticas.estadisticaPorJugador(entrenador, "Millos", null, null, null, null).get("ana"));
	}

	@Test
	public void testFiltroDeJugadorEnBarras() throws Exception {
		Map<String, Integer> soloAna = estadisticas.estadisticaPorJugador(entrenador, "Millos", null, "ana", null, null);
		assertEquals(1, soloAna.size());
		assertTrue(soloAna.containsKey("ana"));
		Exception e = assertThrows(Exception.class,
				() -> estadisticas.estadisticaPorJugador(entrenador, "Millos", null, "carla", null, null));
		assertTrue(e.getMessage().contains("no pertenece"));
	}

	@Test
	public void testVentasPorDia() throws Exception {
		club.getGestorVentas().agregarProducto(new Articulo(1, "Balon", 50000, "Balones", 10, "Estante A"));
		club.getGestorVentas().agregarProducto(new Bebida(2, "Limonada", 4000, false));
		LocalDate hoy = LocalDate.now();
		club.getGestorVentas().comprar(ana, pedido(1, 1)).setFecha(hoy.atTime(10, 0));
		club.getGestorVentas().comprar(beto, pedido(1, 2)).setFecha(hoy.atTime(15, 0));
		club.getGestorVentas().comprar(ana, pedido(1, 1)).setFecha(LocalDateTime.of(hoy.minusDays(30), LocalTime.NOON));
		club.getGestorVentas().comprar(ana, pedido(2, 1));
		Map<LocalDate, Double> porDia = estadisticas.ventasPorDia(admin, "TIENDA", hoy.minusDays(7), hoy);
		assertEquals(1, porDia.size());
		assertEquals(150000 * 1.19, porDia.get(hoy), 0.01);
		assertEquals(2, estadisticas.ventasPorDia(admin, "TIENDA", null, null).size());
	}

	@Test
	public void testJugadorVeGraficasYSocioAjenoNo() throws Exception {
		jugarPartido("Millos", LocalDate.now(), 1, 0);
		assertEquals(1, estadisticas.resultadosEquipo(beto, "Millos", null, null, null).get(Resultado.GANADO));
		Exception e = assertThrows(Exception.class, () -> estadisticas.resultadosEquipo(carla, "Millos", null, null, null));
		assertTrue(e.getMessage().contains("entrenador"));
	}

	@Test
	public void testPeriodoInvalido() {
		LocalDate hoy = LocalDate.now();
		Exception e = assertThrows(Exception.class,
				() -> estadisticas.asistenciaPorSemana(entrenador, "Millos", null, hoy, hoy.minusDays(1)));
		assertTrue(e.getMessage().contains("periodo"));
	}

	@Test
	public void testEstadisticasDeEquipoSoloDeSusPartidos() throws Exception {
		PartidoCompetencia millos = jugarPartido("Millos", LocalDate.now(), 1, 0);
		PartidoCompetencia tiburones = jugarPartido("Tiburones", LocalDate.now(), 80, 70);
		club.getGestorCompetencias().convocar(entrenador, millos, logins("ana"));
		club.getGestorCompetencias().convocar(entrenador, tiburones, logins("ana"));
		club.getGestorCompetencias().registrarEstadistica(entrenador, millos,
				new EstadisticaFutbol(ana, millos, 1, 2, 0, 0));
		club.getGestorCompetencias().registrarEstadistica(entrenador, tiburones,
				new EstadisticaBaloncesto(ana, tiburones, 20, 5));
		assertEquals(1, club.getGestorCompetencias().estadisticasDeEquipo(entrenador, "Millos").size());
		assertEquals("Goles 1, Asistencias 2, Amarillas 0, Rojas 0",
				club.getGestorCompetencias().estadisticasDeEquipo(entrenador, "Millos").get(0).detalle());
		assertEquals("Puntos 20, Rebotes 5",
				club.getGestorCompetencias().estadisticasDeEquipo(entrenador, "Tiburones").get(0).detalle());
	}

	@Test
	public void testSesionesDeUnEntrenadorMasRecientesPrimero() throws Exception {
		DisciplinaIndividual padel = new DisciplinaIndividual("Padel", 2);
		padel.agregarInstalacion(new Instalacion(1, "Cancha Padel 1", 4, false, "Padel"));
		club.getGestorReservas().agregarDisciplina(padel);
		LocalDate manana = LocalDate.now().plusDays(1);
		club.getGestorEntrenamientos().crearSesion(entrenador, manana, LocalTime.of(8, 0), 60, "Tecnica", 1, "Millos");
		club.getGestorEntrenamientos().crearSesion(entrenador, manana.plusDays(3), LocalTime.of(8, 0), 60, "Fisica", 1,
				"Millos");
		Entrenador otro = new Entrenador("entrenador2", "1", "COD-E2");
		club.getGestorUsuarios().agregarUsuario(otro);
		assertEquals(2, club.getGestorEntrenamientos().sesionesDe(entrenador).size());
		assertEquals(manana.plusDays(3), club.getGestorEntrenamientos().sesionesDe(entrenador).get(0).getFecha());
		assertEquals(0, club.getGestorEntrenamientos().sesionesDe(otro).size());
	}

	@Test
	public void testEquiposDeTodosLosDeportes() {
		assertEquals(2, club.getGestorEquipos().getEquipos().size());
	}

	@Test
	public void testCompetenciasDeUnEquipo() throws Exception {
		assertEquals(1, club.getGestorCompetencias().competenciasDe(club.getGestorEquipos().buscarEquipo("Millos")).size());
		assertEquals("Copa", club.getGestorCompetencias().competenciasDe(club.getGestorEquipos().buscarEquipo("Tiburones"))
				.get(0).getNombre());
	}

	@Test
	public void testNombreEstadisticaDeUnEquipo() throws Exception {
		assertEquals("Goles", estadisticas.nombreEstadistica("Millos"));
		assertEquals("Puntos", estadisticas.nombreEstadistica("Tiburones"));
		assertThrows(Exception.class, () -> estadisticas.nombreEstadistica("No existe"));
	}

	@Test
	public void testNombreEstadisticaPorDeporte() {
		assertEquals("Goles", new DeporteConjunto("Futbol", 1).getNombreEstadistica());
		assertEquals("Puntos", new DeporteConjunto("Baloncesto", 1).getNombreEstadistica());
		assertEquals("Puntos", new DeporteConjunto("Voleibol", 1).getNombreEstadistica());
	}

	@Test
	public void testVentasPeriodoInvalido() {
		LocalDate hoy = LocalDate.now();
		Exception e = assertThrows(Exception.class,
				() -> estadisticas.ventasPorDia(admin, "TIENDA", hoy, hoy.minusDays(1)));
		assertTrue(e.getMessage().contains("periodo"));
	}

	@Test
	public void testVentasSoloAdministrador() {
		assertThrows(Exception.class,
				() -> estadisticas.ventasPorDia(entrenador, "TIENDA", LocalDate.now(), LocalDate.now()));
	}

	private void inscribirEnPadel() throws Exception {
		DisciplinaIndividual padel = new DisciplinaIndividual("Padel", 2);
		padel.agregarInstalacion(new Instalacion(1, "Cancha Padel 1", 4, false, "Padel"));
		club.getGestorReservas().agregarDisciplina(padel);
		club.getGestorReservas().inscribirEnDisciplina(ana, "Padel", "Principiante");
		club.getGestorReservas().inscribirEnDisciplina(carla, "Padel", "Intermedio");
	}

	private ArrayList<String> logins(String... nombres) {
		ArrayList<String> lista = new ArrayList<String>();
		for (String n : nombres) {
			lista.add(n);
		}
		return lista;
	}

	private Map<Integer, Integer> pedido(int idProducto, int cantidad) {
		Map<Integer, Integer> pedido = new LinkedHashMap<Integer, Integer>();
		pedido.put(idProducto, cantidad);
		return pedido;
	}
}
