package controlador;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import logica.deportes.Competencia;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Equipo;
import logica.deportes.Estadistica;
import logica.deportes.InscripcionEquipo;
import logica.deportes.Partido;
import logica.deportes.Resultado;
import logica.deportes.SesionEntrenamiento;
import logica.tienda.Venta;
import logica.usuarios.Administrador;
import logica.usuarios.Socio;
import logica.usuarios.Usuario;

public class GestorEstadisticas {

    private final GestorUsuarios gestorUsuarios;
    private final GestorReservas gestorReservas;
    private final GestorEquipos gestorEquipos;
    private final GestorCompetencias gestorCompetencias;
    private final GestorEntrenamientos gestorEntrenamientos;
    private final GestorVentas gestorVentas;

    public GestorEstadisticas(GestorUsuarios gestorUsuarios, GestorReservas gestorReservas,
            GestorEquipos gestorEquipos, GestorCompetencias gestorCompetencias,
            GestorEntrenamientos gestorEntrenamientos, GestorVentas gestorVentas) {
        this.gestorUsuarios = gestorUsuarios;
        this.gestorReservas = gestorReservas;
        this.gestorEquipos = gestorEquipos;
        this.gestorCompetencias = gestorCompetencias;
        this.gestorEntrenamientos = gestorEntrenamientos;
        this.gestorVentas = gestorVentas;
    }

    public Map<Resultado, Integer> resultadosEquipo(Usuario quien, String nombreEquipo, String nombreCompetencia,
            LocalDate desde, LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Equipo equipo = gestorEquipos.buscarEquipo(nombreEquipo);
        exigirEntrenadorJugadorOAdministrador(quien, equipo);
        Competencia competencia = nombreCompetencia == null ? null
                : gestorCompetencias.buscarCompetencia(nombreCompetencia);
        Map<Resultado, Integer> resultado = resultadosVacios();
        for (Partido p : gestorCompetencias.getPartidos()) {
            if (p.esDelEquipo(equipo) && p.tieneMarcador() && estaEnCompetencia(p, competencia)
                    && enPeriodo(p.getFecha(), desde, hasta)) {
                contar(resultado, Resultado.de(p.getMarcadorA(), p.getMarcadorB()));
            }
        }
        return resultado;
    }

    public Map<Resultado, Integer> resultadosJugador(Usuario quien, String loginJugador, String nombreDisciplina,
            LocalDate desde, LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Socio jugador = gestorUsuarios.buscarSocio(loginJugador);
        exigirJugadorOAdministrador(quien, jugador);
        DisciplinaIndividual disciplina = nombreDisciplina == null ? null
                : gestorReservas.buscarDisciplina(nombreDisciplina);
        Map<Resultado, Integer> resultado = resultadosVacios();
        for (Partido p : gestorCompetencias.getPartidos()) {
            Resultado r = p.resultadoPara(jugador);
            if (r != null && estaEnDisciplina(p, disciplina) && enPeriodo(p.getFecha(), desde, hasta)) {
                contar(resultado, r);
            }
        }
        return resultado;
    }

    public Map<String, Integer> estadisticaPorJugador(Usuario quien, String nombreEquipo, String nombreCompetencia,
            String loginJugador, LocalDate desde, LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Equipo equipo = gestorEquipos.buscarEquipo(nombreEquipo);
        exigirEntrenadorJugadorOAdministrador(quien, equipo);
        Competencia competencia = nombreCompetencia == null ? null
                : gestorCompetencias.buscarCompetencia(nombreCompetencia);
        Socio jugador = loginJugador == null ? null : buscarJugadorDe(equipo, loginJugador);
        Map<String, Integer> resultado = new LinkedHashMap<String, Integer>();
        for (InscripcionEquipo i : equipo.getPlantilla()) {
            if (jugador != null && i.getSocio() != jugador) {
                continue;
            }
            int total = 0;
            for (Estadistica e : i.getSocio().getEstadisticas()) {
                Partido p = e.getPartido();
                if (p.esDelEquipo(equipo) && estaEnCompetencia(p, competencia)
                        && enPeriodo(p.getFecha(), desde, hasta)) {
                    total += e.valorPrincipal();
                }
            }
            resultado.put(i.getSocio().getLogin(), total);
        }
        return resultado;
    }

