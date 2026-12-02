package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.CategoryItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;

import logico.Administrativo;
import logico.Cliente;
import logico.Comercial;
import logico.Factura;
import logico.Sistema;

public class Principal extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final Color GRIS_FONDO = new Color(206, 211, 218);
	private static final Color GRIS_BARRA = new Color(189, 195, 204);
	private static final Color GRIS_SUAVE = new Color(216, 220, 226);
	private static final Color GRIS_GRAFICA = new Color(224, 227, 232);
	private static final Color GRIS_REJILLA = new Color(175, 182, 192);
	private static final Color BEIGE_TARJETA = new Color(244, 239, 229);
	private static final Color BEIGE_CAMPO = new Color(248, 244, 236);
	private static final Color AZUL_MARINO = new Color(15, 37, 74);
	private static final Color AZUL_MARINO_CLARO = new Color(28, 60, 112);
	private static final Color AZUL_GRAFICA_1 = new Color(23, 58, 115);
	private static final Color AZUL_GRAFICA_2 = new Color(68, 114, 168);
	private static final Color BEIGE_GRAFICA = new Color(196, 173, 134);
	private static final Color SALVIA_GRAFICA = new Color(92, 138, 126);
	private static final Color BLANCO_TEXTO = new Color(252, 253, 255);
	private static final Color BORDE_GRIS = new Color(152, 160, 172);
	private static final Color BORDE_BEIGE = new Color(204, 194, 176);

	private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 14);
	private static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 14);

	private JPanel contentPane;
	private PanelGraficas panelGraficas;
	private JPanel panelRespaldo;
	private JButton btnGuardarRespaldo;
	private JMenu mnAdministracion;
	private JMenu mnServicios;
	private JMenu mnTienda;
	private JMenu mnReporte;
	private JMenu mnMiCuenta;
	private Dimension dim;
	private boolean loginMostradoAlAbrir = false;
	private JMenuItem mntmNewMenuItem_10;
	private JMenuItem mntmNewMenuItem_6;
	private JMenuItem mntmNewMenuItem_1;

	public static void main(String[] args) {
		try {
			System.setProperty("awt.useSystemAAFontSettings", "on");
			System.setProperty("swing.aatext", "true");

			Font fuenteMenu = new Font("Segoe UI", Font.BOLD, 14);
			Font fuenteItem = new Font("Segoe UI", Font.PLAIN, 13);

			UIManager.put("MenuBar.background", GRIS_BARRA);
			UIManager.put("MenuBar.foreground", AZUL_MARINO);
			UIManager.put("MenuBar.font", fuenteMenu);

			UIManager.put("Menu.background", GRIS_BARRA);
			UIManager.put("Menu.foreground", AZUL_MARINO);
			UIManager.put("Menu.selectionBackground", AZUL_MARINO);
			UIManager.put("Menu.selectionForeground", BLANCO_TEXTO);
			UIManager.put("Menu.font", fuenteMenu);

			UIManager.put("PopupMenu.background", BEIGE_TARJETA);
			UIManager.put("PopupMenu.foreground", AZUL_MARINO);

			UIManager.put("MenuItem.background", BEIGE_TARJETA);
			UIManager.put("MenuItem.foreground", AZUL_MARINO);
			UIManager.put("MenuItem.selectionBackground", AZUL_MARINO);
			UIManager.put("MenuItem.selectionForeground", BLANCO_TEXTO);
			UIManager.put("MenuItem.font", fuenteItem);

			UIManager.put("ComboBox.background", BEIGE_CAMPO);
			UIManager.put("ComboBox.foreground", AZUL_MARINO);
			UIManager.put("ComboBox.selectionBackground", AZUL_MARINO);
			UIManager.put("ComboBox.selectionForeground", BLANCO_TEXTO);

			UIManager.put("Panel.background", GRIS_FONDO);
			UIManager.put("OptionPane.background", BEIGE_TARJETA);
			UIManager.put("OptionPane.messageForeground", AZUL_MARINO);
		} catch (Exception e) {
			e.printStackTrace();
		}

		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Login.cargarDatosIniciales();
					Principal frame = new Principal();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	private void abrirLoginModal() {
		Login loginDialog = new Login(Principal.this, true);
		loginDialog.setVisible(true);

		if (Sistema.getInstance().getUsuarioLogueado() == null) {
			if (panelGraficas != null) {
				panelGraficas.detenerHilo();
			}
			dispose();
			System.exit(0);
		}

		configurarPermisosPorUsuario();
	}

	public Principal() {
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowOpened(WindowEvent e) {
				if (!loginMostradoAlAbrir) {
					loginMostradoAlAbrir = true;
					abrirLoginModal();
				}
			}

			@Override
			public void windowClosing(WindowEvent arg0) {
				String[] opc = { "Cerrar sesión", "Salir", "Cancelar" };
				int seleccion = JOptionPane.showOptionDialog(Principal.this, "¿Qué deseas hacer?", "Confirmar acción",
						JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, opc, opc[2]);

				if (seleccion == 0) {
					Sistema.getInstance().setUsuarioLogueado(null);
					guardarSistema();
					abrirLoginModal();
				} else if (seleccion == 1) {
					if (panelGraficas != null) {
						panelGraficas.detenerHilo();
					}
					guardarSistema();
					enviarRespaldoAlServidor();
					dispose();
					System.exit(0);
				}
			}
		});

		setBackground(GRIS_FONDO);
		setTitle("AT&T");
		setIconImage(new ImageIcon(getClass().getResource("/img/conexion.png")).getImage());
		setBounds(100, 100, 1020, 683);
		dim = getToolkit().getScreenSize();
		setSize(dim.width, dim.height - 30);
		setLocationRelativeTo(null);

		JMenuBar menuBar = new JMenuBar() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				g.setColor(GRIS_BARRA);
				g.fillRect(0, 0, getWidth(), getHeight());
			}
		};
		menuBar.setOpaque(false);
		menuBar.setPreferredSize(new Dimension(0, 42));
		menuBar.setBorder(new EmptyBorder(4, 12, 4, 12));
		setJMenuBar(menuBar);

		Font fuenteMenu = new Font("Arial", Font.BOLD, 14);
		Font fuenteItem = new Font("Arial", Font.PLAIN, 13);

		mnAdministracion = new JMenu("Administraci\u00F3n");
		menuBar.add(mnAdministracion);

		JMenuItem mntmNewMenuItem = new JMenuItem("Registrar Empleado");
		ImageIcon iconRegistrar = new ImageIcon(getClass().getResource("/img/RegEmp.png"));
		Image imgRegistrar = iconRegistrar.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
		mntmNewMenuItem.setIcon(new ImageIcon(imgRegistrar));
		mntmNewMenuItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegEmpleado regEmpleado = new RegEmpleado(null);
				aplicarTemaOscuro(regEmpleado);
				regEmpleado.setModal(true);
				regEmpleado.setVisible(true);
			}
		});
		mnAdministracion.add(mntmNewMenuItem);

		JMenuItem mntmNewMenuItem_2 = new JMenuItem("N\u00F3mina");
		ImageIcon iconListEmp = new ImageIcon(getClass().getResource("/img/ListEmp.png"));
		Image imgListEmp = iconListEmp.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
		mntmNewMenuItem_2.setIcon(new ImageIcon(imgListEmp));
		mntmNewMenuItem_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				NominaEmpleado nominaEmpleado = new NominaEmpleado();
				aplicarTemaOscuro(nominaEmpleado);
				nominaEmpleado.setModal(true);
				nominaEmpleado.setVisible(true);
			}
		});
		mnAdministracion.add(mntmNewMenuItem_2);

		JMenuItem mntmNewMenuItem_3 = new JMenuItem("Crear Servicio");
		mnAdministracion.add(mntmNewMenuItem_3);
		mntmNewMenuItem_3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegServicio regServicio = new RegServicio();
				aplicarTemaOscuro(regServicio);
				regServicio.setModal(true);
				regServicio.setVisible(true);
			}
		});

		ImageIcon iconListCli = new ImageIcon(getClass().getResource("/img/ListCli.png"));
		Image imgListCli = iconListCli.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);

		mnServicios = new JMenu("Servicios");
		menuBar.add(mnServicios);

		JMenuItem mntmNewMenuItem_4 = new JMenuItem("Crear Plan");
		mntmNewMenuItem_4.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegPlan regPlan = new RegPlan();
				aplicarTemaOscuro(regPlan);
				regPlan.setModal(true);
				regPlan.setVisible(true);
			}
		});
		mnServicios.add(mntmNewMenuItem_4);

		JMenuItem mntmNewMenuItem_5 = new JMenuItem("Historial de Planes");
		mntmNewMenuItem_5.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListPlan listPlan = new ListPlan();
				aplicarTemaOscuro(listPlan);
				listPlan.setModal(true);
				listPlan.setVisible(true);
			}
		});
		mnServicios.add(mntmNewMenuItem_5);

		mnTienda = new JMenu("Tienda");
		menuBar.add(mnTienda);

		JMenuItem mntmNewMenuItem_7 = new JMenuItem("Crear Contrato");
		mntmNewMenuItem_7.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RegContrato regContrato = new RegContrato(null);
				aplicarTemaOscuro(regContrato);
				regContrato.setModal(true);
				regContrato.setVisible(true);
			}
		});
		mnTienda.add(mntmNewMenuItem_7);

		JMenuItem mntmNewMenuItem_8 = new JMenuItem("Historial de Contratos");
		mntmNewMenuItem_8.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListContrato listContrato = new ListContrato();
				aplicarTemaOscuro(listContrato);
				listContrato.setModal(true);
				listContrato.setVisible(true);
			}
		});
		mnTienda.add(mntmNewMenuItem_8);

		mnReporte = new JMenu("Reporte");
		menuBar.add(mnReporte);

		JMenuItem mntmNewMenu_1 = new JMenuItem("Lista de Clientes");
		mntmNewMenu_1.setIcon(new ImageIcon(imgListCli));
		mntmNewMenu_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ListarCliente listarCliente = new ListarCliente();
				aplicarTemaOscuro(listarCliente);
				listarCliente.setModal(true);
				listarCliente.setVisible(true);
			}
		});
		mnReporte.add(mntmNewMenu_1);

		JMenuItem mntmNewMenuItem_9 = new JMenuItem("Generar Facturas");
		mntmNewMenuItem_9.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ArrayList<Factura> creadas = Sistema.getInstance().generarFacturasTodosLosClientes();
				if (creadas.isEmpty()) {
					JOptionPane.showMessageDialog(null, "No había facturas nuevas por generar.", "Facturación",
							JOptionPane.INFORMATION_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(null, "Facturas generadas correctamente.", "Facturación",
							JOptionPane.INFORMATION_MESSAGE);
				}
				ListarFacturas listarFacturas = new ListarFacturas();
				aplicarTemaOscuro(listarFacturas);
				listarFacturas.setModal(true);
				listarFacturas.setVisible(true);
			}
		});
		mnReporte.add(mntmNewMenuItem_9);

		mnMiCuenta = new JMenu("Mi Cuenta");
		menuBar.add(mnMiCuenta);

		mntmNewMenuItem_1 = new JMenuItem("Deudas");
		mntmNewMenuItem_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Object actual = Sistema.getInstance().getUsuarioLogueado();
				if (actual instanceof Cliente) {
					FacturasPendientes fp = new FacturasPendientes((Cliente) actual);
					aplicarTemaOscuro(fp);
					fp.setModal(true);
					fp.setVisible(true);
				}
			}
		});
		mnMiCuenta.add(mntmNewMenuItem_1);

		mntmNewMenuItem_6 = new JMenuItem("Contratos Activos");
		mntmNewMenuItem_6.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				Object actual = Sistema.getInstance().getUsuarioLogueado();
				if (actual instanceof Cliente) {
					ContratosActivos ca = new ContratosActivos((Cliente) actual);
					aplicarTemaOscuro(ca);
					ca.setModal(true);
					ca.setVisible(true);
				}
			}
		});
		mnMiCuenta.add(mntmNewMenuItem_6);

		mntmNewMenuItem_10 = new JMenuItem("Historial de Pagos");
		mntmNewMenuItem_10.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Object actual = Sistema.getInstance().getUsuarioLogueado();
				if (actual instanceof Cliente) {
					HistorialCliente hc = new HistorialCliente((Cliente) actual);
					aplicarTemaOscuro(hc);
					hc.setModal(true);
					hc.setVisible(true);
				}
			}
		});
		mnMiCuenta.add(mntmNewMenuItem_10);

		estilizarMenu(mnAdministracion, fuenteMenu, fuenteItem);
		estilizarMenu(mnServicios, fuenteMenu, fuenteItem);
		estilizarMenu(mnTienda, fuenteMenu, fuenteItem);
		estilizarMenu(mnReporte, fuenteMenu, fuenteItem);
		estilizarMenu(mnMiCuenta, fuenteMenu, fuenteItem);

		contentPane = new JPanel();
		contentPane.setBackground(GRIS_FONDO);
		contentPane.setForeground(AZUL_MARINO);
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		panelGraficas = new PanelGraficas();
		panelGraficas.setVisible(false);
		contentPane.add(panelGraficas, BorderLayout.CENTER);

		panelRespaldo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelRespaldo.setBackground(GRIS_SUAVE);
		panelRespaldo.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE_GRIS));
		panelRespaldo.setVisible(false);

		btnGuardarRespaldo = new JButton("Guardar Respaldo");
		btnGuardarRespaldo.setBackground(AZUL_MARINO);
		btnGuardarRespaldo.setForeground(BLANCO_TEXTO);
		btnGuardarRespaldo.setFocusPainted(false);
		btnGuardarRespaldo.setBorderPainted(false);
		btnGuardarRespaldo.setOpaque(true);
		btnGuardarRespaldo.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
		btnGuardarRespaldo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				guardarSistema();
				if (enviarRespaldoAlServidor()) {
					JOptionPane.showMessageDialog(Principal.this, "Respaldo enviado al servidor correctamente.",
							"Respaldo", JOptionPane.INFORMATION_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(Principal.this,
							"No se pudo enviar el respaldo al servidor. Verifique que el servidor esté activo.",
							"Aviso", JOptionPane.WARNING_MESSAGE);
				}
			}
		});
		panelRespaldo.add(btnGuardarRespaldo);
		contentPane.add(panelRespaldo, BorderLayout.SOUTH);

		configurarPermisosPorUsuario();
	}

	protected void guardarSistema() {
		File archivo = new File("data.dat");

		try (FileOutputStream data2 = new FileOutputStream(archivo);
				ObjectOutputStream dataWrite = new ObjectOutputStream(data2)) {
			dataWrite.writeObject(Sistema.getInstance());
			dataWrite.flush();
		} catch (Exception e1) {
			System.out.println("ERROR al guardar:");
			e1.printStackTrace();
		}
	}

	private boolean enviarRespaldoAlServidor() {
		File archivo = new File("data.dat");
		if (!archivo.exists()) {
			return false;
		}

		try (Socket sfd = new Socket("localhost", 7000);
				DataOutputStream salida = new DataOutputStream(sfd.getOutputStream());
				FileInputStream entradaArchivo = new FileInputStream(archivo)) {

			salida.writeUTF("data.dat");
			salida.writeLong(archivo.length());

			byte[] buffer = new byte[4096];
			int leidos;
			while ((leidos = entradaArchivo.read(buffer)) != -1) {
				salida.write(buffer, 0, leidos);
			}
			salida.flush();
			return true;
		} catch (IOException ioe) {
			System.out.println("No se pudo enviar el respaldo al servidor: " + ioe);
			return false;
		}
	}

	private void estilizarMenu(JMenu menu, Font fuenteMenu, Font fuenteItem) {
		menu.setFont(fuenteMenu);
		menu.setForeground(AZUL_MARINO);
		menu.setBackground(GRIS_BARRA);
		menu.setOpaque(true);
		menu.setBorder(new EmptyBorder(4, 12, 4, 12));

		menu.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				menu.setBackground(AZUL_MARINO_CLARO);
				menu.setForeground(BLANCO_TEXTO);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (!menu.isSelected() && !menu.isPopupMenuVisible()) {
					menu.setBackground(GRIS_BARRA);
					menu.setForeground(AZUL_MARINO);
				}
			}
		});

		JPopupMenu popup = menu.getPopupMenu();
		popup.setBackground(BEIGE_TARJETA);
		popup.setBorder(BorderFactory.createLineBorder(BORDE_BEIGE));

		popup.addPopupMenuListener(new PopupMenuListener() {
			@Override
			public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
				menu.setBackground(AZUL_MARINO);
				menu.setForeground(BLANCO_TEXTO);
				popup.setPreferredSize(null);
				int anchoRequerido = popup.getPreferredSize().width + 16;
				int anchoMinimo = menu.getWidth();
				int anchoFinal = Math.max(anchoRequerido, anchoMinimo);
				int altoActual = popup.getPreferredSize().height;
				popup.setPreferredSize(new Dimension(anchoFinal, altoActual));
			}

			@Override
			public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
				menu.setBackground(GRIS_BARRA);
				menu.setForeground(AZUL_MARINO);
			}

			@Override
			public void popupMenuCanceled(PopupMenuEvent e) {
				menu.setBackground(GRIS_BARRA);
				menu.setForeground(AZUL_MARINO);
			}
		});

		for (int i = 0; i < menu.getMenuComponentCount(); i++) {
			if (menu.getMenuComponent(i) instanceof JMenuItem) {
				JMenuItem item = (JMenuItem) menu.getMenuComponent(i);
				item.setFont(fuenteItem);
				item.setForeground(AZUL_MARINO);
				item.setOpaque(true);
				item.setBackground(BEIGE_TARJETA);
				item.setBorder(new EmptyBorder(6, 12, 6, 12));

				item.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseEntered(MouseEvent e) {
						item.setBackground(AZUL_MARINO);
						item.setForeground(BLANCO_TEXTO);
					}

					@Override
					public void mouseExited(MouseEvent e) {
						item.setBackground(BEIGE_TARJETA);
						item.setForeground(AZUL_MARINO);
					}
				});
			}
		}
	}

	private void aplicarTemaOscuro(Window ventana) {
		if (ventana == null) {
			return;
		}
		if (ventana instanceof JFrame) {
			((JFrame) ventana).getContentPane().setBackground(GRIS_FONDO);
		} else if (ventana instanceof javax.swing.JDialog) {
			((javax.swing.JDialog) ventana).getContentPane().setBackground(GRIS_FONDO);
		}
		estilizarComponenteRecursivo(ventana);
	}

	private void estilizarGrafica(ChartPanel chartPanel) {
		chartPanel.setBackground(GRIS_GRAFICA);
		JFreeChart chart = chartPanel.getChart();
		if (chart == null) {
			return;
		}

		chart.setBackgroundPaint(GRIS_GRAFICA);
		if (chart.getTitle() != null) {
			chart.getTitle().setPaint(AZUL_MARINO);
		}
		if (chart.getLegend() != null) {
			chart.getLegend().setBackgroundPaint(GRIS_GRAFICA);
			chart.getLegend().setItemPaint(AZUL_MARINO);
		}

		Color[] paletaSeries = { AZUL_GRAFICA_1, AZUL_GRAFICA_2, SALVIA_GRAFICA, BEIGE_GRAFICA };
		Plot plot = chart.getPlot();

		if (plot instanceof CategoryPlot) {
			CategoryPlot catPlot = (CategoryPlot) plot;
			catPlot.setBackgroundPaint(BEIGE_CAMPO);
			catPlot.setRangeGridlinePaint(GRIS_REJILLA);
			catPlot.setDomainGridlinePaint(GRIS_REJILLA);

			CategoryAxis domainAxis = catPlot.getDomainAxis();
			if (domainAxis != null) {
				domainAxis.setLabelPaint(AZUL_MARINO);
				domainAxis.setTickLabelPaint(AZUL_MARINO);
			}
			ValueAxis rangeAxis = catPlot.getRangeAxis();
			if (rangeAxis != null) {
				rangeAxis.setLabelPaint(AZUL_MARINO);
				rangeAxis.setTickLabelPaint(AZUL_MARINO);
			}

			CategoryItemRenderer renderer = catPlot.getRenderer();
			if (renderer != null) {
				for (int i = 0; i < paletaSeries.length; i++) {
					renderer.setSeriesPaint(i, paletaSeries[i]);
				}
			}
		} else if (plot instanceof XYPlot) {
			XYPlot xyPlot = (XYPlot) plot;
			xyPlot.setBackgroundPaint(BEIGE_CAMPO);
			xyPlot.setRangeGridlinePaint(GRIS_REJILLA);
			xyPlot.setDomainGridlinePaint(GRIS_REJILLA);

			ValueAxis domainAxis = xyPlot.getDomainAxis();
			if (domainAxis != null) {
				domainAxis.setLabelPaint(AZUL_MARINO);
				domainAxis.setTickLabelPaint(AZUL_MARINO);
			}
			ValueAxis rangeAxis = xyPlot.getRangeAxis();
			if (rangeAxis != null) {
				rangeAxis.setLabelPaint(AZUL_MARINO);
				rangeAxis.setTickLabelPaint(AZUL_MARINO);
			}

			XYItemRenderer renderer = xyPlot.getRenderer();
			if (renderer != null) {
				for (int i = 0; i < paletaSeries.length; i++) {
					renderer.setSeriesPaint(i, paletaSeries[i]);
				}
			}
		} else if (plot instanceof PiePlot) {
			PiePlot piePlot = (PiePlot) plot;
			piePlot.setBackgroundPaint(GRIS_GRAFICA);
			piePlot.setLabelBackgroundPaint(BEIGE_CAMPO);
			piePlot.setLabelPaint(AZUL_MARINO);
			piePlot.setSectionPaint(0, AZUL_GRAFICA_1);
			piePlot.setSectionPaint(1, AZUL_GRAFICA_2);
			piePlot.setSectionPaint(2, SALVIA_GRAFICA);
			piePlot.setSectionPaint(3, BEIGE_GRAFICA);
		}
	}

	private void estilizarComponenteRecursivo(Component comp) {
		if (comp instanceof ChartPanel) {
			estilizarGrafica((ChartPanel) comp);
			return;
		}

		comp.setFont(FUENTE);

		if (comp instanceof JPanel) {
			comp.setBackground(GRIS_FONDO);
			comp.setForeground(AZUL_MARINO);
		} else if (comp instanceof JLabel) {
			comp.setForeground(AZUL_MARINO);
			comp.setFont(FUENTE_TITULO);
		} else if (comp instanceof JButton) {
			JButton btn = (JButton) comp;
			btn.setBackground(AZUL_MARINO);
			btn.setForeground(BLANCO_TEXTO);
			btn.setFocusPainted(false);
			btn.setBorderPainted(false);
			btn.setOpaque(true);
			btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
		} else if (comp instanceof JTextField) {
			JTextField txt = (JTextField) comp;
			txt.setBackground(BEIGE_CAMPO);
			txt.setForeground(AZUL_MARINO);
			txt.setCaretColor(AZUL_MARINO);
			txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE_BEIGE, 1),
					BorderFactory.createEmptyBorder(6, 8, 6, 8)));
		} else if (comp instanceof JTextArea) {
			JTextArea txt = (JTextArea) comp;
			txt.setBackground(BEIGE_CAMPO);
			txt.setForeground(AZUL_MARINO);
			txt.setCaretColor(AZUL_MARINO);
			txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE_BEIGE),
					BorderFactory.createEmptyBorder(5, 8, 5, 8)));
		} else if (comp instanceof JComboBox) {
			JComboBox<?> combo = (JComboBox<?>) comp;
			combo.setOpaque(true);
			combo.setBackground(BEIGE_CAMPO);
			combo.setForeground(AZUL_MARINO);
			combo.setBorder(BorderFactory.createLineBorder(BORDE_BEIGE));

			for (Component hijoCombo : combo.getComponents()) {
				if (!(hijoCombo instanceof JButton)) {
					hijoCombo.setBackground(BEIGE_CAMPO);
					hijoCombo.setForeground(AZUL_MARINO);
					if (hijoCombo instanceof JComponent) {
						((JComponent) hijoCombo).setOpaque(true);
					}
				}
			}

			if (combo.getEditor() != null && combo.getEditor().getEditorComponent() != null) {
				Component editorComp = combo.getEditor().getEditorComponent();
				editorComp.setBackground(BEIGE_CAMPO);
				editorComp.setForeground(AZUL_MARINO);
				if (editorComp instanceof JTextField) {
					((JTextField) editorComp).setCaretColor(AZUL_MARINO);
					((JTextField) editorComp).setOpaque(true);
				}
			}

			combo.setRenderer(new DefaultListCellRenderer() {
				private static final long serialVersionUID = 1L;

				@Override
				public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
						boolean cellHasFocus) {
					JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected,
							cellHasFocus);
					lbl.setOpaque(true);
					lbl.setFont(FUENTE);
					if (isSelected) {
						lbl.setBackground(AZUL_MARINO);
						lbl.setForeground(BLANCO_TEXTO);
					} else {
						lbl.setBackground(BEIGE_CAMPO);
						lbl.setForeground(AZUL_MARINO);
					}
					return lbl;
				}
			});
		} else if (comp instanceof JTable) {
			JTable tabla = (JTable) comp;
			tabla.setBackground(BEIGE_CAMPO);
			tabla.setForeground(AZUL_MARINO);
			tabla.setRowHeight(28);
			tabla.setSelectionBackground(AZUL_MARINO);
			tabla.setSelectionForeground(BLANCO_TEXTO);

			if (tabla.getTableHeader() != null) {
				tabla.getTableHeader().setBackground(AZUL_MARINO);
				tabla.getTableHeader().setForeground(BLANCO_TEXTO);
				tabla.getTableHeader().setFont(FUENTE_TITULO);
			}
		} else if (comp instanceof JScrollPane) {
			JScrollPane sp = (JScrollPane) comp;
			sp.getViewport().setBackground(BEIGE_CAMPO);
		} else if (comp instanceof JCheckBox) {
			JCheckBox chk = (JCheckBox) comp;
			chk.setBackground(GRIS_FONDO);
			chk.setForeground(AZUL_MARINO);
			chk.setFocusPainted(false);
		}

		if (comp instanceof Container) {
			for (Component hijo : ((Container) comp).getComponents()) {
				estilizarComponenteRecursivo(hijo);
			}
		}
	}

	private void configurarPermisosPorUsuario() {
		mnAdministracion.setVisible(false);
		mnServicios.setVisible(false);
		mnTienda.setVisible(false);
		mnReporte.setVisible(false);
		mnMiCuenta.setVisible(false);

		if (panelGraficas != null) {
			panelGraficas.setVisible(false);
		}
		if (panelRespaldo != null) {
			panelRespaldo.setVisible(false);
		}

		Object actual = Sistema.getInstance().getUsuarioLogueado();

		if (actual instanceof Administrativo) {
			mnAdministracion.setVisible(true);
			mnServicios.setVisible(true);
			mnTienda.setVisible(true);
			mnReporte.setVisible(true);
			if (panelGraficas != null) {
				panelGraficas.actualizarDatos();
				estilizarComponenteRecursivo(panelGraficas);
				panelGraficas.setVisible(true);
			}
			if (panelRespaldo != null) {
				panelRespaldo.setVisible(true);
			}
		} else if (actual instanceof Comercial) {
			mnServicios.setVisible(true);
			mnTienda.setVisible(true);
		} else if (actual instanceof Cliente) {
			mnMiCuenta.setVisible(true);
		}
	}
}