package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
/**
 * Dialogo de formulario reutilizable. Los campos se agregan uno por uno con agregarTexto,
 * agregarNumero, agregarClave o agregarOpciones, y se muestra con mostrar().
 * Se apoyo sobre la IAG para crear este archivo.
 */
 
 public class Formulario extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static final String ACEPTAR = "Aceptar";
	private static final String CANCELAR = "Cancelar";

	private Component padre;
	private boolean aceptado;
	private List<String> etiquetas;
	private List<JComponent> campos;

	private JPanel panelCampos;
	private JButton botonAceptar;
	private JButton botonCancelar;

	public Formulario(Component padre, String titulo) {
		super(padre == null ? null : SwingUtilities.getWindowAncestor(padre), titulo, ModalityType.APPLICATION_MODAL);
		this.padre = padre;
		this.aceptado = false;
		this.etiquetas = new ArrayList<String>();
		this.campos = new ArrayList<JComponent>();

		setLayout(new BorderLayout(10, 10));

		// CENTER: etiquetas y campos. Las filas se agregan al llamar agregarXxx().
		panelCampos = new JPanel(new GridLayout(0, 2, 8, 8));
		panelCampos.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
		add(panelCampos, BorderLayout.CENTER);

		// SOUTH: botones
		JPanel panelBotones = new JPanel(new FlowLayout());
		botonAceptar = new JButton(ACEPTAR);
		botonAceptar.setActionCommand(ACEPTAR);
		botonAceptar.addActionListener(this);
		botonCancelar = new JButton(CANCELAR);
		botonCancelar.setActionCommand(CANCELAR);
		botonCancelar.addActionListener(this);
		panelBotones.add(botonAceptar);
		panelBotones.add(botonCancelar);
		add(panelBotones, BorderLayout.SOUTH);

		getRootPane().setDefaultButton(botonAceptar);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
	}

	// ---------------------------------------------------------------- campos

	public void agregarTexto(String etiqueta) {
		agregar(etiqueta, new JTextField(18));
	}

	public void agregarClave(String etiqueta) {
		agregar(etiqueta, new JPasswordField(18));
	}

	/** Campo de texto del que luego se lee un numero con entero(i) o decimal(i). */
	public void agregarNumero(String etiqueta) {
		agregar(etiqueta, new JTextField(18));
	}

	public void agregarOpciones(String etiqueta, String[] opciones) {
		agregar(etiqueta, new JComboBox<String>(opciones));
	}

	private void agregar(String etiqueta, JComponent campo) {
		etiquetas.add(etiqueta);
		campos.add(campo);
		panelCampos.add(new JLabel(etiqueta));
		panelCampos.add(campo);
	}

	// ---------------------------------------------------------------- uso

	/** Muestra el dialogo (bloquea hasta que se cierre). Devuelve true si el usuario pulso Aceptar. */
	public boolean mostrar() {
		pack();
		setLocationRelativeTo(padre);
		setVisible(true);
		return aceptado;
	}

	/** Texto del campo i (o la opcion elegida), sin espacios a los lados. */
	public String valor(int i) {
		JComponent campo = campos.get(i);
		if (campo instanceof JPasswordField) {
			return new String(((JPasswordField) campo).getPassword());
		}
		if (campo instanceof JTextField) {
			return ((JTextField) campo).getText().trim();
		}
		Object elegido = ((JComboBox<?>) campo).getSelectedItem();
		return elegido == null ? "" : elegido.toString();
	}

	public int entero(int i) throws Exception {
		try {
			return Integer.parseInt(valor(i));
		} catch (NumberFormatException e) {
			throw new Exception("\"" + etiquetas.get(i) + "\" debe ser un numero entero");
		}
	}

	public double decimal(int i) throws Exception {
		try {
			return Double.parseDouble(valor(i).replace(',', '.'));
		} catch (NumberFormatException e) {
			throw new Exception("\"" + etiquetas.get(i) + "\" debe ser un numero");
		}
	}

	// ---------------------------------------------------------------- eventos

	@Override
	public void actionPerformed(ActionEvent e) {
		if (ACEPTAR.equals(e.getActionCommand())) {
			aceptado = true;
		}
		dispose();
	}
}
