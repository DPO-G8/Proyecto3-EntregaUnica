package logica.deportes;

import logica.usuarios.Socio;

public class EstadisticaTenisMesa extends Estadistica {
    private int setsGanados;
    private int puntosTotales;

    public EstadisticaTenisMesa(Socio socio, Partido partido, int setsGanados, int puntosTotales) {
        super(socio, partido);
        this.setsGanados = setsGanados;
        this.puntosTotales = puntosTotales;
    }

    public int getSetsGanados() {
        return this.setsGanados;
    }

    public int getPuntosTotales() {
        return this.puntosTotales;
    }

    @Override
    public int valorPrincipal() {
        return getSetsGanados();
    }

    @Override
    public String detalle() {
        return "Sets ganados " + setsGanados + ", Puntos totales " + puntosTotales;
    }
}