    public Map<LocalDate, Integer> asistenciaPorSemana(Usuario quien, String nombreEquipo, String loginJugador,
            LocalDate desde, LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Equipo equipo = gestorEquipos.buscarEquipo(nombreEquipo);
        exigirEntrenadorJugadorOAdministrador(quien, equipo);
        Socio jugador = loginJugador == null ? null : buscarJugadorDe(equipo, loginJugador);
        Map<LocalDate, Integer> resultado = new TreeMap<LocalDate, Integer>();
        for (SesionEntrenamiento s : gestorEntrenamientos.getSesiones()) {
            if (s.getEquipo() != equipo || !enPeriodo(s.getFecha(), desde, hasta)) {
                continue;
            }
            LocalDate semana = s.getFecha().with(DayOfWeek.MONDAY);
            int presentes = jugador == null ? s.contarPresentes() : s.contarPresentes(jugador);
            resultado.put(semana, resultado.getOrDefault(semana, 0) + presentes);
        }
        return resultado;
    }

    public String nombreEstadistica(String nombreEquipo) throws Exception {
        return gestorEquipos.buscarEquipo(nombreEquipo).getDeporte().getNombreEstadistica();
    }

    public Map<LocalDate, Double> ventasPorDia(Usuario quien, String rubro, LocalDate desde, LocalDate hasta)
            throws Exception {
        validarPeriodo(desde, hasta);
        Map<LocalDate, Double> resultado = new TreeMap<LocalDate, Double>();
        LocalDate inicio = desde == null ? LocalDate.MIN : desde;
        LocalDate fin = hasta == null ? LocalDate.MAX : hasta;
        for (Venta v : gestorVentas.ventasPorRubro(quien, rubro, inicio, fin)) {
            LocalDate dia = v.getFecha().toLocalDate();
            resultado.put(dia, resultado.getOrDefault(dia, 0.0) + v.calcularTotal());
        }
        return resultado;
    }

    private void exigirEntrenadorJugadorOAdministrador(Usuario quien, Equipo equipo) throws Exception {
        boolean esJugador = quien instanceof Socio && equipo.estaEnPlantilla((Socio) quien);
        if (!(quien instanceof Administrador) && !equipo.esDirigidoPor(quien) && !esJugador) {
            throw new Exception("Solo el entrenador, los jugadores del equipo " + equipo.getNombre()
                    + " o un administrador pueden ver sus graficas");
        }
    }

    private void exigirJugadorOAdministrador(Usuario quien, Socio jugador) throws Exception {
        if (quien != jugador && !(quien instanceof Administrador)) {
            throw new Exception("Solo " + jugador.getLogin() + " o un administrador pueden ver sus resultados");
        }
    }

    private Socio buscarJugadorDe(Equipo equipo, String loginJugador) throws Exception {
        Socio jugador = gestorUsuarios.buscarSocio(loginJugador);
        if (!equipo.estaEnPlantilla(jugador)) {
            throw new Exception(loginJugador + " no pertenece al equipo " + equipo.getNombre());
        }
        return jugador;
    }

    private boolean estaEnCompetencia(Partido partido, Competencia competencia) {
        return competencia == null || partido.esDeLaCompetencia(competencia);
    }

    private boolean estaEnDisciplina(Partido partido, DisciplinaIndividual disciplina) {
        return disciplina == null || partido.esDeLaDisciplina(disciplina);
    }

    private Map<Resultado, Integer> resultadosVacios() {
        Map<Resultado, Integer> resultado = new EnumMap<Resultado, Integer>(Resultado.class);
        for (Resultado r : Resultado.values()) {
            resultado.put(r, 0);
        }
        return resultado;
    }

    private void contar(Map<Resultado, Integer> resultado, Resultado r) {
        resultado.put(r, resultado.get(r) + 1);
    }

    private void validarPeriodo(LocalDate desde, LocalDate hasta) throws Exception {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new Exception("El periodo es invalido: " + desde + " es despues de " + hasta);
        }
    }

    private boolean enPeriodo(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return (desde == null || !fecha.isBefore(desde)) && (hasta == null || !fecha.isAfter(hasta));
    }
}
