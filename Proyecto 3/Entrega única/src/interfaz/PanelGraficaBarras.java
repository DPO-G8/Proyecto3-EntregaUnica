package interfaz;

import java.awt.Graphics2D;
import java.util.Map;

public class PanelGraficaBarras extends PanelGrafica {

	private static final long serialVersionUID = 1L;

	private static final int ANCHO_MAXIMO_BARRA = 60;
	private static final int SEPARACION_VALOR = 6;

	@Override
	protected void dibujarGrafica(Graphics2D g2) {
		boolean rotar = !etiquetasCaben(g2, (ANCHO - 2 * MARGEN) / datos.size());
		int espacioEtiquetas = margenEtiquetas(g2, rotar);
		int abajo = ALTO - espacioEtiquetas;
		int altoUtil = abajo - ALTO_TITULO - ESPACIO_VALOR;
		int anchoColumna = (ANCHO - espacioEtiquetas - MARGEN) / datos.size();
		int anchoBarra = Math.min(ANCHO_MAXIMO_BARRA, anchoColumna * 2 / 3);
		double max = maximo();
		int i = 0;
		for (Map.Entry<String, Double> e : datos.entrySet()) {
			int centro = espacioEtiquetas + anchoColumna * i + anchoColumna / 2;
			int alto = (int) Math.round(altoUtil * e.getValue() / max);
			g2.setColor(COLORES[0]);
			g2.fillRect(centro - anchoBarra / 2, abajo - alto, anchoBarra, alto);
			g2.setColor(TEXTO);
			textoCentrado(g2, formatear(e.getValue()), centro, abajo - alto - SEPARACION_VALOR);
			etiquetaInferior(g2, e.getKey(), centro, abajo, rotar);
			i++;
		}
	}
}
