package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.deportes.DeporteConjunto;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Equipo;
import logica.deportes.InscripcionDisciplina;
import logica.usuarios.Socio;

public class PanelEquiposAcademias extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String INSCRIBIR_EQUIPO = "InscribirEquipo";
	private static final String INSCRIBIR_ACADEMIA = "InscribirAcademia";

	private Club club;
	private Socio socio;

	private TablaPanel tablaEquipos;
	private TablaPanel tablaAcademias;

	public PanelEquiposAcademias(Club club, Socio socio) {
		this.club = club;
		this.socio = socio;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Equipos y academias");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		JButton actualizar = new JButton("Actualizar");
		actualizar.setActionCommand(ACTUALIZAR);
		actualizar.addActionListener(this);
		norte.add(actualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));

		JPanel bloqueEquipos = new JPanel(new BorderLayout(5, 5));
		bloqueEquipos.add(new JLabel("Equipos"), BorderLayout.NORTH);
		tablaEquipos = new TablaPanel(new String[] { "Equipo", "Deporte", "Categoria", "Cupo", "Soy parte" });
		bloqueEquipos.add(tablaEquipos, BorderLayout.CENTER);
		centro.add(bloqueEquipos);

		JPanel bloqueAcademias = new JPanel(new BorderLayout(5, 5));
		bloqueAcademias.add(new JLabel("Academias"), BorderLayout.NORTH);
		tablaAcademias = new TablaPanel(new String[] { "Disciplina", "Mi nivel", "Mi ranking" });
		bloqueAcademias.add(tablaAcademias, BorderLayout.CENTER);
		centro.add(bloqueAcademias);

		add(centro, BorderLayout.CENTER);

		JPanel este = new JPanel(new GridLayout(2, 1, 10, 10));
		este.add(celdaBoton("Inscribirme en el equipo", INSCRIBIR_EQUIPO));
		este.add(celdaBoton("Inscribirme en la academia", INSCRIBIR_ACADEMIA));
		este.setPreferredSize(new Dimension(190, 0));
		add(este, BorderLayout.EAST);

		cargarDatos();
	}

	private JPanel celdaBoton(String texto, String comando) {
		JPanel celda = new JPanel(new BorderLayout());
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		celda.add(boton, BorderLayout.NORTH);
		return celda;
	}

	private void cargarDatos() {
		List<Object[]> filasEquipos = new ArrayList<Object[]>();
		for (DeporteConjunto d : club.getGestorEquipos().getDeportes()) {
			for (Equipo e : d.getEquipos()) {
				filasEquipos.add(new Object[] { e.getNombre(), d.getNombre(), e.getCategoria(),
						e.getPlantilla().size() + "/" + e.getCupoMaximo(), e.estaEnPlantilla(socio) ? "Si" : "No" });
			}
		}
		tablaEquipos.setDatos(filasEquipos);

		List<Object[]> filasAcademias = new ArrayList<Object[]>();
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			String nivel = "-";
			String ranking = "-";
			for (InscripcionDisciplina i : d.getInscripciones()) {
				if (i.getSocio().getLogin().equals(socio.getLogin())) {
					nivel = i.getNivel();
					ranking = String.valueOf(Math.round(i.getPuntajeRanking()));
				}
			}
			filasAcademias.add(new Object[] { d.getNombre(), nivel, ranking });
		}
		tablaAcademias.setDatos(filasAcademias);
	}

	private void inscribirEquipo() {
		Object nombre = tablaEquipos.valorSeleccionado(0);
		if (nombre == null) {
			Mensajes.error(this, new Exception("Selecciona un equipo de la tabla"));
			return;
		}
		Formulario f = new Formulario(this, "Inscribirme en " + nombre);
		f.agregarTexto("Posicion");
		f.agregarNumero("Numero de camiseta");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorEquipos().agregarJugador(socio, nombre.toString(), socio.getLogin(), f.valor(0), f.entero(1));
			Mensajes.info(this, "Quedaste inscrito en el equipo " + nombre);
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void inscribirAcademia() {
		Object nombre = tablaAcademias.valorSeleccionado(0);
		if (nombre == null) {
			Mensajes.error(this, new Exception("Selecciona una disciplina de la tabla"));
			return;
		}
		Formulario f = new Formulario(this, "Inscribirme en " + nombre);
		f.agregarOpciones("Nivel", new String[] { "Principiante", "Intermedio", "Avanzado" });
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorReservas().inscribirEnDisciplina(socio, nombre.toString(), f.valor(0));
			Mensajes.info(this, "Quedaste inscrito en " + nombre);
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(ACTUALIZAR)) {
			cargarDatos();
		} else if (comando.equals(INSCRIBIR_EQUIPO)) {
			inscribirEquipo();
		} else if (comando.equals(INSCRIBIR_ACADEMIA)) {
			inscribirAcademia();
		}
	}
}