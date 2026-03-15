import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthService auth = new AuthService();
    private final JTextField txtUser = new JTextField("admin");
    private final JPasswordField txtPass = new JPasswordField("1234");

    public LoginFrame() {
        setTitle("Login - Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);
        buildUI();
    }

    // UI
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        setContentPane(root);

        // Título
        JLabel title = new JLabel("Task Manager Demo");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        root.add(title, BorderLayout.NORTH);

        // Formulario
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(new EmptyBorder(18, 0, 18, 0));

        txtUser.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPass.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton btnLogin = new JButton("Entrar");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        JButton btnInfo = new JButton("Credenciales");
        btnInfo.setFont(new Font("Arial", Font.PLAIN, 12));

        form.add(new JLabel("Usuario:"));   form.add(txtUser);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(btnInfo);                   form.add(btnLogin);
        root.add(form, BorderLayout.CENTER);

        // Hint inferior
        JLabel hint = new JLabel("Tip: user=admin | pass=1234");
        hint.setForeground(new Color(90, 90, 90));
        root.add(hint, BorderLayout.SOUTH);

        // Eventos
        btnInfo.addActionListener(e ->
                AlertService.warning(this, "Usuario: admin\nContraseña: 1234"));
        btnLogin.addActionListener(e -> doLogin());
        txtPass.addActionListener(e -> doLogin());
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (auth.login(user, pass)) {
            AlertService.success(this, "Bienvenido, " + user);
            new TaskPageFrame(auth, new TaskServices()).setVisible(true);
            dispose();
        } else {
            AlertService.error(this, "Credenciales inválidas.");
        }
    }
}