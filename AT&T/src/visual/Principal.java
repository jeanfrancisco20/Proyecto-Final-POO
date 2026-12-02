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
import java.awt.SystemColor;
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

import logico.Administrativo;
import logico.Cliente;
import logico.Comercial;
import logico.Factura;
import logico.Sistema;

public class Principal extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final Color NEGRO_BARRA = new Color(0, 5, 33);
	private static final Color NEGRO_FONDO = new Color(2, 12, 71);
	private static final Color GRIS_PANEL = new Color(1, 31, 101);
	private static final Color GRIS_RESALTADO = new Color(32, 120, 207);
	private static final Color AZUL_BOTON = new Color(14, 78, 178);

	private static final Color BLANCO_TEXTO = new Color(248, 250, 252);
	private static final Color BORDE = new Color(32, 120, 207);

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

			UIManager.put("MenuBar.background", NEGRO_BARRA);
			UIManager.put("MenuBar.foreground", BLANCO_TEXTO);
			UIManager.put("MenuBar.font", fuenteMenu);

			UIManager.put("Menu.background", NEGRO_BARRA);
			UIManager.put("Menu.foreground", BLANCO_TEXTO);
			UIManager.put("Menu.selectionBackground", GRIS_RESALTADO);
			UIManager.put("Menu.selectionForeground", BLANCO_TEXTO);
			UIManager.put("Menu.font", fuenteMenu);

			UIManager.put("PopupMenu.background", NEGRO_BARRA);
			UIManager.put("PopupMenu.foreground", BLANCO_TEXTO);

			UIManager.put("MenuItem.background", NEGRO_BARRA);
			UIManager.put("MenuItem.foreground", BLANCO_TEXTO);
			UIManager.put("MenuItem.selectionBackground", GRIS_RESALTADO);
			UIManager.put("MenuItem.selectionForeground", BLANCO_TEXTO);
			UIManager.put("MenuItem.font", fuenteItem);

			UIManager.put("ComboBox.background", NEGRO_FONDO);
			UIManager.put("ComboBox.foreground", BLANCO_TEXTO);
			UIManager.put("ComboBox.selectionBackground", GRIS_RESALTADO);
			UIManager.put("ComboBox.selectionForeground", BLANCO_TEXTO);

			UIManager.put("Panel.background", GRIS_PANEL);
			UIManager.put("OptionPane.background", GRIS_PANEL);
			UIManager.put("OptionPane.messageForeground", BLANCO_TEXTO);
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

		setBackground(SystemColor.menu);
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
				g.setColor(NEGRO_BARRA);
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
		contentPane.setBackground(GRIS_PANEL);
		contentPane.setForeground(SystemColor.scrollbar);
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		panelGraficas = new PanelGraficas();
		panelGraficas.setVisible(false);
		contentPane.add(panelGraficas, BorderLayout.CENTER);

		panelRespaldo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelRespaldo.setBackground(GRIS_PANEL);
		panelRespaldo.setVisible(false);

		btnGuardarRespaldo = new JButton("Guardar Respaldo");
		btnGuardarRespaldo.setBackground(AZUL_BOTON);
		btnGuardarRespaldo.setForeground(Color.WHITE);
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
		menu.setForeground(BLANCO_TEXTO);
		menu.setBackground(NEGRO_BARRA);
		menu.setOpaque(true);
		menu.setBorder(new EmptyBorder(4, 12, 4, 12));

		menu.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				menu.setBackground(GRIS_RESALTADO);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (!menu.isSelected() && !menu.isPopupMenuVisible()) {
					menu.setBackground(NEGRO_BARRA);
				}
			}
		});

		JPopupMenu popup = menu.getPopupMenu();
		popup.setBackground(NEGRO_BARRA);
		popup.setBorder(BorderFactory.createLineBorder(GRIS_PANEL));

		popup.addPopupMenuListener(new PopupMenuListener() {
			@Override
			public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
				menu.setBackground(GRIS_RESALTADO);
				popup.setPreferredSize(null);
				int anchoRequerido = popup.getPreferredSize().width + 16;
				int anchoMinimo = menu.getWidth();
				int anchoFinal = Math.max(anchoRequerido, anchoMinimo);
				int altoActual = popup.getPreferredSize().height;
				popup.setPreferredSize(new Dimension(anchoFinal, altoActual));
			}

			@Override
			public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
				menu.setBackground(NEGRO_BARRA);
			}

			@Override
			public void popupMenuCanceled(PopupMenuEvent e) {
				menu.setBackground(NEGRO_BARRA);
			}
		});

		for (int i = 0; i < menu.getMenuComponentCount(); i++) {
			if (menu.getMenuComponent(i) instanceof JMenuItem) {
				JMenuItem item = (JMenuItem) menu.getMenuComponent(i);
				item.setFont(fuenteItem);
				item.setForeground(BLANCO_TEXTO);
				item.setOpaque(true);
				item.setBackground(NEGRO_BARRA);
				item.setBorder(new EmptyBorder(6, 12, 6, 12));

				item.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseEntered(MouseEvent e) {
						item.setBackground(GRIS_RESALTADO);
					}

					@Override
					public void mouseExited(MouseEvent e) {
						item.setBackground(NEGRO_BARRA);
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
			((JFrame) ventana).getContentPane().setBackground(GRIS_PANEL);
		} else if (ventana instanceof javax.swing.JDialog) {
			((javax.swing.JDialog) ventana).getContentPane().setBackground(GRIS_PANEL);
		}
		estilizarComponenteRecursivo(ventana);
	}

	private void estilizarComponenteRecursivo(Component comp) {
		if (comp instanceof ChartPanel) {
			return;
		}

		comp.setFont(FUENTE);

		if (comp instanceof JPanel) {
			comp.setBackground(GRIS_PANEL);
			comp.setForeground(BLANCO_TEXTO);
		} else if (comp instanceof JLabel) {
			comp.setForeground(BLANCO_TEXTO);
			comp.setFont(FUENTE_TITULO);
		} else if (comp instanceof JButton) {
			JButton btn = (JButton) comp;
			btn.setBackground(AZUL_BOTON);
			btn.setForeground(Color.WHITE);
			btn.setFocusPainted(false);
			btn.setBorderPainted(false);
			btn.setOpaque(true);
			btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
		} else if (comp instanceof JTextField) {
			JTextField txt = (JTextField) comp;
			txt.setBackground(NEGRO_FONDO);
			txt.setForeground(BLANCO_TEXTO);
			txt.setCaretColor(BLANCO_TEXTO);
			txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE, 1),
					BorderFactory.createEmptyBorder(6, 8, 6, 8)));
		} else if (comp instanceof JTextArea) {
			JTextArea txt = (JTextArea) comp;
			txt.setBackground(NEGRO_FONDO);
			txt.setForeground(BLANCO_TEXTO);
			txt.setCaretColor(BLANCO_TEXTO);
			txt.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
					BorderFactory.createEmptyBorder(5, 8, 5, 8)));
		} else if (comp instanceof JComboBox) {
			JComboBox<?> combo = (JComboBox<?>) comp;
			combo.setOpaque(true);
			combo.setBackground(NEGRO_FONDO);
			combo.setForeground(BLANCO_TEXTO);
			combo.setBorder(BorderFactory.createLineBorder(BORDE));

			for (Component hijoCombo : combo.getComponents()) {
				if (!(hijoCombo instanceof JButton)) {
					hijoCombo.setBackground(NEGRO_FONDO);
					hijoCombo.setForeground(BLANCO_TEXTO);
					if (hijoCombo instanceof JComponent) {
						((JComponent) hijoCombo).setOpaque(true);
					}
				}
			}

			if (combo.getEditor() != null && combo.getEditor().getEditorComponent() != null) {
				Component editorComp = combo.getEditor().getEditorComponent();
				editorComp.setBackground(NEGRO_FONDO);
				editorComp.setForeground(BLANCO_TEXTO);
				if (editorComp instanceof JTextField) {
					((JTextField) editorComp).setCaretColor(BLANCO_TEXTO);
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
						lbl.setBackground(GRIS_RESALTADO);
						lbl.setForeground(BLANCO_TEXTO);
					} else {
						lbl.setBackground(NEGRO_FONDO);
						lbl.setForeground(BLANCO_TEXTO);
					}
					return lbl;
				}
			});
		} else if (comp instanceof JTable) {
			JTable tabla = (JTable) comp;
			tabla.setBackground(NEGRO_FONDO);
			tabla.setForeground(BLANCO_TEXTO);
			tabla.setRowHeight(28);
			tabla.setSelectionBackground(GRIS_RESALTADO);
			tabla.setSelectionForeground(BLANCO_TEXTO);

			if (tabla.getTableHeader() != null) {
				tabla.getTableHeader().setBackground(NEGRO_BARRA);
				tabla.getTableHeader().setForeground(BLANCO_TEXTO);
				tabla.getTableHeader().setFont(FUENTE_TITULO);
			}
		} else if (comp instanceof JScrollPane) {
			JScrollPane sp = (JScrollPane) comp;
			sp.getViewport().setBackground(NEGRO_FONDO);
		} else if (comp instanceof JCheckBox) {
			JCheckBox chk = (JCheckBox) comp;
			chk.setBackground(GRIS_PANEL);
			chk.setForeground(BLANCO_TEXTO);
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