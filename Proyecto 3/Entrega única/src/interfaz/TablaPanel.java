package interfaz;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Panel con una tabla de solo lectura. Se crea con los nombres de las columnas y se llena con
 * una lista de filas mediante setDatos().
 * Se apoyo sobre la IAG para crear este archivo.
 */
public class TablaPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private DefaultTableModel modelo;
	private JTable tabla;

	public TablaPanel(String[] columnas) {
		setLayout(new BorderLayout());

		modelo = new ModeloSoloLectura(columnas);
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

	public void seleccionarFila(int filaModelo) {
		if (filaModelo < 0 || filaModelo >= modelo.getRowCount()) {
			return;
		}
		int vista = tabla.convertRowIndexToView(filaModelo);
		tabla.setRowSelectionInterval(vista, vista);
	}

	public void alSeleccionar(ListSelectionListener oyente) {
		tabla.getSelectionModel().addListSelectionListener(oyente);
	}

	public int cantidadFilas() {
		return modelo.getRowCount();
	}

    public void anchoColumna(int columna, int ancho) {
		tabla.getColumnModel().getColumn(columna).setPreferredWidth(ancho);
	}

	/** Modelo de tabla que no deja editar las celdas. */
	private static class ModeloSoloLectura extends DefaultTableModel {

		private static final long serialVersionUID = 1L;

		ModeloSoloLectura(String[] columnas) {
			super(columnas, 0);
		}

		@Override
		public boolean isCellEditable(int fila, int columna) {
			return false;
		}
	}
}
