package controlador;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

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

    private final GestorEquipos gestorEquipos;
    private final GestorCompetencias gestorCompetencias;
    private final GestorEntrenamientos gestorEntrenamientos;
    private final GestorVentas gestorVentas;

    public GestorEstadisticas(GestorEquipos gestorEquipos, GestorCompetencias gestorCompetencias,
            GestorEntrenamientos gestorEntrenamientos, GestorVentas gestorVentas) {
        this.gestorEquipos = gestorEquipos;
        this.gestorCompetencias = gestorCompetencias;
        this.gestorEntrenamientos = gestorEntrenamientos;
        this.gestorVentas = gestorVentas;
    }

    public Map<Resultado, Integer> resultadosEquipo(Usuario quien, String nombreEquipo, LocalDate desde,
            LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Equipo equipo = equipoVisiblePara(quien, nombreEquipo);
        Map<Resultado, Integer> resultado = new EnumMap<Resultado, Integer>(Resultado.class);
        for (Resultado r : Resultado.values()) {
            resultado.put(r, 0);
        }
        for (Partido p : gestorCompetencias.getPartidos()) {
            if (p.esDelEquipo(equipo) && p.tieneMarcador() && enPeriodo(p.getFecha(), desde, hasta)) {
                Resultado r = Resultado.de(p.getMarcadorA(), p.getMarcadorB());
                resultado.put(r, resultado.get(r) + 1);
            }
        }
        return resultado;
    }

    public Map<String, Integer> estadisticaPorJugador(Usuario quien, String nombreEquipo, LocalDate desde,
            LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Equipo equipo = equipoVisiblePara(quien, nombreEquipo);
        Map<String, Integer> resultado = new LinkedHashMap<String, Integer>();
        for (InscripcionEquipo i : equipo.getPlantilla()) {
            int total = 0;
            for (Estadistica e : i.getSocio().getEstadisticas()) {
                if (e.getPartido().esDelEquipo(equipo) && enPeriodo(e.getPartido().getFecha(), desde, hasta)) {
                    total += e.valorPrincipal();
                }
            }
            resultado.put(i.getSocio().getLogin(), total);
        }
        return resultado;
    }

    public Map<LocalDate, Integer> asistenciaPorSemana(Usuario quien, String nombreEquipo, LocalDate desde,
            LocalDate hasta) throws Exception {
        validarPeriodo(desde, hasta);
        Equipo equipo = equipoVisiblePara(quien, nombreEquipo);
        Map<LocalDate, Integer> resultado = new TreeMap<LocalDate, Integer>();
        for (SesionEntrenamiento s : gestorEntrenamientos.getSesiones()) {
            if (s.getEquipo() != equipo || !enPeriodo(s.getFecha(), desde, hasta)) {
                continue;
            }
            LocalDate semana = s.getFecha().with(DayOfWeek.MONDAY);
            resultado.put(semana, resultado.getOrDefault(semana, 0) + s.contarPresentes());
        }
        return resultado;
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

    private Equipo equipoVisiblePara(Usuario quien, String nombreEquipo) throws Exception {
        Equipo equipo = gestorEquipos.buscarEquipo(nombreEquipo);
        boolean esJugador = quien instanceof Socio && equipo.estaEnPlantilla((Socio) quien);
        if (!(quien instanceof Administrador) && !equipo.esDirigidoPor(quien) && !esJugador) {
            throw new Exception("Solo el entrenador, los jugadores del equipo " + nombreEquipo
                    + " o un administrador pueden ver sus graficas");
        }
        return equipo;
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
