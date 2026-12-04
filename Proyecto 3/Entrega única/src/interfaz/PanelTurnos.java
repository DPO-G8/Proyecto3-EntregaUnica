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
import logica.usuarios.Empleado;
import logica.usuarios.SolicitudCambioTurno;
import logica.usuarios.Turno;

public class PanelTurnos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACTUALIZAR = "Actualizar";
	private static final String SOLICITAR = "Solicitar";

	private Club club;
	private Empleado empleado;

	private TablaPanel tablaTurnos;
	private TablaPanel tablaSolicitudes;
	private JLabel valorTurno;

	public PanelTurnos(Club club, Empleado empleado) {
		this.club = club;
		this.empleado = empleado;

		setLayout(new BorderLayout(10, 10));

		JPanel norte = new JPanel(new BorderLayout());
		JLabel titulo = new JLabel("Turnos");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
		norte.add(titulo, BorderLayout.WEST);
		JButton actualizar = new JButton("Actualizar");
		actualizar.setActionCommand(ACTUALIZAR);
		actualizar.addActionListener(this);
		norte.add(actualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));

		JPanel bloqueTurnos = new JPanel(new BorderLayout(5, 5));
		bloqueTurnos.add(new JLabel("Mis turnos"), BorderLayout.NORTH);
		tablaTurnos = new TablaPanel(new String[] { "Dia", "Inicio", "Fin" });
		tablaTurnos.alSeleccionar(e -> mostrarSeleccion());
		bloqueTurnos.add(tablaTurnos, BorderLayout.CENTER);
		centro.add(bloqueTurnos);

		JPanel bloqueSolicitudes = new JPanel(new BorderLayout(5, 5));
		bloqueSolicitudes.add(new JLabel("Mis solicitudes de cambio"), BorderLayout.NORTH);
		tablaSolicitudes = new TablaPanel(new String[] { "Turno", "Fecha", "Inicio", "Fin", "Estado" });
		tablaSolicitudes.anchoColumna(0, 170);
		bloqueSolicitudes.add(tablaSolicitudes, BorderLayout.CENTER);
		centro.add(bloqueSolicitudes);

		add(centro, BorderLayout.CENTER);

		JPanel este = new JPanel(new BorderLayout());
		JPanel datos = new JPanel(new GridLayout(0, 1, 5, 10));
		datos.add(new JLabel("Turno seleccionado"));
		valorTurno = new JLabel(" ");
		valorTurno.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY),
				BorderFactory.createEmptyBorder(2, 8, 2, 8)));
		datos.add(valorTurno);
		JButton solicitar = new JButton("Solicitar cambio");
		solicitar.setActionCommand(SOLICITAR);
		solicitar.addActionListener(this);
		datos.add(solicitar);
		este.add(datos, BorderLayout.NORTH);
		este.setPreferredSize(new Dimension(190, 0));
		add(este, BorderLayout.EAST);

		cargarDatos();
	}

	private String texto(Turno t) {
		return t.getDia() + " " + t.getHoraInicio() + "-" + t.getHoraFin();
	}

	private void cargarDatos() {
		List<Object[]> filasTurnos = new ArrayList<Object[]>();
		for (Turno t : empleado.getTurnos()) {
			filasTurnos.add(new Object[] { t.getDia(), t.getHoraInicio().toString(), t.getHoraFin().toString() });
		}
		tablaTurnos.setDatos(filasTurnos);

		List<Object[]> filasSolicitudes = new ArrayList<Object[]>();
		for (SolicitudCambioTurno s : empleado.getSolicitudes()) {
			filasSolicitudes.add(new Object[] { texto(s.getTurno()), s.getFechaSolicitada().toString(),
					s.getHoraInicio().toString(), s.getHoraFin().toString(), s.getEstado() });
		}
		tablaSolicitudes.setDatos(filasSolicitudes);
		valorTurno.setText(" ");
	}

	private void mostrarSeleccion() {
		int fila = tablaTurnos.filaSeleccionada();
		valorTurno.setText(fila < 0 ? " " : texto(empleado.getTurnos().get(fila)));
	}

	private void solicitar() {
		int indice = tablaTurnos.filaSeleccionada();
		if (indice < 0) {
			Mensajes.error(this, new Exception("Selecciona un turno de la tabla"));
			return;
		}
		Formulario f = new Formulario(this, "Solicitar cambio de " + texto(empleado.getTurnos().get(indice)));
		f.agregarTexto("Fecha solicitada (AAAA-MM-DD)");
		f.agregarTexto("Hora inicio (HH:mm)");
		f.agregarTexto("Hora fin (HH:mm)");
		if (!f.mostrar()) {
			return;
		}
		try {
			club.getGestorTurnos().solicitarCambio(empleado, indice, leerFecha(f.valor(0)), leerHora(f.valor(1)),
					leerHora(f.valor(2)));
			Mensajes.info(this, "Solicitud enviada, queda PENDIENTE");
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
		} else if (e.getActionCommand().equals(SOLICITAR)) {
			solicitar();
		}
	}
}