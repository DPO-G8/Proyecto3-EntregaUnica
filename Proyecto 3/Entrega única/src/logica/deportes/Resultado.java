package logica.deportes;

public enum Resultado {
    GANADO("Ganados"), EMPATADO("Empatados"), PERDIDO("Perdidos");

    private final String etiqueta;

    Resultado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Resultado de(int favor, int contra) {
        if (favor > contra) {
            return GANADO;
        }
        return favor < contra ? PERDIDO : EMPATADO;
    }
}
