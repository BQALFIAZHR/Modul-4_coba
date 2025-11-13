import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuPanel extends JPanel implements ActionListener {

    private Main mainApp;

    private JLabel welcomeLabel;
    private JButton startButton;
    private JButton leaderboardButton;
    private JButton logoutButton;

    private static final Color BG_COLOR = new Color(34, 34, 34);
    private static final Color TEXT_COLOR = new Color(180, 180, 180);
    private static final Color BTN_COLOR = new Color(255, 193, 7);
    private static final Color BTN_TEXT_COLOR = Color.BLACK;
    
    private static final Color LOGOUT_BG_COLOR = new Color(45, 45, 45);

    public MainMenuPanel(Main mainApp) {
        this.mainApp = mainApp;
        initGUI();
    }

    private void initGUI() {
        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        welcomeLabel = new JLabel("Selamat datang, ");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(TEXT_COLOR);
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 30, 10);
        add(welcomeLabel, gbc);

        gbc.insets = new Insets(10, 10, 10, 10);

        startButton = new JButton("Mulai Main");
        styleButton(startButton);
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(startButton, gbc);

        leaderboardButton = new JButton("Lihat Leaderboard");
        styleButton(leaderboardButton);
        gbc.gridy = 2;
        add(leaderboardButton, gbc);

        logoutButton = new JButton("Logout");
        styleButton(logoutButton);
        
        logoutButton.setBackground(LOGOUT_BG_COLOR);
        logoutButton.setForeground(TEXT_COLOR);
        
        gbc.gridy = 3;
        add(logoutButton, gbc);

        startButton.addActionListener(this);
        leaderboardButton.addActionListener(this);
        logoutButton.addActionListener(this);
    }

    private void styleButton(JButton button) {
        button.setBackground(BTN_COLOR);
        button.setForeground(BTN_TEXT_COLOR);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(250, 50));
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public void setWelcomeMessage(String message) {
        welcomeLabel.setText(message);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startButton) {
            mainApp.showPanel("game");
            mainApp.getGamePanel().onPanelShown();
            
        } else if (e.getSource() == leaderboardButton) {
            mainApp.showPanel("leaderboard");
            mainApp.getLeaderboardPanel().onPanelShown();
            
        } else if (e.getSource() == logoutButton) {
            mainApp.logout();
        }
    }
}