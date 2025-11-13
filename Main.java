import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanelContainer;

    private LoginPanel loginPanel;
    private MainMenuPanel mainMenuPanel;
    private GamePanel gamePanel;
    private LeaderboardPanel leaderboardPanel;
    private GameEndPanel gameEndPanel;
    

    private int currentUserId;
    private String currentUsername;

    public Main() {
        setTitle("Typing Dash Competition");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanelContainer = new JPanel(cardLayout);

        loginPanel = new LoginPanel(this);
        mainPanelContainer.add(loginPanel, "login");

        mainMenuPanel = new MainMenuPanel(this);
        mainPanelContainer.add(mainMenuPanel, "menu");

        gamePanel = new GamePanel(this);
        mainPanelContainer.add(gamePanel, "game");

        leaderboardPanel = new LeaderboardPanel(this);
        mainPanelContainer.add(leaderboardPanel, "leaderboard");
        
        gameEndPanel = new GameEndPanel(this);
        mainPanelContainer.add(gameEndPanel, "game_end");

        add(mainPanelContainer);

        cardLayout.show(mainPanelContainer, "login");
    }

    public void showPanel(String panelName) {
        cardLayout.show(mainPanelContainer, panelName);
    }
    
    public void onLoginSuccess(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;
        
        mainMenuPanel.setWelcomeMessage("Selamat datang, " + username);
        
        showPanel("menu");
    }

    public void logout() {
        this.currentUserId = 0;
        this.currentUsername = null;
        showPanel("login");
    }

    public int getCurrentUserId() {
        return currentUserId;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }
    
    public LeaderboardPanel getLeaderboardPanel() {
        return leaderboardPanel;
    }

    public GameEndPanel getGameEndPanel() {
    return gameEndPanel;  
    }

    public void restartGame() {
    showPanel("game");
    gamePanel.onPanelShown();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}