package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;


import consola.Login;
import controlador.Club;
import logica.usuarios.Usuario;
import logica.usuarios.Administrador;
import logica.usuarios.Socio;
import logica.usuarios.Empleado;
import logica.usuarios.Entrenador;
import persistencia.RepositorioJSON;


public class VentanaLogin extends JFrame{
	private static final long serialVersionUID = 1L;
	private Club club;
	private int intentosRestantes;
	
	private JTextField campoUsuario;
	private JPasswordField campoContra;
	private JLabel etiquetaIntentos;
	private JButton botonIngresar;
	
	public VentanaLogin(Club club) {
		this.club = club;
		this.intentosRestantes = Login.INTENTOS;
		setTitle("Club Deportivo Seneca - Login");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLayout(new BorderLayout(10,10));
		setSize(400,200);
		setLocationRelativeTo(null);
		
		//NORTH: Incluye etiquetas de bienvenida dentro un GridLayout (2x1)
		JPanel norte = new JPanel(new GridLayout(2,1));
		norte.add(new JLabel("Bienvenido al Club Deportivo Seneca", SwingConstants.CENTER));
		norte.add(new JLabel("Ingresa tu usuario y contraseña", SwingConstants.CENTER));
		add(norte,BorderLayout.NORTH);
		
		//CENTER: Incluye el formulario para introducir usuario y contraseña dentro un GridLayout(2x2)
		JPanel centro = new JPanel(new GridLayout(2, 2, 5, 10));
        campoUsuario = new JTextField();
        campoContra = new JPasswordField();
        centro.add(new JLabel("Usuario"));
        centro.add(campoUsuario);
        centro.add(new JLabel("Contraseña"));
        centro.add(campoContra);
        add(centro, BorderLayout.CENTER);
     
        // SOUTH: Etiqueta intentos y boton para ingresar dentro de un GridLayout (2x1)
        JPanel sur = new JPanel(new GridLayout(2, 1, 5, 5));
        etiquetaIntentos = new JLabel("", SwingConstants.CENTER);
        botonIngresar = new JButton("Ingresar");
        botonIngresar.addActionListener(e -> ingresar());
        sur.add(etiquetaIntentos);
        sur.add(botonIngresar);
        add(sur, BorderLayout.SOUTH);
	}
	
	private void ingresar() {
		String login = campoUsuario.getText().trim();
		String password = new String(campoContra.getPassword());
		try {
			Usuario usuario = club.getGestorUsuarios().autenticar(login, password);
			dispose();
			abrirVentanaRol(usuario);
		} catch (Exception e) {
			intentosRestantes--;
			etiquetaIntentos.setForeground(Color.red);
			if (intentosRestantes>0) {
				etiquetaIntentos.setText(e.getMessage()+ ". Te quedan "+ intentosRestantes + " intentos.");
			}else {
				etiquetaIntentos.setText("Demasiados intentos fallidos");
				botonIngresar.setEnabled(false);
			}
			campoContra.setText("");
			
		}
		
	}
	private void abrirVentanaRol(Usuario usuario) {
		if (usuario instanceof Administrador){
			new VentanaAdministrador(club,(Administrador) usuario).setVisible(true);
		}else if (usuario instanceof Socio){
			new VentanaSocio(club,(Socio) usuario).setVisible(true);
		}else if (usuario instanceof Entrenador){
			new VentanaEntrenador(club,(Entrenador) usuario).setVisible(true);
		}else if (usuario instanceof Empleado){
			new VentanaEmpleado(club,(Empleado) usuario).setVisible(true);
		}
	}
	public static void main(String[] args) {
		try {
			Club club = new Club(new RepositorioJSON("datos"));
			SwingUtilities.invokeLater(()-> new VentanaLogin(club).setVisible(true));
		}catch (Exception e) {
			JOptionPane.showMessageDialog(null,"No se pudieron cargar los datos: " + e.getMessage());
		}
	}

}
