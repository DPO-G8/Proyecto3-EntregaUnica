package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;


import controlador.Club;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.InscripcionDisciplina;

public class PanelRanking extends JPanel{
	private static final long serialVersionUID = 1L;
	private Club club;
	private JLabel etiquetaTitulo;
	private JButton botonActualizar;
	private TablaPanel tablaRanking;
	private JComboBox<String> comboDisciplina;
	
	public PanelRanking(Club club) {
		this.club = club;
		setLayout(new BorderLayout(10,10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		// NORTH
		JPanel norte = new JPanel(new BorderLayout());
		etiquetaTitulo = new JLabel("Ranking por disciplina");
		botonActualizar = new JButton("Actualizar");
		botonActualizar.addActionListener(e -> cargarTabla());
		norte.add(etiquetaTitulo, BorderLayout.WEST);
		norte.add(botonActualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);
		
		//CENTER
		JPanel centro = new JPanel(new BorderLayout(10, 10));
		JPanel selector = new JPanel(new GridLayout(1, 2, 8, 4));
		comboDisciplina = new JComboBox<String>();
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			comboDisciplina.addItem(d.getNombre());
		}
		comboDisciplina.addActionListener(e -> cargarTabla());
		selector.add(new JLabel("Elija la disciplina a filtrar"));
		selector.add(comboDisciplina);
		centro.add(selector, BorderLayout.NORTH);
		tablaRanking = new TablaPanel(new String[] { "Socio", "Nivel", "Puntaje" });
		centro.add(tablaRanking, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);
		cargarTabla();
		}
	
	private void cargarTabla() {
		List<Object[]> filas = new ArrayList<Object[]>();
		String elegida = (String) comboDisciplina.getSelectedItem();
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			if (d.getNombre().equals(elegida)) {
				List<InscripcionDisciplina> inscritos = new ArrayList<InscripcionDisciplina>(d.getInscripciones());
				Collections.sort(inscritos, new Comparator<InscripcionDisciplina>() {
					@Override
					public int compare(InscripcionDisciplina a, InscripcionDisciplina b) {
						return Double.compare(b.getPuntajeRanking(), a.getPuntajeRanking());
					}
				});
				for (InscripcionDisciplina i : inscritos) {
					filas.add(new Object[] { i.getSocio().getLogin(), i.getNivel(), (int) i.getPuntajeRanking() });
				}
			}
		}
		tablaRanking.setDatos(filas);
	}
	
}
