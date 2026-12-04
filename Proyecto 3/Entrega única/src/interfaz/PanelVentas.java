package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import controlador.Club;
import logica.tienda.Venta;
import logica.usuarios.Administrador;
import logica.tienda.VentaTienda;


public class PanelVentas extends JPanel {
	
	private static final long serialVersionUID = 1L;
	private Club club;
	private Administrador administrador;
	private boolean filtrado;
	private JLabel etiquetaTitulo;
	private JButton botonActualizar;
	private JComboBox<String> comboRubro;
	private JTextField textoDesde;
	private JTextField textoHasta;
	private JButton botonConsultar;
	private JButton botonVerTodo;
	private TablaPanel tablaVentas;
	private JLabel etiquetaTotal;
	
	public PanelVentas (Club club, Administrador administrador) {
		this.club = club;
		this.administrador = administrador;
		this.filtrado = false;
		
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
		//NORTH
		JPanel norte = new JPanel(new BorderLayout());
		etiquetaTitulo = new JLabel("Ventas");
		botonActualizar = new JButton("Actualizar");
		botonActualizar.addActionListener(e -> actualizar());
		norte.add(etiquetaTitulo, BorderLayout.WEST);
		norte.add(botonActualizar, BorderLayout.EAST);
		add(norte, BorderLayout.NORTH);
		
		//CENTER
		JPanel centro = new JPanel(new BorderLayout(10, 10));
		JPanel filtros = new JPanel(new GridLayout(2, 5, 8, 4));
		comboRubro = new JComboBox<String>(new String[] { "TIENDA", "CAFETERIA" });
		textoDesde = new JTextField();
		textoHasta = new JTextField();
		botonConsultar = new JButton("Consultar");
		botonConsultar.addActionListener(e -> consultar());
		botonVerTodo = new JButton("Ver todo");
		botonVerTodo.addActionListener(e -> verTodo());
		filtros.add(new JLabel("Rubro"));
		filtros.add(new JLabel("Desde (AAAA-MM-DD)"));
		filtros.add(new JLabel("Hasta (AAAA-MM-DD)"));
		filtros.add(new JLabel(""));
		filtros.add(new JLabel(""));
		filtros.add(comboRubro);
		filtros.add(textoDesde);
		filtros.add(textoHasta);
		filtros.add(botonConsultar);
		filtros.add(botonVerTodo);
		centro.add(filtros, BorderLayout.NORTH);

		tablaVentas = new TablaPanel(new String[] { "Fecha", "Rubro", "Comprador", "Total" });
		centro.add(tablaVentas, BorderLayout.CENTER);

		etiquetaTotal = new JLabel("Total: $0 en 0 ventas");
		centro.add(etiquetaTotal, BorderLayout.SOUTH);

		add(centro, BorderLayout.CENTER);

		verTodo();
		
	}
	
	private void actualizar() {
		if(filtrado) {
			consultar();
		}else {
			verTodo();
		}
	}
	
	private void verTodo() {
		try {
			filtrado = false;
			mostrar(club.getGestorVentas().consultarVentas(administrador));
		}catch (Exception e) {
			Mensajes.error(this, e);
		}
	}
	
	private LocalDate leerFecha(JTextField campo, String nombre) throws Exception{
		try {
			return LocalDate.parse(campo.getText().trim());
		}catch (Exception e) {
			throw new Exception("La fecha \"" + nombre + "\" debe tener el formato AAAA-MM-DD (por ejemplo 2026-12-04)");
		}
	}
	
	private void consultar() {
		try {
			String rubro = (String) comboRubro.getSelectedItem();
			LocalDate inicio = leerFecha(textoDesde, "Desde");
			LocalDate fin = leerFecha(textoHasta,"Hasta");
			filtrado = true;
			mostrar(club.getGestorVentas().ventasPorRubro(administrador, rubro, inicio, fin));
		}catch (Exception e) {
			Mensajes.error(this, e);
		}
	}
	private void mostrar(List<Venta> ventas) {
		List<Object[]> filas = new ArrayList<Object[]>();
		double total = 0;
		for (Venta v : ventas) {
			String rubro;
			if (v instanceof VentaTienda) {
				rubro = "Tienda";
			}else {
				rubro = "Cafeteria";
			}
			double valorVenta = v.calcularTotal();
			String valorTexto = "$" + String.format("%,.0f", valorVenta);
			filas.add(new Object[] { v.getFecha().toLocalDate(), rubro, v.getComprador().getLogin(), valorTexto });
			total += valorVenta;
		}
		tablaVentas.setDatos(filas);
		String totalTexto = "$" + String.format("%,.0f", total);
		etiquetaTotal.setText("Total: " + totalTexto + " en " + ventas.size() + " ventas");
	}
	
}
