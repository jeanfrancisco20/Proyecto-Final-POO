package visual;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import logico.Cliente;
import logico.Contrato;
import logico.Factura;
import logico.Sistema;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;

public class ContratosActivos extends JDialog {

	private final JPanel contentPanel = new JPanel();
	private JTable table;
	public static DefaultTableModel model;
	public static Object row[];
	private static Contrato contrato = null;
	private Cliente clienteActual;
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			ContratosActivos dialog = new ContratosActivos(null);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public ContratosActivos(Cliente actual) {
		this.clienteActual = (actual != null) ? actual
				: (Sistema.getInstance().getUsuarioLogueado() instanceof Cliente
						? (Cliente) Sistema.getInstance().getUsuarioLogueado()
						: null);
		
		setTitle("Contratos activos");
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
				String header[] = {"ID", "Cliente", "Plan", "Comercial", "Fecha", "Cargo"};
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
				JButton cancelButton = new JButton("Cancelar");
				cancelButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent arg0) {
						dispose();
					}
				});
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
		loadContratos();
	}

	private void loadContratos() {
		model.setRowCount(0);
		contrato = null;

		if (this.clienteActual == null) {
			Object actual = Sistema.getInstance().getUsuarioLogueado();
			if (actual instanceof Cliente) {
				this.clienteActual = (Cliente) actual;
			}
		}

		if (this.clienteActual == null || this.clienteActual.getContratos() == null) {
			return;
		}

		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		
		for (Contrato c : Sistema.getInstance().getMisContratos()) {
			if (c != null && c.getEstadoContrato() && c.getCliente() != null
				&& c.getCliente().getIdCliente().equals(this.clienteActual.getIdCliente())) {
						
				Cliente cli = (c.getCliente() != null) ? c.getCliente() : this.clienteActual;
						String textoCliente = (cli != null) ? cli.getIdCliente() + " - " + cli.getNombre() : "";
						String textoPlan = (c.getPlan() != null) ? c.getPlan().getIdPlan() + " - " + c.getPlan().getNombre() : "";
						String textoComercial = (c.getComercialAsignado() != null)
								? c.getComercialAsignado().getIdEmpleado() + " - " + c.getComercialAsignado().getNombre()
								: "";
		
						Object[] fila = {
							c.getIdContrato(),
							textoCliente,
							textoPlan,
							textoComercial,
							(c.getFechaInicio() != null) ? sdf.format(c.getFechaInicio()) : "",
							c.getCargoFijoMensual()
				};
				model.addRow(fila);
			}
		}
	}
}
