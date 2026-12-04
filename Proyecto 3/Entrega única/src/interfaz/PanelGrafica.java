package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.JPanel;

public abstract class PanelGrafica extends JPanel {

	private static final long serialVersionUID = 1L;

	protected static final int ANCHO = 600;
	protected static final int ALTO = 400;
	protected static final int MARGEN = 50;
	protected static final int ALTO_TITULO = 50;
	protected static final int Y_TITULO = 30;
	protected static final int ESPACIO_VALOR = 30;
	protected static final int SEPARACION_ETIQUETA = 20;
	protected static final int SEPARACION_ETIQUETA_ROTADA = 10;

	protected static final Color TEXTO = VentanaBase.FONDO_ARRIBA;
	protected static final Color[] COLORES = { VentanaBase.SELECCION, new Color(98, 140, 210),
			VentanaBase.FONDO_ARRIBA, new Color(150, 180, 230), new Color(230, 160, 60), new Color(90, 170, 130) };

	private String titulo;
	private boolean dinero;
	protected Map<String, Double> datos;

	public PanelGrafica() {
		titulo = "";
		datos = new LinkedHashMap<String, Double>();
		Dimension tamano = new Dimension(ANCHO, ALTO);
		setPreferredSize(tamano);
		setMinimumSize(tamano);
		setMaximumSize(tamano);
	}

	public void setDinero(boolean dinero) {
		this.dinero = dinero;
		repaint();
	}

	public void setDatos(String titulo, Map<String, ? extends Number> nuevosDatos) {
		this.titulo = titulo;
		datos = new LinkedHashMap<String, Double>();
		for (Map.Entry<String, ? extends Number> e : nuevosDatos.entrySet()) {
			datos.put(e.getKey(), e.getValue().doubleValue());
		}
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(TEXTO);
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14f));
		textoCentrado(g2, titulo, ANCHO / 2, Y_TITULO);
		g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));
		if (maximo() > 0) {
			dibujarGrafica(g2);
		} else {
			textoCentrado(g2, "Sin datos", ANCHO / 2, ALTO / 2);
		}
		g2.dispose();
	}

	protected abstract void dibujarGrafica(Graphics2D g2);

	protected double maximo() {
		double max = 0;
		for (double v : datos.values()) {
			max = Math.max(max, v);
		}
		return max;
	}

	protected void textoCentrado(Graphics2D g2, String texto, int x, int y) {
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, x - fm.stringWidth(texto) / 2, y);
	}

	protected boolean etiquetasCaben(Graphics2D g2, int espacio) {
		FontMetrics fm = g2.getFontMetrics();
		for (String etiqueta : datos.keySet()) {
			if (fm.stringWidth(etiqueta) > espacio) {
				return false;
			}
		}
		return true;
	}

	protected int margenEtiquetas(Graphics2D g2, boolean rotar) {
		if (!rotar) {
			return MARGEN;
		}
		FontMetrics fm = g2.getFontMetrics();
		int masLarga = 0;
		for (String etiqueta : datos.keySet()) {
			masLarga = Math.max(masLarga, fm.stringWidth(etiqueta));
		}
		int diagonal = (int) Math.ceil(masLarga * Math.sin(Math.PI / 4)) + SEPARACION_ETIQUETA_ROTADA + fm.getHeight();
		return Math.max(MARGEN, diagonal);
	}

	protected void etiquetaInferior(Graphics2D g2, String texto, int x, int abajo, boolean rotar) {
		if (!rotar) {
			textoCentrado(g2, texto, x, abajo + SEPARACION_ETIQUETA);
			return;
		}
		Graphics2D rotado = (Graphics2D) g2.create();
		rotado.translate(x, abajo + SEPARACION_ETIQUETA_ROTADA);
		rotado.rotate(-Math.PI / 4);
		rotado.drawString(texto, -rotado.getFontMetrics().stringWidth(texto), 0);
		rotado.dispose();
	}

	protected String formatear(double valor) {
		if (dinero) {
			return PanelTorneos.dinero(valor);
		}
		if (valor == Math.rint(valor)) {
			return String.valueOf((long) valor);
		}
		return String.format(Locale.ROOT, "%.1f", valor);
	}
}
