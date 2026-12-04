package interfaz;

import java.awt.Graphics2D;
import java.util.Map;

public class PanelGraficaPastel extends PanelGrafica {

	private static final long serialVersionUID = 1L;

	private static final int DIAMETRO = 260;
	private static final int DISTANCIA_ETIQUETA = 12;
	private static final int AJUSTE_VERTICAL_ETIQUETA = 4;
	private static final double INICIO_ARRIBA = 90;

	@Override
	protected void dibujarGrafica(Graphics2D g2) {
		int x = (ANCHO - DIAMETRO) / 2;
		int y = ALTO_TITULO + (ALTO - ALTO_TITULO - DIAMETRO) / 2;
		int centroX = x + DIAMETRO / 2;
		int centroY = y + DIAMETRO / 2;
		double total = total();
		double inicio = INICIO_ARRIBA;
		int color = 0;
		for (Map.Entry<String, Double> e : datos.entrySet()) {
			if (e.getValue() <= 0) {
				color++;
				continue;
			}
			double extension = 360 * e.getValue() / total;
			g2.setColor(COLORES[color % COLORES.length]);
			g2.fillArc(x, y, DIAMETRO, DIAMETRO, (int) Math.round(inicio), (int) Math.round(extension));
			double medio = Math.toRadians(inicio + extension / 2);
			int radioTexto = DIAMETRO / 2 + DISTANCIA_ETIQUETA;
			int textoX = centroX + (int) (radioTexto * Math.cos(medio));
			int textoY = centroY - (int) (radioTexto * Math.sin(medio));
			String etiqueta = e.getKey() + " " + formatear(e.getValue());
			if (Math.cos(medio) < 0) {
				textoX -= g2.getFontMetrics().stringWidth(etiqueta);
			}
			g2.setColor(TEXTO);
			g2.drawString(etiqueta, textoX, textoY + AJUSTE_VERTICAL_ETIQUETA);
			inicio += extension;
			color++;
		}
	}

	private double total() {
		double total = 0;
		for (double v : datos.values()) {
			total += v;
		}
		return total;
	}
}
