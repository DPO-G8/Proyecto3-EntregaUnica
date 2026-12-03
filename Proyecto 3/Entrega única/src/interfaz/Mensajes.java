package interfaz;

import java.awt.Component;

import javax.swing.JOptionPane;

/** Mensajes al usuario. Las excepciones de la logica ya traen un texto claro, solo se muestran. 
 * Se apoyo sobre la IAG para crear este archivo.
*/
public class Mensajes {

	private Mensajes() {
	}

	public static void error(Component padre, Exception e) {
		JOptionPane.showMessageDialog(padre, e.getMessage(), "No se pudo completar", JOptionPane.ERROR_MESSAGE);
	}

	public static void info(Component padre, String texto) {
		JOptionPane.showMessageDialog(padre, texto, "Club Deportivo Seneca", JOptionPane.INFORMATION_MESSAGE);
	}

	/** Pregunta Si/No. Devuelve true si el usuario confirma. */
	public static boolean confirmar(Component padre, String pregunta) {
		return JOptionPane.showConfirmDialog(padre, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}
}
