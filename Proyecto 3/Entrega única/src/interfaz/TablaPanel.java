package interfaz;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Panel con una tabla de solo lectura. Se crea con los nombres de las columnas y se llena con
 * Se apoyo sobre la IAG para crear este archivo.
 */
public class TablaPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private final DefaultTableModel modelo;
	private final JTable tabla;

	public TablaPanel(String... columnas) {
		super(new BorderLayout());
		modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		tabla.setAutoCreateRowSorter(true);
		tabla.setFillsViewportHeight(true);
		add(new JScrollPane(tabla), BorderLayout.CENTER);
	}

	/** Reemplaza todo el contenido de la tabla. */
	public void setDatos(List<Object[]> filas) {
		modelo.setRowCount(0);
		for (Object[] fila : filas) {
			modelo.addRow(fila);
		}
	}

	/** Indice de la fila elegida en el modelo (-1 si no hay ninguna). */
	public int filaSeleccionada() {
		int vista = tabla.getSelectedRow();
		return vista < 0 ? -1 : tabla.convertRowIndexToModel(vista);
	}

	/** Valor de la fila elegida en la columna dada, o null si no hay seleccion. */
	public Object valorSeleccionado(int columna) {
		int fila = filaSeleccionada();
		return fila < 0 ? null : modelo.getValueAt(fila, columna);
	}

	public int cantidadFilas() {
		return modelo.getRowCount();
	}
}