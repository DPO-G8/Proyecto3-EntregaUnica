package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import controlador.GestorTorneos;
import logica.usuarios.Administrador;
import logica.usuarios.Empleado;
import logica.usuarios.SolicitudCambioTurno;
import logica.usuarios.Turno;
import logica.usuarios.Usuario;

public class PanelTurnosAdmin extends JPanel {

    private static final long serialVersionUID = 1L;

    private Club club;
    private Administrador administrador;
    private TablaPanel tablaTurnos;
    private TablaPanel tablaSolicitudes;
    private List<SolicitudCambioTurno> pendientes;

    public PanelTurnosAdmin(Club club, Administrador administrador) {
        this.club = club;
        this.administrador = administrador;
        this.pendientes = new ArrayList<SolicitudCambioTurno>();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // NORTH
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(new JLabel("Turnos"), BorderLayout.WEST);
        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.addActionListener(e -> actualizar());
        norte.add(botonActualizar, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);

        // CENTER
        tablaTurnos = new TablaPanel(new String[] { "Empleado", "Dia", "Hora inicio", "Hora fin" });
        tablaSolicitudes = new TablaPanel(new String[] { "Turno", "Fecha solicitada", "Hora inicio", "Hora fin" });
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(new JLabel("Turnos empleados"), BorderLayout.NORTH);
        arriba.add(tablaTurnos, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(new JLabel("Solicitudes pendientes"), BorderLayout.NORTH);
        abajo.add(tablaSolicitudes, BorderLayout.CENTER);
        JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));
        centro.add(arriba);
        centro.add(abajo);
        add(centro, BorderLayout.CENTER);

        // SOUTH
        JPanel sur = new JPanel(new FlowLayout());
        JButton botonAsignar = new JButton("Asignar turno");
        JButton botonAprobar = new JButton("Aprobar");
        JButton botonRechazar = new JButton("Rechazar");
        botonAsignar.addActionListener(e -> asignarTurno());
        botonAprobar.addActionListener(e -> resolver(true));
        botonRechazar.addActionListener(e -> resolver(false));
        sur.add(botonAsignar);
        sur.add(botonAprobar);
        sur.add(botonRechazar);
        add(sur, BorderLayout.SOUTH);
        
        actualizar();
    }
    
    private void actualizar() {
    	cargarTurnos();
    	cargarSolicitudes();
    }
    
    private void cargarTurnos() {
        List<Object[]> filas = new ArrayList<Object[]>();
        for (Usuario u : club.getGestorUsuarios().getUsuarios().values()) {
            if (u instanceof Empleado) {
                Empleado empleado = (Empleado) u;
                for (Turno t : empleado.getTurnos()) {
                    filas.add(new Object[] { empleado.getLogin(), t.getDia(),t.getHoraInicio().toString(), t.getHoraFin().toString() });
                }
            }
        }
        tablaTurnos.setDatos(filas);
    }

    private void cargarSolicitudes() {
        pendientes = club.getGestorTurnos().pendientes();
        List<Object[]> filas = new ArrayList<Object[]>();
        for (SolicitudCambioTurno s : pendientes) {
            Turno t = s.getTurno();
            String turno = t.getDia() + " " + t.getHoraInicio() + "-" + t.getHoraFin();
            filas.add(new Object[] { turno, s.getFechaSolicitada().toString(),s.getHoraInicio().toString(), s.getHoraFin().toString() });
        }
        tablaSolicitudes.setDatos(filas);
    }
    
    
    //Creación dialogo para asignar el turno
    private void asignarTurno() {
        Formulario f = new Formulario(this, "Asignar turno");
        f.agregarTexto("Login empleado");
        f.agregarOpciones("Dia", GestorTorneos.DIAS);
        f.agregarTexto("Hora inicio (HH:MM)");
        f.agregarTexto("Hora fin (HH:MM)");
        if (!f.mostrar()) {
            return;
        }
        try {
            LocalTime inicio = LocalTime.parse(f.valor(2));
            LocalTime fin = LocalTime.parse(f.valor(3));
            club.getGestorTurnos().asignarTurno(administrador, f.valor(0), f.valor(1), inicio, fin);
            Mensajes.info(this, "Turno asignado");
            actualizar();
        } catch (DateTimeParseException e) {
            Mensajes.error(this, new Exception("Las horas deben tener formato HH:MM, por ejemplo 08:00"));
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    private void resolver(boolean aprobar) {
        int fila = tablaSolicitudes.filaSeleccionada();
        if (fila < 0) {
            Mensajes.error(this, new Exception("Seleccione una solicitud de la tabla"));
            return;
        }
        try {
            club.getGestorTurnos().resolver(administrador, pendientes.get(fila), aprobar);
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
        actualizar();
    }
}