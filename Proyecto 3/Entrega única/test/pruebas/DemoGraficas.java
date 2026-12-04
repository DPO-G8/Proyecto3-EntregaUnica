package pruebas;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import interfaz.PanelGraficaBarras;
import interfaz.PanelGraficaLineas;
import interfaz.PanelGraficaPastel;

public class DemoGraficas {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			Map<String, Integer> resultados = new LinkedHashMap<String, Integer>();
			resultados.put("Ganados", 5);
			resultados.put("Empatados", 2);
			resultados.put("Perdidos", 3);
			PanelGraficaPastel pastel = new PanelGraficaPastel();
			pastel.setDatos("Resultados de Millos", resultados);

			Map<String, Integer> goles = new LinkedHashMap<String, Integer>();
			goles.put("ana", 7);
			goles.put("beto", 3);
			goles.put("carla", 0);
			goles.put("dani", 5);
			PanelGraficaBarras barras = new PanelGraficaBarras();
			barras.setDatos("Goles por jugador - Millos", goles);

			Map<String, Integer> asistencia = new LinkedHashMap<String, Integer>();
			asistencia.put("03/11", 8);
			asistencia.put("10/11", 6);
			asistencia.put("17/11", 9);
			asistencia.put("24/11", 7);
			asistencia.put("01/12", 10);
			PanelGraficaLineas lineas = new PanelGraficaLineas();
			lineas.setDatos("Asistencia por semana - Millos", asistencia);

			Map<String, Integer> plantilla = new LinkedHashMap<String, Integer>();
			for (int j = 1; j <= 20; j++) {
				plantilla.put("jugador" + j, j % 7);
			}
			PanelGraficaBarras muchos = new PanelGraficaBarras();
			muchos.setDatos("Goles por jugador - plantilla grande", plantilla);

			JTabbedPane pestanas = new JTabbedPane();
			pestanas.addTab("Pastel", pastel);
			pestanas.addTab("Barras", barras);
			pestanas.addTab("Lineas", lineas);
			pestanas.addTab("Muchos jugadores", muchos);

			JFrame ventana = new JFrame("Prueba de graficas");
			ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			ventana.add(pestanas);
			ventana.pack();
			ventana.setLocationRelativeTo(null);
			ventana.setVisible(true);
		});
	}
}
