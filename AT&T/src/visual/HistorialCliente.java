package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import logico.Cliente;
import logico.Factura;
import logico.Sistema;

public class HistorialCliente extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JTable table;
	private DefaultTableModel model;
	private JButton cerrarButton;
	private Cliente clienteActual;

	public static void main(String[] args) {
		try {
			HistorialCliente dialog = new HistorialCliente(null);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public HistorialCliente() {
		this(null);
	}

	public HistorialCliente(Cliente actual) {
		this.clienteActual = (actual != null) ? actual
				: (Sistema.getInstance().getUsuarioLogueado() instanceof Cliente
						? (Cliente) Sistema.getInstance().getUsuarioLogueado()
						: null);

		setTitle("Facturas pagadas");
		setBounds(100, 100, 1000, 600);
		setLocationRelativeTo(null);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.CENTER);
			{
				String[] header = { "ID", "Fecha de emisión", "Monto" };
				model = new DefaultTableModel();
				model.setColumnIdentifiers(header);
				table = new JTable();
				table.setModel(model);
				scrollPane.setViewportView(table);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				cerrarButton = new JButton("Cerrar");
				cerrarButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
				cerrarButton.setActionCommand("Cancel");
				buttonPane.add(cerrarButton);
				getRootPane().setDefaultButton(cerrarButton);
			}
		}

		cargarFacturasPagadas();
	}

	protected void cargarFacturasPagadas() {
		model.setRowCount(0);

		Cliente objetivo = (clienteActual != null) ? clienteActual
				: (Sistema.getInstance().getUsuarioLogueado() instanceof Cliente
						? (Cliente) Sistema.getInstance().getUsuarioLogueado()
						: null);

		if (objetivo == null || objetivo.getFacturas() == null) {
			return;
		}

		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

		for (Factura f : objetivo.getFacturas()) {
			if (f != null && f.isPagada()) {
				Object[] fila = {
					f.getIdFactura(),
					(f.getFechaEmision() != null) ? sdf.format(f.getFechaEmision()) : "",
					f.getMontoTotal()
				};
				model.addRow(fila);
			}
		}
	}
}
