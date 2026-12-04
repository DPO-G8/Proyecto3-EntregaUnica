package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import logica.deportes.DisciplinaIndividual;
import logica.deportes.Instalacion;
import logica.deportes.Reserva;
import logica.usuarios.Socio;

public class PanelReservas extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String RESERVAR = "Reservar";

	private Club club;
	private Socio socio;

	private TablaPanel tablaInstalaciones;
	private TablaPanel tablaReservas;
	private JLabel valorInstalacion;

	public PanelReservas(Club club, Socio socio) {
		this.club = club;
		this.socio = socio;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Reservas");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		JButton actualizar = new JButton("Actualizar");
		actualizar.setActionCommand(ACTUALIZAR);
		actualizar.addActionListener(this);
		norte.add(actualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));

		JPanel bloqueInstalaciones = new JPanel(new BorderLayout(5, 5));
		bloqueInstalaciones.add(new JLabel("Instalaciones"), BorderLayout.NORTH);
		tablaInstalaciones = new TablaPanel(new String[] { "Id", "Nombre", "Tipo", "Cap.", "Techada" });
		tablaInstalaciones.anchoColumna(0, 40);
		tablaInstalaciones.anchoColumna(1, 200);
		tablaInstalaciones.anchoColumna(3, 50);
		tablaInstalaciones.alSeleccionar(e -> mostrarSeleccion());
		bloqueInstalaciones.add(tablaInstalaciones, BorderLayout.CENTER);
		centro.add(bloqueInstalaciones);

		JPanel bloqueReservas = new JPanel(new BorderLayout(5, 5));
		bloqueReservas.add(new JLabel("Mis reservas"), BorderLayout.NORTH);
		tablaReservas = new TablaPanel(new String[] { "Instalacion", "Fecha", "Inicio", "Fin", "Modalidad", "Jug." });
		tablaReservas.anchoColumna(0, 160);
		tablaReservas.anchoColumna(5, 50);
		bloqueReservas.add(tablaReservas, BorderLayout.CENTER);
		centro.add(bloqueReservas);

		add(centro, BorderLayout.CENTER);

		JPanel este = new JPanel(new BorderLayout());
		JPanel datos = new JPanel(new GridLayout(0, 1, 5, 10));
		datos.add(new JLabel("Instalacion seleccionada"));
		valorInstalacion = new JLabel(" ");
		valorInstalacion.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY),
				BorderFactory.createEmptyBorder(2, 8, 2, 8)));
		datos.add(valorInstalacion);
		JButton reservar = new JButton("Reservar");
		reservar.setActionCommand(RESERVAR);
		reservar.addActionListener(this);
		datos.add(reservar);
		este.add(datos, BorderLayout.NORTH);
		este.setPreferredSize(new Dimension(190, 0));
		add(este, BorderLayout.EAST);

		cargarDatos();
	}

	private void cargarDatos() {
		List<Object[]> filasInstalaciones = new ArrayList<Object[]>();
		List<Object[]> filasReservas = new ArrayList<Object[]>();
		for (DisciplinaIndividual d : club.getGestorReservas().getDisciplinas()) {
			for (Instalacion i : d.getInstalaciones()) {
				filasInstalaciones.add(new Object[] { i.getId(), i.getNombre(), i.getTipoCancha(), i.getCapacidad(),
						i.isTechada() ? "Si" : "No" });
				for (Reserva r : i.getReservas()) {
					if (r.getSocio().getLogin().equals(socio.getLogin())) {
						filasReservas.add(new Object[] { i.getNombre(), r.getFecha().toString(),
								r.getHoraInicio().toString(), r.getHoraFin().toString(), r.getModalidad(),
								r.getCantidadJugadores() });
					}
				}
			}
		}
		tablaInstalaciones.setDatos(filasInstalaciones);
		tablaReservas.setDatos(filasReservas);
		valorInstalacion.setText(" ");
	}

	private void mostrarSeleccion() {
		Object nombre = tablaInstalaciones.valorSeleccionado(1);
		valorInstalacion.setText(nombre == null ? " " : nombre.toString());
	}

		private void reservar() {
		Object id = tablaInstalaciones.valorSeleccionado(0);
		if (id == null) {
			Mensajes.error(this, new Exception("Selecciona una instalacion de la tabla"));
			return;
		}
		String nombre = tablaInstalaciones.valorSeleccionado(1).toString();
		String tipo = tablaInstalaciones.valorSeleccionado(2).toString();
		Formulario f = new Formulario(this, "Reservar " + nombre);
		f.agregarTexto("Fecha (AAAA-MM-DD)");
		f.agregarTexto("Hora inicio (HH:mm)");
		f.agregarTexto("Hora fin (HH:mm)");
		if (tipo.equalsIgnoreCase("Padel")) {
			f.agregarOpciones("Modalidad", new String[] { Instalacion.DOBLES });
		} else {
			f.agregarOpciones("Modalidad", new String[] { Instalacion.SENCILLOS, Instalacion.DOBLES });
		}
		if (!f.mostrar()) {
			return;
		}
		try {
			LocalDate fecha = leerFecha(f.valor(0));
			LocalTime inicio = leerHora(f.valor(1));
			LocalTime fin = leerHora(f.valor(2));
			String modalidad = f.valor(3);
			int jugadores = modalidad.equals(Instalacion.SENCILLOS) ? 2 : 4;
			Reserva r = club.getGestorReservas().reservar(socio, ((Number) id).intValue(), fecha, inicio, fin,
					jugadores, modalidad);
			Mensajes.info(this, "Reserva registrada en " + nombre + " el " + r.getFecha());
			cargarDatos();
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

	private LocalTime leerHora(String texto) throws Exception {
		try {
			return LocalTime.parse(texto);
		} catch (DateTimeParseException e) {
			throw new Exception("La hora debe tener el formato HH:mm");
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(ACTUALIZAR)) {
			cargarDatos();
		} else if (e.getActionCommand().equals(RESERVAR)) {
			reservar();
		}
	}
}