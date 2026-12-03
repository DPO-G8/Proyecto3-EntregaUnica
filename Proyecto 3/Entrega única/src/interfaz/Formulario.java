package interfaz;

import java.awt.Component;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Dialogo de formulario reutilizable. Se arma encadenando campos y se muestra con mostrar().
 * Se apoyo sobre la IAG para crear este archivo.**/
 
public class Formulario {

	private final String titulo;
	private final List<String> etiquetas = new ArrayList<String>();
	private final List<JComponent> campos = new ArrayList<JComponent>();

	public Formulario(String titulo) {
		this.titulo = titulo;
	}

	public Formulario texto(String etiqueta) {
		return agregar(etiqueta, new JTextField(18));
	}

	public Formulario clave(String etiqueta) {
		return agregar(etiqueta, new JPasswordField(18));
	}

	/** Campo de texto del que luego se lee un numero con entero(i) o decimal(i). */
	public Formulario numero(String etiqueta) {
		return agregar(etiqueta, new JTextField(18));
	}

	public Formulario opciones(String etiqueta, String... opciones) {
		return agregar(etiqueta, new JComboBox<String>(opciones));
	}

	private Formulario agregar(String etiqueta, JComponent campo) {
		etiquetas.add(etiqueta);
		campos.add(campo);
		return this;
	}

	/** Muestra el dialogo. Devuelve true si el usuario pulso Aceptar. */
	public boolean mostrar(Component padre) {
		JPanel panel = new JPanel(new GridLayout(campos.size(), 2, 8, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		for (int i = 0; i < campos.size(); i++) {
			panel.add(new JLabel(etiquetas.get(i)));
			panel.add(campos.get(i));
		}
		int respuesta = JOptionPane.showConfirmDialog(padre, panel, titulo, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		return respuesta == JOptionPane.OK_OPTION;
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
}