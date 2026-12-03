package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import logico.Administrativo;
import logico.Empleado;
import logico.Sistema;

public class Login extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color GRIS_FONDO = new Color(198, 203, 210);
	private static final Color BEIGE_TARJETA = new Color(244, 239, 229);
	private static final Color BEIGE_CAMPO = new Color(248, 244, 236);
	private static final Color AZUL_MARINO = new Color(15, 37, 74);
	private static final Color AZUL_MARINO_CLARO = new Color(28, 60, 112);
	private static final Color BLANCO_TEXTO = new Color(252, 253, 255);
	private static final Color BORDE_BEIGE = new Color(204, 194, 176);
	private static final Color TEXTO_SUAVE = new Color(82, 96, 120);

	private static final Font FUENTE_TITULO_GRANDE = new Font("Segoe UI", Font.BOLD, 24);
	private static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
	private static final Font FUENTE_LABEL = new Font("Segoe UI", Font.BOLD, 13);
	private static final Font FUENTE_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
	private static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 14);

	private JPanel contentPane;
	private JPanel panelCard;
	private JLabel lblInfoCentro;
	private JTextField usuarioTxt;
	private JPasswordField contrasenaPsf;
	private JButton loginBtn;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				cargarDatosIniciales();
				try {
					Login dialog = new Login(null, true);
					dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
					dialog.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public static void cargarDatosIniciales() {
		boolean archivoCargado = false;

		try (FileInputStream data = new FileInputStream("data.dat");
				ObjectInputStream dataRead = new ObjectInputStream(data)) {

			Sistema temp = (Sistema) dataRead.readObject();
			if (temp != null) {
				Sistema.setSistema(temp);
				archivoCargado = true;
			}
		} catch (FileNotFoundException e) {
			System.out.println("No se encontro data.dat, se creara uno nuevo.");
		} catch (IOException | ClassNotFoundException e) {
			e.printStackTrace();
		}

		boolean agregoAdmin = asegurarAdminPorDefecto();
		Sistema.getInstance().setUsuarioLogueado(null);

		if (!archivoCargado || agregoAdmin) {
			guardarDatosIniciales();
		}
	}

	private static boolean asegurarAdminPorDefecto() {
		if (Sistema.getInstance().getMisEmpleados() == null) {
			return false;
		}

		for (Empleado emp : Sistema.getInstance().getMisEmpleados()) {
			if (emp instanceof Administrativo && "Admin".equals(emp.getNombre())) {
				return false;
			}
		}

		Empleado aux = new Administrativo("EMP-1", "Admin", "Admin", "Administrador", 0, 0f, new Date(), 0f);
		Sistema.getInstance().registrarEmpleado(aux);
		return true;
	}

	private static void guardarDatosIniciales() {
		try (FileOutputStream data2 = new FileOutputStream("data.dat");
				ObjectOutputStream dataWrite = new ObjectOutputStream(data2)) {

			dataWrite.writeObject(Sistema.getInstance());
			dataWrite.flush();
		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}

	public Login(Frame owner, boolean modal) {
		super(owner, "Iniciar Sesión - AT&T", modal);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setSize(815, 690);
		setResizable(false);
		setLocationRelativeTo(owner);

		contentPane = new JPanel();
		contentPane.setBackground(GRIS_FONDO);
		contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
		contentPane.setLayout(new BorderLayout(0, 0));
		setContentPane(contentPane);

		JPanel panelFondo = new JPanel();
		panelFondo.setBackground(GRIS_FONDO);
		panelFondo.setLayout(null);
		contentPane.add(panelFondo, BorderLayout.CENTER);

		panelCard = new JPanel();
		panelCard.setBackground(BEIGE_TARJETA);
		panelCard.setBounds(195, 75, 400, 480);
		panelCard.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE_BEIGE, 2),
				new EmptyBorder(25, 35, 25, 35)));
		panelCard.setLayout(null);
		panelFondo.add(panelCard);

		lblInfoCentro = new JLabel("AT&T", SwingConstants.CENTER);
		lblInfoCentro.setFont(FUENTE_TITULO_GRANDE);
		lblInfoCentro.setForeground(AZUL_MARINO);
		lblInfoCentro.setBounds(50, 20, 300, 36);
		panelCard.add(lblInfoCentro);

		JLabel lblSubtitulo = new JLabel("Iniciar Sesión en el Sistema", SwingConstants.CENTER);
		lblSubtitulo.setFont(FUENTE_SUBTITULO);
		lblSubtitulo.setForeground(TEXTO_SUAVE);
		lblSubtitulo.setBounds(50, 58, 300, 22);
		panelCard.add(lblSubtitulo);

		JPanel lineaDivisoria = new JPanel();
		lineaDivisoria.setBackground(BORDE_BEIGE);
		lineaDivisoria.setBounds(65, 92, 270, 2);
		panelCard.add(lineaDivisoria);

		JLabel lblUsuario = new JLabel("Usuario");
		lblUsuario.setFont(FUENTE_LABEL);
		lblUsuario.setForeground(AZUL_MARINO);
		lblUsuario.setBounds(50, 120, 300, 20);
		panelCard.add(lblUsuario);

		usuarioTxt = new JTextField();
		usuarioTxt.setFont(FUENTE_INPUT);
		usuarioTxt.setBackground(BEIGE_CAMPO);
		usuarioTxt.setForeground(AZUL_MARINO);
		usuarioTxt.setCaretColor(AZUL_MARINO);
		usuarioTxt.setBounds(50, 146, 300, 38);
		usuarioTxt.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE_BEIGE, 1),
				new EmptyBorder(5, 10, 5, 10)));
		panelCard.add(usuarioTxt);

		JLabel lblContrasena = new JLabel("Contraseña");
		lblContrasena.setFont(FUENTE_LABEL);
		lblContrasena.setForeground(AZUL_MARINO);
		lblContrasena.setBounds(50, 204, 300, 20);
		panelCard.add(lblContrasena);

		contrasenaPsf = new JPasswordField();
		contrasenaPsf.setFont(FUENTE_INPUT);
		contrasenaPsf.setBackground(BEIGE_CAMPO);
		contrasenaPsf.setForeground(AZUL_MARINO);
		contrasenaPsf.setCaretColor(AZUL_MARINO);
		contrasenaPsf.setBounds(50, 230, 300, 38);
		contrasenaPsf.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDE_BEIGE, 1),
				new EmptyBorder(5, 10, 5, 10)));
		panelCard.add(contrasenaPsf);

		loginBtn = new JButton("INICIAR SESIÓN");
		loginBtn.setFont(FUENTE_BOTON);
		loginBtn.setBackground(AZUL_MARINO);
		loginBtn.setForeground(BLANCO_TEXTO);
		loginBtn.setFocusPainted(false);
		loginBtn.setBorderPainted(false);
		loginBtn.setOpaque(true);
		loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		loginBtn.setBounds(50, 305, 300, 44);
		loginBtn.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				loginBtn.setBackground(AZUL_MARINO_CLARO);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				loginBtn.setBackground(AZUL_MARINO);
			}
		});
		loginBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				intentarLogin();
			}
		});
		panelCard.add(loginBtn);

		KeyAdapter enterListener = new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					intentarLogin();
				}
			}
		};
		usuarioTxt.addKeyListener(enterListener);
		contrasenaPsf.addKeyListener(enterListener);

		JLabel lblAyuda = new JLabel("Acceso restringido a usuarios autorizados", SwingConstants.CENTER);
		lblAyuda.setFont(new Font("Segoe UI", Font.ITALIC, 12));
		lblAyuda.setForeground(TEXTO_SUAVE);
		lblAyuda.setBounds(50, 380, 300, 22);
		panelCard.add(lblAyuda);
	}

	private void intentarLogin() {
		String usuario = usuarioTxt.getText().trim();
		String contrasena = new String(contrasenaPsf.getPassword());

		if (Sistema.getInstance().confirmarLogin(usuario, contrasena)) {
			dispose();
		} else {
			JOptionPane.showMessageDialog(
					Login.this,
					"Usuario o contraseña incorrectos.",
					"Error de acceso",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}