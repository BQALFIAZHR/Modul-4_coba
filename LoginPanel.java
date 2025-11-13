import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginPanel extends JPanel implements ActionListener {

    private Main mainApp; 
    private KoneksiDatabase db;

   
    private JTextField usnField;
    private JPasswordField passField;
    private JButton loginButton;
    private JButton registerButton;

   
    private static final Color BG_COLOR = new Color(34, 34, 34); 
    private static final Color TEXT_COLOR = new Color(255, 193, 7); 
    private static final Color TEXT_COLOR1 = new Color(255, 255, 255); 
    private static final Color BTN_COLOR = new Color(255, 193, 7);
    private static final Color BTN_TEXT_COLOR = Color.BLACK;

   
    private static final Color INPUT_BG_COLOR = new Color(45, 45, 45);
    private static final Color INPUT_BORDER_COLOR = new Color(255, 193, 7);
    private static final Color FIELD_TEXT_COLOR = Color.WHITE;
  

    public LoginPanel(Main mainApp) {
        this.mainApp = mainApp;
        this.db = new KoneksiDatabase(); 
        
        initGUI();
    }

    private void initGUI() {
      
        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10); 
        gbc.fill = GridBagConstraints.HORIZONTAL;

      
        JLabel titleLabel = new JLabel("Welcome to Typing Dash");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; 
        add(titleLabel, gbc);

      
        JLabel usnLabel = new JLabel("Username:");
        usnLabel.setForeground(TEXT_COLOR1 ); 
        usnLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1; 
        add(usnLabel, gbc);

       
        usnField = new JTextField(20);
        usnField.setFont(new Font("Arial", Font.PLAIN, 16));
      
        usnField.setBackground(INPUT_BG_COLOR);
        usnField.setForeground(FIELD_TEXT_COLOR);
        usnField.setCaretColor(TEXT_COLOR); 
        usnField.setBorder(BorderFactory.createLineBorder(INPUT_BORDER_COLOR, 1));
        usnField.setMargin(new Insets(5, 5, 5, 5)); 
      
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(usnField, gbc);

       
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(TEXT_COLOR1 ); 
        passLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(passLabel, gbc);

      
        passField = new JPasswordField(20);
        passField.setFont(new Font("Arial", Font.PLAIN, 16));

        passField.setBackground(INPUT_BG_COLOR);
        passField.setForeground(FIELD_TEXT_COLOR);
        passField.setCaretColor(TEXT_COLOR); // Warn
        passField.setBorder(BorderFactory.createLineBorder(INPUT_BORDER_COLOR, 1));
        passField.setMargin(new Insets(5, 5, 5, 5)); 
 
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passField, gbc);

 
        loginButton = new JButton("Login");
        styleButton(loginButton);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 5, 10); 
        add(loginButton, gbc);

        registerButton = new JButton("Register");
        styleButton(registerButton);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(5, 10, 5, 10); 
        add(registerButton, gbc);

        
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
    }

    private void styleButton(JButton button) {
        button.setBackground(BTN_COLOR);
        button.setForeground(BTN_TEXT_COLOR);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            processLogin();
        } else if (e.getSource() == registerButton) {
            processRegister();
        }
    }

    private void processLogin() {
        String username = usnField.getText();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password tidak boleh kosong.", "Login Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = db.loginUser(username, password);

        if (userId != -1) {
      
            JOptionPane.showMessageDialog(this, "Login berhasil!", "Login Sukses", JOptionPane.INFORMATION_MESSAGE);
            mainApp.onLoginSuccess(userId, username); 
            mainApp.showPanel("menu"); 
            resetFields();
        } else {
           
            JOptionPane.showMessageDialog(this, "Username atau password salah.", "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processRegister() {
        String username = usnField.getText();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password tidak boleh kosong.", "Registrasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = db.registerUser(username, password);

        if (success) {
            JOptionPane.showMessageDialog(this, "Registrasi berhasil! Silakan login.", "Registrasi Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFields();
        } else {
            JOptionPane.showMessageDialog(this, "Registrasi gagal. Username mungkin sudah digunakan.", "Registrasi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Sesuai UML
    private void resetFields() {
        usnField.setText("");
        passField.setText("");
    }
}