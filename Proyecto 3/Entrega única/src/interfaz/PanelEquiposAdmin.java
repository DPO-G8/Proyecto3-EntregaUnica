package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controlador.Club;
import controlador.GestorTorneos;
import logica.deportes.DeporteConjunto;
import logica.deportes.Equipo;
import logica.deportes.InscripcionEquipo;
import logica.usuarios.Administrador;

public class PanelEquiposAdmin extends JPanel {
    private static final long serialVersionUID = 1L;
    private Club club;
    private Administrador administrador;
    private TablaPanel tablaEquipos;
    private TablaPanel tablaPlantilla;
    private List<Equipo> equipos;
    private List<InscripcionEquipo> plantilla;

    public PanelEquiposAdmin(Club club, Administrador administrador) {
        this.club = club;
        this.administrador = administrador;
        this.equipos = new ArrayList<Equipo>();
        this.plantilla = new ArrayList<InscripcionEquipo>();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // NORTH
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(new JLabel("Equipos y jugadores"), BorderLayout.WEST);
        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.addActionListener(e -> actualizar());
        norte.add(botonActualizar, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);

        // CENTER:
        tablaEquipos = new TablaPanel(new String[] { "Nombre", "Deporte", "Categoria", "Jugadores" });
        tablaPlantilla = new TablaPanel(new String[] { "Camiseta", "Socio", "Posicion" });
        tablaEquipos.alSeleccionar(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarPlantilla();
            }
        });
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(new JLabel("Equipos"), BorderLayout.NORTH);
        arriba.add(tablaEquipos, BorderLayout.CENTER);
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(new JLabel("Plantilla del equipo seleccionado"), BorderLayout.NORTH);
        abajo.add(tablaPlantilla, BorderLayout.CENTER);
        JPanel centro = new JPanel(new GridLayout(2, 1, 10, 10));
        centro.add(arriba);
        centro.add(abajo);
        add(centro, BorderLayout.CENTER);

        // SOUTH
        JPanel sur = new JPanel(new FlowLayout());
        JButton botonCrear = new JButton("Crear equipo");
        JButton botonEliminar = new JButton("Eliminar equipo");
        JButton botonAgregar = new JButton("Agregar jugador");
        JButton botonQuitar = new JButton("Quitar jugador");
        JButton botonSocio = new JButton("Registrar socio");
        botonCrear.addActionListener(e -> crearEquipo());
        botonEliminar.addActionListener(e -> eliminarEquipo());
        botonAgregar.addActionListener(e -> agregarJugador());
        botonQuitar.addActionListener(e -> quitarJugador());
        botonSocio.addActionListener(e -> registrarSocio());
        sur.add(botonCrear);
        sur.add(botonEliminar);
        sur.add(botonAgregar);
        sur.add(botonQuitar);
        sur.add(botonSocio);
        add(sur, BorderLayout.SOUTH);

        actualizar();
    }
    private void actualizar() {
        equipos = new ArrayList<Equipo>();
        List<Object[]> filas = new ArrayList<Object[]>();
        for (DeporteConjunto d : club.getGestorEquipos().getDeportes()) {
            for (Equipo equipo : d.getEquipos()) {
                equipos.add(equipo);
                filas.add(new Object[] { equipo.getNombre(), d.getNombre(), equipo.getCategoria(),equipo.getPlantilla().size() + "/" + equipo.getCupoMaximo() });
            }
        }
        tablaEquipos.setDatos(filas);
        cargarPlantilla();
    }
    
    private void cargarPlantilla() {
        plantilla = new ArrayList<InscripcionEquipo>();
        int fila = tablaEquipos.filaSeleccionada();
        if (fila >= 0) {
            plantilla = equipos.get(fila).getPlantilla();
        }
        List<Object[]> filas = new ArrayList<Object[]>();
        for (InscripcionEquipo i : plantilla) {
            filas.add(new Object[] { i.getNumeroCamiseta(), i.getSocio().getLogin(), i.getPosicion() });
        }
        tablaPlantilla.setDatos(filas);
    }
    
    private Equipo equipoSeleccionado() throws Exception {
        int fila = tablaEquipos.filaSeleccionada();
        if (fila < 0) {
            throw new Exception("Seleccione un equipo de la tabla");
        }
        return equipos.get(fila);
    }
    
    //Dialogo para crear un equipo
    private void crearEquipo() {
        List<DeporteConjunto> deportes = club.getGestorEquipos().getDeportes();
        String[] nombresDeportes = new String[deportes.size()];
        for (int i = 0; i < nombresDeportes.length; i++) {
            nombresDeportes[i] = deportes.get(i).getNombre();
        }

        Formulario f = new Formulario(this, "Crear equipo");
        f.agregarOpciones("Deporte", nombresDeportes);
        f.agregarTexto("Nombre");
        f.agregarOpciones("Categoria", GestorTorneos.CATEGORIAS);
        f.agregarNumero("Cupo maximo");
        f.agregarTexto("Login entrenador");
        if (!f.mostrar()) {
            return;
        }
        try {
            club.getGestorEquipos().crearEquipo(administrador, f.valor(0), f.valor(1), f.valor(2), f.entero(3),f.valor(4));
            Mensajes.info(this, "Equipo creado");
            actualizar();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    //Dialogo con option pane para confirmar la eliminación de un equipo
    private void eliminarEquipo() {
        try {
            Equipo equipo = equipoSeleccionado();
            if (!Mensajes.confirmar(this, "Desea eliminar el equipo " + equipo.getNombre() + "?")) {
                return;
            }
            club.getGestorEquipos().eliminarEquipo(administrador, equipo.getNombre());
            actualizar();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    //Dialogo para agregar jugador
    private void agregarJugador() {
        try {
            Equipo equipo = equipoSeleccionado();
            Formulario f = new Formulario(this, "Agregar jugador");
            f.agregarTexto("Login socio");
            f.agregarTexto("Posicion");
            f.agregarNumero("Numero camiseta");
            if (!f.mostrar()) {
                return;
            }
            club.getGestorEquipos().agregarJugador(administrador, equipo.getNombre(), f.valor(0), f.valor(1),f.entero(2));
            actualizar();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    //Option Pane de confirmación de elecciones
    
    private void quitarJugador() {
        try {
            Equipo equipo = equipoSeleccionado();
            int fila = tablaPlantilla.filaSeleccionada();
            if (fila < 0) {
                throw new Exception("Seleccione un jugador de la plantilla");
            }
            String login = plantilla.get(fila).getSocio().getLogin();
            if (!Mensajes.confirmar(this, "Desea quitar a " + login + " del equipo " + equipo.getNombre() + "?")) {
                return;
            }
            club.getGestorEquipos().quitarJugador(administrador, equipo.getNombre(), login);
            actualizar();
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
    
    //Dialogo para registrar un socio

    private void registrarSocio() {
        Formulario f = new Formulario(this, "Registrar socio");
        f.agregarTexto("Login");
        f.agregarClave("Contrasena");
        f.agregarNumero("Edad");
        if (!f.mostrar()) {
            return;
        }
        try {
            club.getGestorUsuarios().registrarSocio(f.valor(0), f.valor(1), f.entero(2));
            Mensajes.info(this, "Socio registrado");
        } catch (Exception e) {
            Mensajes.error(this, e);
        }
    }
}