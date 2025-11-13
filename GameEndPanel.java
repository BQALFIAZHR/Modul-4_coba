import javax.swing.*;
import java.awt.*;

public class GameEndPanel extends JPanel {

    private Main mainApp;

    private JLabel titleLabel;
    private JLabel wpmLabel;
    private JLabel accuracyLabel;
    private JButton playAgainButton;
    private JButton menuButton;

    private static final Color BG_COLOR = new Color(34, 34, 34);
    private static final Color TEXT_COLOR = new Color(255, 193, 7);
    private static final Color BTN_BG_COLOR = new Color(45, 45, 45);

    public GameEndPanel(Main mainApp) {
        this.mainApp = mainApp;
        initGUI();
    }

    private void initGUI() {
        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); 

   
        titleLabel = new JLabel("Game Selesai!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 40));
        titleLabel.setForeground(TEXT_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

       
        wpmLabel = new JLabel("WPM: 0");
        wpmLabel.setFont(new Font("Arial", Font.PLAIN, 22));
        wpmLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        add(wpmLabel, gbc);

       
        accuracyLabel = new JLabel("Akurasi: 0.00%");
        accuracyLabel.setFont(new Font("Arial", Font.PLAIN, 22));
        accuracyLabel.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 40, 10); 
        add(accuracyLabel, gbc);

       
        gbc.insets = new Insets(10, 10, 10, 10);

      
        playAgainButton = new JButton("Main Lagi");
        styleButton(playAgainButton);
        gbc.gridy = 3;
        add(playAgainButton, gbc);
        playAgainButton.addActionListener(e -> mainApp.restartGame()); 

       
        menuButton = new JButton("Kembali ke Menu");
        styleButton(menuButton);
        gbc.gridy = 4;
        add(menuButton, gbc);
        menuButton.addActionListener(e -> mainApp.showPanel("menu"));
    }

   
    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBackground(BTN_BG_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setFocusPainted(false);
        //button.setBorder(BorderFactory.createLineBorder(TEXT_COLOR, 1));
        button.setPreferredSize(new Dimension(250, 50));
    }

 
    public void setResults(String title, double wpm, double accuracy) {
        titleLabel.setText(title);
        wpmLabel.setText(String.format("WPM: %.0f", wpm));
        accuracyLabel.setText(String.format("Akurasi: %.2f%%", accuracy));
    }
}