package interfaz;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.util.Map;

public class PanelGraficaLineas extends PanelGrafica {

	private static final long serialVersionUID = 1L;

	private static final int RADIO_PUNTO = 4;
	private static final int SEPARACION_VALOR = 10;
	private static final float GROSOR_LINEA = 2f;

	@Override
	protected void dibujarGrafica(Graphics2D g2) {
		int n = datos.size();
		boolean rotar = n > 1 && !etiquetasCaben(g2, (ANCHO - 2 * MARGEN) / (n - 1));
		int espacioEtiquetas = margenEtiquetas(g2, rotar);
		int abajo = ALTO - espacioEtiquetas;
		int altoUtil = abajo - ALTO_TITULO - ESPACIO_VALOR;
		int paso = n == 1 ? 0 : (ANCHO - espacioEtiquetas - MARGEN) / (n - 1);
		double max = maximo();
		int[] xs = new int[n];
		int[] ys = new int[n];
		int i = 0;
		for (double valor : datos.values()) {
			xs[i] = n == 1 ? ANCHO / 2 : espacioEtiquetas + paso * i;
			ys[i] = abajo - (int) Math.round(altoUtil * valor / max);
			i++;
		}
		g2.setColor(COLORES[0]);
		g2.setStroke(new BasicStroke(GROSOR_LINEA));
		g2.drawPolyline(xs, ys, n);
		i = 0;
		for (Map.Entry<String, Double> e : datos.entrySet()) {
			g2.setColor(COLORES[0]);
			g2.fillOval(xs[i] - RADIO_PUNTO, ys[i] - RADIO_PUNTO, 2 * RADIO_PUNTO, 2 * RADIO_PUNTO);
			g2.setColor(TEXTO);
			textoCentrado(g2, formatear(e.getValue()), xs[i], ys[i] - SEPARACION_VALOR);
			etiquetaInferior(g2, e.getKey(), xs[i], abajo, rotar);
			i++;
		}
	}
}
