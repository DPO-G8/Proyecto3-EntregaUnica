package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.deportes.Asistencia;
import logica.deportes.Estadistica;
import logica.usuarios.Socio;

public class PanelDesempeno extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";

	private Club club;
	private Socio socio;

	private TablaPanel tablaAsistencias;
	private TablaPanel tablaEstadisticas;
	private JLabel valorPosicion;

	public PanelDesempeno(Club club, Socio socio) {
		this.club = club;
		this.socio = socio;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Mi desempeno");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		JButton actualizar = new JButton("Actualizar");
		actualizar.setActionCommand(ACTUALIZAR);
		actualizar.addActionListener(this);
		norte.add(actualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));

		JPanel bloqueAsistencias = new JPanel(new BorderLayout(5, 5));
		bloqueAsistencias.add(new JLabel("Mis asistencias a entrenamientos"), BorderLayout.NORTH);
		tablaAsistencias = new TablaPanel(new String[] { "Estado", "Nota", "Comentario" });
		tablaAsistencias.anchoColumna(0, 120);
		tablaAsistencias.anchoColumna(1, 60);
		bloqueAsistencias.add(tablaAsistencias, BorderLayout.CENTER);
		centro.add(bloqueAsistencias);

		JPanel bloqueEstadisticas = new JPanel(new BorderLayout(5, 5));
		bloqueEstadisticas.add(new JLabel("Mis estadisticas en partidos"), BorderLayout.NORTH);
		tablaEstadisticas = new TablaPanel(new String[] { "Deporte", "Fecha", "Marcador" });
		bloqueEstadisticas.add(tablaEstadisticas, BorderLayout.CENTER);
		centro.add(bloqueEstadisticas);

		add(centro, BorderLayout.CENTER);

		JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		sur.add(new JLabel("Posicion en el proximo partido:"));
		valorPosicion = new JLabel();
		valorPosicion.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY),
				BorderFactory.createEmptyBorder(2, 8, 2, 8)));
		sur.add(valorPosicion);
		add(sur, BorderLayout.SOUTH);

		cargarDatos();
	}

	private void cargarDatos() {
		List<Object[]> filasAsistencias = new ArrayList<Object[]>();
		for (Asistencia a : club.getGestorEntrenamientos().asistenciasDe(socio)) {
			String nota = a.getNotaDesempeno() > 0 ? String.valueOf(a.getNotaDesempeno()) : "-";
			filasAsistencias.add(new Object[] { a.getEstado(), nota, a.getComentario() });
		}
		tablaAsistencias.setDatos(filasAsistencias);

		List<Object[]> filasEstadisticas = new ArrayList<Object[]>();
		for (Estadistica e : socio.getEstadisticas()) {
			String deporte = e.getClass().getSimpleName().replace("Estadistica", "");
			String marcador = e.getPartido().getMarcador().isEmpty() ? "sin resultado" : e.getPartido().getMarcador();
			filasEstadisticas.add(new Object[] { deporte, e.getPartido().getFecha().toString(), marcador });
		}
		tablaEstadisticas.setDatos(filasEstadisticas);

		try {
			valorPosicion.setText(club.getGestorCompetencias().proximaPosicion(socio));
		} catch (Exception ex) {
			valorPosicion.setText(ex.getMessage());
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(ACTUALIZAR)) {
			cargarDatos();
		}
	}
}