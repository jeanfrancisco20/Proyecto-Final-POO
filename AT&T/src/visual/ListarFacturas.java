package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import logico.Factura;
import logico.Sistema;

public class ListarFacturas extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JButton pagarBtn;
	private JButton detalleBtn;
	private JTable table;
	private DefaultTableModel modelo;
	private JSpinner fechaInicioSpn;
	private JSpinner fechaFinSpn;
	private JButton generarReporteBtn;
	private JButton verTodoBtn;
	private JCheckBox pagadasChk;
	private JCheckBox pendientesChk;
	private JTextField ingresoTotalTxt;
	private boolean filtrarPorFecha = false;

	public static void main(String[] args) {
		try {
			ListarFacturas dialog = new ListarFacturas();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public ListarFacturas() {
		setTitle("Listado de Facturas");
		setBounds(100, 100, 1000, 620);
		setLocationRelativeTo(null);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 5));

		JPanel topPanel = new JPanel();
		topPanel.setBorder(new TitledBorder(null, "", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		topPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
		contentPanel.add(topPanel, BorderLayout.NORTH);

		JLabel fechaInicioLbl = new JLabel("Fecha Inicio:");
		topPanel.add(fechaInicioLbl);

		Calendar calInicio = Calendar.getInstance();
		calInicio.add(Calendar.DAY_OF_MONTH, -30);
		fechaInicioSpn = new JSpinner(new SpinnerDateModel(calInicio.getTime(), null, null, Calendar.DAY_OF_MONTH));
		fechaInicioSpn.setEditor(new JSpinner.DateEditor(fechaInicioSpn, "dd/MM/yyyy"));
		topPanel.add(fechaInicioSpn);

		JLabel fechaFinLbl = new JLabel("Fecha Fin:");
		topPanel.add(fechaFinLbl);

		fechaFinSpn = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
		fechaFinSpn.setEditor(new JSpinner.DateEditor(fechaFinSpn, "dd/MM/yyyy"));
		topPanel.add(fechaFinSpn);

		generarReporteBtn = new JButton("Filtrar Por Fecha");
		generarReporteBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				filtrarPorFecha = true;
				cargarFacturas();
			}
		});
		topPanel.add(generarReporteBtn);

		verTodoBtn = new JButton("Mostrar Todo");
		verTodoBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				filtrarPorFecha = false;
				cargarFacturas();
			}
		});
		topPanel.add(verTodoBtn);

		JPanel panel = new JPanel();
		contentPanel.add(panel, BorderLayout.CENTER);
		panel.setLayout(new BorderLayout(0, 0));

		JScrollPane scrollPane = new JScrollPane();
		panel.add(scrollPane, BorderLayout.CENTER);

		modelo = new DefaultTableModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table = new JTable(modelo);
		scrollPane.setViewportView(table);

		JPanel southContainer = new JPanel();
		southContainer.setLayout(new BorderLayout(0, 4));
		getContentPane().add(southContainer, BorderLayout.SOUTH);

		JPanel filtrosYTotalPanel = new JPanel();
		filtrosYTotalPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));
		southContainer.add(filtrosYTotalPanel, BorderLayout.NORTH);

		pagadasChk = new JCheckBox("Pagadas");
		pagadasChk.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cargarFacturas();
			}
		});
		filtrosYTotalPanel.add(pagadasChk);

		pendientesChk = new JCheckBox("Pendientes");
		pendientesChk.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cargarFacturas();
			}
		});
		filtrosYTotalPanel.add(pendientesChk);

		JLabel ingresoTotalLbl = new JLabel("Ingreso Total:");
		filtrosYTotalPanel.add(ingresoTotalLbl);

		ingresoTotalTxt = new JTextField(14);
		ingresoTotalTxt.setEditable(false);
		filtrosYTotalPanel.add(ingresoTotalTxt);

		JPanel buttonPane = new JPanel();
		buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
		southContainer.add(buttonPane, BorderLayout.SOUTH);

		pagarBtn = new JButton("Pagar");
		pagarBtn.setEnabled(false);
		pagarBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pagarFacturaSeleccionada();
			}
		});
		pagarBtn.setActionCommand("OK");
		buttonPane.add(pagarBtn);
		getRootPane().setDefaultButton(pagarBtn);

		detalleBtn = new JButton("Detalle");
		detalleBtn.setEnabled(false);
		detalleBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				abrirDetalleFactura();
			}
		});
		buttonPane.add(detalleBtn);

		JButton cancelarBtn = new JButton("Salir");
		cancelarBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		cancelarBtn.setActionCommand("Cancel");
		buttonPane.add(cancelarBtn);

		configurarSeleccionTabla();
		cargarFacturas();
	}

	private void configurarSeleccionTabla() {
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					int fila = table.getSelectedRow();
					boolean seleccionada = fila != -1;
					detalleBtn.setEnabled(seleccionada);

					if (seleccionada) {
						String estado = modelo.getValueAt(fila, 2).toString();
						pagarBtn.setEnabled(!"Pagada".equalsIgnoreCase(estado));
					} else {
						pagarBtn.setEnabled(false);
					}
				}
			}
		});
	}

	private void limpiarTabla() {
		String[] columna = { "Id", "Nombre", "Fecha de emisión", "Estado", "Monto" };
		modelo.setRowCount(0);
		modelo.setColumnIdentifiers(columna);
		pagarBtn.setEnabled(false);
		detalleBtn.setEnabled(false);
	}

	private Date normalizarInicioDia(Date fecha) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(fecha);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}

	private Date normalizarFinDia(Date fecha) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(fecha);
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MILLISECOND, 999);
		return cal.getTime();
	}

	private boolean pasaFiltroFecha(Factura f) {
		if (!filtrarPorFecha) {
			return true;
		}
		Date fechaFactura = f.getFechaEmision();
		if (fechaFactura == null) {
			return false;
		}
		Date inicio = normalizarInicioDia((Date) fechaInicioSpn.getValue());
		Date fin = normalizarFinDia((Date) fechaFinSpn.getValue());
		return !fechaFactura.before(inicio) && !fechaFactura.after(fin);
	}

	private boolean pasaFiltroEstado(Factura f) {
		boolean verPagadas = pagadasChk.isSelected();
		boolean verPendientes = pendientesChk.isSelected();

		if (!verPagadas && !verPendientes) {
			return true;
		}
		if (verPagadas && verPendientes) {
			return true;
		}
		if (verPagadas) {
			return f.isPagada();
		}
		return !f.isPagada();
	}

	private void cargarFacturas() {
		limpiarTabla();

		Set<String> idsAgregados = new HashSet<>();
		float ingresoTotal = 0f;

		for (Factura f : Sistema.getInstance().getMisFacturas()) {
			if (f == null || f.getIdFactura() == null || !idsAgregados.add(f.getIdFactura())) {
				continue;
			}

			ingresoTotal += f.getMontoTotal();

			if (!pasaFiltroFecha(f) || !pasaFiltroEstado(f)) {
				continue;
			}
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			String fecha = (f.getFechaEmision() != null) ? sdf.format(f.getFechaEmision()) : "";
			
			String nombreCliente = (f.getCliente() != null) ? f.getCliente().getNombre() : "Sin cliente";
			String estado = f.isPagada() ? "Pagada" : "Pendiente";
			Object[] fila = { f.getIdFactura(), nombreCliente, fecha, estado, f.getMontoTotal() };
			modelo.addRow(fila);
		}

		ingresoTotalTxt.setText(String.format("%.2f", ingresoTotal));
	}

	private void abrirDetalleFactura() {
		int fila = table.getSelectedRow();
		if (fila == -1) {
			return;
		}
		String idFactura = modelo.getValueAt(fila, 0).toString();
		Factura factura = Sistema.getInstance().buscarFacturaPorId(idFactura);

		if (factura != null) {
			DetalleFactura detalleFactura = new DetalleFactura(factura);
			detalleFactura.setModal(true);
			detalleFactura.setVisible(true);
			cargarFacturas();
		} else {
			JOptionPane.showMessageDialog(this, "No se encontró la factura seleccionada.", "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void pagarFacturaSeleccionada() {
		int fila = table.getSelectedRow();
		if (fila == -1) {
			return;
		}

		String idFactura = modelo.getValueAt(fila, 0).toString();
		Factura factura = Sistema.getInstance().buscarFacturaPorId(idFactura);

		if (factura == null) {
			return;
		}

		if (factura.isPagada()) {
			JOptionPane.showMessageDialog(this, "Esta factura ya está pagada.", "Aviso",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		Sistema.getInstance().registrarPagoFactura(idFactura);
		JOptionPane.showMessageDialog(this, "¡Factura pagada con éxito, compadre!", "Éxito",
				JOptionPane.INFORMATION_MESSAGE);
		cargarFacturas();
	}
}