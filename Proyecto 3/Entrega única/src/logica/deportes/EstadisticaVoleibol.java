package logica.deportes;

import logica.usuarios.Socio;

public class EstadisticaVoleibol extends Estadistica {
    private int puntos;
    private int aces;
    private int bloqueos;

    public EstadisticaVoleibol(Socio socio, Partido partido, int puntos, int aces, int bloqueos) {
        super(socio, partido);
        this.puntos = puntos;
        this.aces = aces;
        this.bloqueos = bloqueos;
    }

    public int getPuntos() {
        return this.puntos;
    }

    public int getAces() {
        return this.aces;
    }

    public int getBloqueos() {
        return this.bloqueos;
    }

    @Override
    public int valorPrincipal() {
        return getPuntos();
    }

    @Override
    public String detalle() {
        return "Puntos " + puntos + ", Aces " + aces + ", Bloqueos " + bloqueos;
    }
}
