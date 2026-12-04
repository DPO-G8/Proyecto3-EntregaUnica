package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.Texto;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Estadistica;
import logica.deportes.EstadisticaTenisMesa;
import logica.deportes.EstadisticaTenisPadel;
import logica.deportes.Instalacion;
import logica.deportes.Partido;
import logica.deportes.PartidoPractica;
import logica.usuarios.Socio;
import logica.usuarios.Usuario;

public class PanelPartidosPractica extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String PROGRAMAR = "Programar";
	private static final String RESULTADO = "Resultado";
	private static final String ESTADISTICA = "Estadistica";

	private Club club;
	private Socio socio;

	private TablaPanel tablaPartidos;
	private List<PartidoPractica> partidos;

	public PanelPartidosPractica(Club club, Socio socio) {
		this.club = club;
		this.socio = socio;
		this.partidos = new ArrayList<PartidoPractica>();

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Partidos de practica");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		JButton actualizar = new JButton("Actualizar");
		actualizar.setActionCommand(ACTUALIZAR);
		actualizar.addActionListener(this);
		norte.add(actualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new BorderLayout(5, 5));
		centro.add(new JLabel("Mis partidos de practica"), BorderLayout.NORTH);
		tablaPartidos = new TablaPanel(
				new String[] { "Fecha", "Disciplina", "Modalidad", "Lado A", "Lado B", "Marcador" });
		centro.add(tablaPartidos, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		JPanel este = new JPanel(new BorderLayout());
		JPanel botones = new JPanel(new GridLayout(0, 1, 10, 10));
		botones.add(crearBoton("Programar partido", PROGRAMAR));
		botones.add(crearBoton("Registrar resultado", RESULTADO));
		botones.add(crearBoton("Agregar estadistica", ESTADISTICA));
		este.add(botones, BorderLayout.NORTH);
		este.setPreferredSize(new Dimension(190, 0));
		add(este, BorderLayout.EAST);

		cargarDatos();
	}

	private JButton crearBoton(String texto, String comando) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(this);
		return boton;
	}

	private void cargarDatos() {
		partidos.clear();
		List<Object[]> filas = new ArrayList<Object[]>();
		for (Partido p : club.getGestorCompetencias().getPartidos()) {
			if (p instanceof PartidoPractica) {
				PartidoPractica pp = (PartidoPractica) p;
				if (pp.getJugadores().contains(socio)) {
					partidos.add(pp);
					String ladoB = logins(pp.getLadoB());
					if (pp.getRival() != null) {
						ladoB += " (rival: " + pp.getRival().getLogin() + ")";
					}
					filas.add(new Object[] { pp.getFecha().toString(), pp.getDisciplina().getNombre(),
							pp.getModalidad(), logins(pp.getLadoA()), ladoB,
							pp.tieneMarcador() ? pp.getMarcador() : "pendiente" });
				}
			}
		}
		tablaPartidos.setDatos(filas);
	}

	private String logins(List<Socio> socios) {
		StringBuilder texto = new StringBuilder();
		for (Socio s : socios) {
			if (texto.length() > 0) {
				texto.append(", ");
			}
			texto.append(s.getLogin());
		}
		return texto.toString();
	}

	private PartidoPractica seleccionado() {
		int fila = tablaPartidos.filaSeleccionada();
		return fila < 0 ? null : partidos.get(fila);
	}

	private void programar() {
		List<DisciplinaIndividual> disciplinas = club.getGestorReservas().getDisciplinas();
		String[] nombres = new String[disciplinas.size()];
		for (int i = 0; i < nombres.length; i++) {
			nombres[i] = disciplinas.get(i).getNombre();
		}
		Formulario f = new Formulario(this, "Programar partido de practica");
		f.agregarOpciones("Disciplina", nombres);
		f.agregarOpciones("Modalidad", new String[] { Instalacion.SENCILLOS, Instalacion.DOBLES });
		f.agregarTexto("Fecha (AAAA-MM-DD)");
		f.agregarTexto("Logins de los demas (separados por coma)");
		if (!f.mostrar()) {
			return;
		}
		try {
			List<String> otros = new ArrayList<String>();
			for (String login : f.valor(3).split(",")) {
				if (!login.trim().isEmpty()) {
					otros.add(login.trim());
				}
			}
			club.getGestorCompetencias().crearPartidoPractica(socio, f.valor(0), f.valor(1), leerFecha(f.valor(2)),
					otros);
			Mensajes.info(this, "Partido de practica programado");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void registrarResultado() {
		PartidoPractica p = seleccionado();
		if (p == null) {
			Mensajes.error(this, new Exception("Selecciona un partido de la tabla"));
			return;
		}
		Formulario f = new Formulario(this, "Registrar resultado");
		f.agregarNumero("Marcador lado A (" + logins(p.getLadoA()) + ")");
		f.agregarNumero("Marcador lado B (" + logins(p.getLadoB()) + ")");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorCompetencias().registrarResultadoPractica(socio, p, f.entero(0), f.entero(1));
			Mensajes.info(this, "Resultado registrado y ranking actualizado");
			cargarDatos();
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private void agregarEstadistica() {
		PartidoPractica p = seleccionado();
		if (p == null) {
			Mensajes.error(this, new Exception("Selecciona un partido de la tabla"));
			return;
		}
		boolean mesa = Texto.iguales(p.getDisciplina().getNombre(), "Tenis de mesa");
		Formulario f = new Formulario(this, "Agregar estadistica");
		f.agregarTexto("Login del jugador");
		f.agregarNumero("Sets ganados");
		if (mesa) {
			f.agregarNumero("Puntos totales");
		} else {
			f.agregarNumero("Games ganados");
			f.agregarNumero("Aces");
			f.agregarNumero("Errores no forzados");
		}
		if (!f.mostrar()) {
			return;
		}
		try {
			Usuario u = club.getGestorUsuarios().getUsuarios().get(f.valor(0));
			if (!(u instanceof Socio)) {
				throw new Exception("No existe un socio con login '" + f.valor(0) + "'");
			}
			Estadistica e;
			if (mesa) {
				e = new EstadisticaTenisMesa((Socio) u, p, f.entero(1), f.entero(2));
			} else {
				e = new EstadisticaTenisPadel((Socio) u, p, f.entero(1), f.entero(2), f.entero(3), f.entero(4));
			}
			club.getGestorCompetencias().registrarEstadistica(socio, p, e);
			Mensajes.info(this, "Estadistica registrada");
		} catch (Exception ex) {
			Mensajes.error(this, ex);
		}
	}

	private LocalDate leerFecha(String texto) throws Exception {
		try {
			return LocalDate.parse(texto);
		} catch (DateTimeParseException e) {
			throw new Exception("La fecha debe tener el formato AAAA-MM-DD");
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(ACTUALIZAR)) {
			cargarDatos();
		} else if (comando.equals(PROGRAMAR)) {
			programar();
		} else if (comando.equals(RESULTADO)) {
			registrarResultado();
		} else if (comando.equals(ESTADISTICA)) {
			agregarEstadistica();
		}
	}
}