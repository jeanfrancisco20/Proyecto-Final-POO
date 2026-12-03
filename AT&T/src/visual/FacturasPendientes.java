package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import logico.Cliente;
import logico.Factura;
import logico.Sistema;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;

public class FacturasPendientes extends JDialog {

	private final JPanel contentPanel = new JPanel();
	private JTable table;

	public static DefaultTableModel model;
	public static Object row[];
	private static JButton payButton;
	private JButton cancelButton;
	private static Factura factura = null;
	private Cliente clienteActual;
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			FacturasPendientes dialog = new FacturasPendientes(null);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 * @param actual 
	 */
	public FacturasPendientes(Cliente actual) {
		this.clienteActual = (actual != null) ? actual
				: (Sistema.getInstance().getUsuarioLogueado() instanceof Cliente
						? (Cliente) Sistema.getInstance().getUsuarioLogueado()
						: null);
				
		setTitle("Facturas pendientes");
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
				String header[] = {"ID", "Fecha de emisión", "Monto"};
				model = new DefaultTableModel();
				model.setColumnIdentifiers(header);
				table = new JTable();
				table.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent arg0) {
						int i = table.getSelectedRow();
						if(i > -1) {
							payButton.setEnabled(true);
							factura = Sistema.getInstance().buscarFacturaPorId(model.getValueAt(i, 0).toString());
						}
					}
				});
				table.setModel(model);
				scrollPane.setViewportView(table);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				payButton = new JButton("Pagar");
				payButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						if (factura == null) {
							return;
						}

						int opcion = JOptionPane.showConfirmDialog(
								FacturasPendientes.this,
								"¿Deseas pagar la factura: " + factura.getIdFactura() + " por un monto de " + factura.getMontoTotal() + "?",
								"Confirmar pago",
								JOptionPane.YES_NO_OPTION
						);

						if (opcion == JOptionPane.YES_OPTION) {
							Sistema.getInstance().registrarPagoFactura(factura.getIdFactura());
							JOptionPane.showMessageDialog(
									FacturasPendientes.this,
									"Factura pagada correctamente.",
									"Pago realizado",
									JOptionPane.INFORMATION_MESSAGE
							);
							factura = null;
							payButton.setEnabled(false);
							cargarFacturasPendientes();
						}
					}
				});
				payButton.setEnabled(false);
				payButton.setActionCommand("OK");
				buttonPane.add(payButton);
				getRootPane().setDefaultButton(payButton);
			}
			{
				cancelButton = new JButton("Cancelar");
				cancelButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent arg0) {
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
		cargarFacturasPendientes();
	}

	protected void cargarFacturasPendientes() {
		model.setRowCount(0);
		factura = null; 
		Object actual = Sistema.getInstance().getUsuarioLogueado();
		if (!(actual instanceof Cliente)) {
			return;
		}
		Cliente clienteActual = (Cliente) actual;

		if (clienteActual == null || clienteActual.getFacturas() == null) {
			return;
		}
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

		for (Factura f : clienteActual.getFacturas()) {
			if (f != null && !f.isPagada()) {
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
