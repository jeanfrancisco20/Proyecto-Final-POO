package visual;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

import logico.Administrativo;
import logico.Empleado;
import logico.Sistema;
import javax.swing.ImageIcon;



public class Login extends JDialog {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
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

		Empleado aux = new Administrativo("1", "Admin", "Admin", "Administrador", 0, 0f, new Date(), 0f);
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
		super(owner, "Iniciar Sesión", modal);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 1110, 718);
		setLocationRelativeTo(owner);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 0));

		JPanel panel = new JPanel();
		panel.setBorder(new TitledBorder(null, "", TitledBorder.LEADING, TitledBorder.TOP, null, null));
		contentPane.add(panel, BorderLayout.CENTER);
		panel.setLayout(null);

		JLabel lblNewLabel = new JLabel("Usuario:");
		lblNewLabel.setBounds(419, 201, 83, 16);
		panel.add(lblNewLabel);

		JLabel lblNewLabel_1 = new JLabel("Contraseña:");
		lblNewLabel_1.setBounds(419, 265, 104, 16);
		panel.add(lblNewLabel_1);

		usuarioTxt = new JTextField();
		usuarioTxt.setBounds(419, 227, 193, 22);
		panel.add(usuarioTxt);
		usuarioTxt.setColumns(10);

		contrasenaPsf = new JPasswordField();
		contrasenaPsf.setBounds(419, 292, 193, 22);
		panel.add(contrasenaPsf);

		loginBtn = new JButton("Login");
		loginBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String usuario = usuarioTxt.getText().trim();
				String contrasena = new String(contrasenaPsf.getPassword());

				if (Sistema.getInstance().confirmarLogin(usuario, contrasena)) {
					dispose();
				} else {
					JOptionPane.showMessageDialog(
						Login.this,
						"Usuario o contraseña incorrectos.",
						"Error de acceso",
						JOptionPane.ERROR_MESSAGE
					);
				}
			}
		});
		loginBtn.setBounds(468, 330, 97, 25);
		panel.add(loginBtn);
		
		JLabel lblNewLabel_3 = new JLabel("");
		lblNewLabel_3.setIcon(new ImageIcon(Login.class.getResource("/img/Fondo1.png")));
		lblNewLabel_3.setBounds(315, 131, 402, 302);
		panel.add(lblNewLabel_3);
		
		JLabel lblNewLabel_2 = new JLabel("");
		lblNewLabel_2.setIcon(new ImageIcon(Login.class.getResource("/img/Fondo2.png")));
		lblNewLabel_2.setBounds(0, 0, 1078, 652);
		panel.add(lblNewLabel_2);
	}
}
