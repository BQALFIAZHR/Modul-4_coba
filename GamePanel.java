import javax.swing.*;
import javax.swing.border.MatteBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;
import java.io.File;


public class GamePanel extends JPanel {

    private Main mainApp;
    private KoneksiDatabase db;

    private JLabel timerLabel, wpmLabel, userLabel, countdownLabel;
    private JTextPane paragraphPane;
    private JTextField inputField;
    private JButton menuButton;
    private JScrollPane scrollPane;
    

    private CardLayout gameCardLayout;
    private JPanel gameCardPanel; 


    private List<String> daftarSoal;
    private String currentSoal;
    private String[] wordsInSoal;
    private int currentWordIndex, countdownVal, totalCharBenar, totalCharKetik;

    private Thread gameThread, countdownThread;
    private Clip backgroundMusic;
    private volatile boolean isGameRunning;
    private volatile int timeLeft;


    private static final Color BG_COLOR = new Color(34, 34, 34);
    private static final Color TEXT_COLOR = new Color(180, 180, 180);
    private static final Color CORRECT_COLOR = Color.GREEN;
    private static final Color WRONG_COLOR = Color.RED;
    private static final Color BORDER_COLOR = new Color(255, 193, 7);
    private static final Color HIGHLIGHT_COLOR = new Color(70, 70, 70);
    private static final Color INPUT_BG_COLOR = new Color(45, 45, 45);
    private Style defaultStyle, highlightStyle;


    public GamePanel(Main mainApp) {
        this.mainApp = mainApp;
        this.db = new KoneksiDatabase();
        loadSoal();
        initGUI();
    }

    private void initGUI() {
     
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);


        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 10, 20, 10)
        ));
        
        menuButton = new JButton("« Menu");
        styleMenuButton(menuButton);
        menuButton.addActionListener(e -> {
            if (isGameRunning) stopGame(GameEndType.USER_QUIT);
            mainApp.showPanel("menu");
        });
        topPanel.add(menuButton, BorderLayout.WEST);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setOpaque(false);
        userLabel = new JLabel("User: ");
        wpmLabel = new JLabel("WPM: 0");
        timerLabel = new JLabel("Waktu: 60s");
        styleInfoLabel(userLabel);
        styleInfoLabel(wpmLabel);
        styleInfoLabel(timerLabel);
        statsPanel.add(timerLabel);
        statsPanel.add(wpmLabel);
        statsPanel.add(userLabel);
        topPanel.add(statsPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);


        JPanel gameAreaPanel = new JPanel(new GridBagLayout());
        gameAreaPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();

        JPanel gamePlayPanel = new JPanel(new BorderLayout(0, 10));
        gamePlayPanel.setOpaque(false);

        paragraphPane = new JTextPane() {
            @Override public boolean getScrollableTracksViewportWidth() { return true; }
        };
        paragraphPane.setEditable(false);
        paragraphPane.setFont(new Font("Times New Roman", Font.PLAIN, 20));
        paragraphPane.setBackground(INPUT_BG_COLOR);
        paragraphPane.setForeground(TEXT_COLOR);
        paragraphPane.setMargin(new Insets(15, 15, 15, 15));

        defaultStyle = paragraphPane.addStyle("Default", null);
        StyleConstants.setForeground(defaultStyle, TEXT_COLOR);
        highlightStyle = paragraphPane.addStyle("Highlight", null);
        StyleConstants.setBackground(highlightStyle, HIGHLIGHT_COLOR);

        scrollPane = new JScrollPane(paragraphPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        
        gamePlayPanel.add(scrollPane, BorderLayout.CENTER); 

        inputField = new JTextField();
        inputField.setFont(new Font("Courier New", Font.PLAIN, 18));
        inputField.setEnabled(false);
        inputField.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        inputField.setMargin(new Insets(10, 10, 10, 10));
        inputField.setBackground(INPUT_BG_COLOR);
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(BORDER_COLOR);
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                if (!isGameRunning) return;
                if (e.getKeyCode() == KeyEvent.VK_SPACE) cekAction();
            }
        });
        
        gamePlayPanel.add(inputField, BorderLayout.SOUTH); 

    
        JPanel countdownDisplayPanel = new JPanel(new BorderLayout(0, 10)); 
        countdownDisplayPanel.setOpaque(false);

    
        JPanel fakeSoalBox = new JPanel(new GridBagLayout()); 
        fakeSoalBox.setBackground(INPUT_BG_COLOR); 
        fakeSoalBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1)); 

        JLabel readyLabel = new JLabel("Ready???");
        readyLabel.setFont(new Font("Times New Roman", Font.PLAIN, 24)); 
        readyLabel.setForeground(TEXT_COLOR); 

        countdownLabel = new JLabel("3", SwingConstants.CENTER);
        countdownLabel.setFont(new Font("Times New Roman", Font.BOLD, 120));
        countdownLabel.setForeground(BORDER_COLOR);

        GridBagConstraints gbcCountdown = new GridBagConstraints();
        gbcCountdown.gridx = 0;
        gbcCountdown.gridy = 0;
        fakeSoalBox.add(readyLabel, gbcCountdown);
        fakeSoalBox.add(countdownLabel, gbcCountdown);

        countdownDisplayPanel.add(fakeSoalBox, BorderLayout.CENTER);


        JPanel fakeInputBox = new JPanel();
        fakeInputBox.setBackground(INPUT_BG_COLOR); 
        fakeInputBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        fakeInputBox.setPreferredSize(new Dimension(0, inputField.getPreferredSize().height)); 

        countdownDisplayPanel.add(fakeInputBox, BorderLayout.SOUTH);


        gameCardLayout = new CardLayout();
        gameCardPanel = new JPanel(gameCardLayout);
        gameCardPanel.setOpaque(false);
        gameCardPanel.add(gamePlayPanel, "GAME"); 
        gameCardPanel.add(countdownDisplayPanel, "COUNTDOWN"); 

        gameCardPanel.setPreferredSize(new Dimension(600, 300));


        gbc.gridx = 1; 
        gbc.weightx = 0.8; 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gameAreaPanel.add(gameCardPanel, gbc); 

        gbc.gridx = 0;
        gbc.weightx = 0.1;
        gameAreaPanel.add(Box.createGlue(), gbc);
        gbc.gridx = 2;
        gbc.weightx = 0.1;
        gameAreaPanel.add(Box.createGlue(), gbc);
        
        add(gameAreaPanel, BorderLayout.CENTER);
    }
    
    private void styleInfoLabel(JLabel label) {
        label.setForeground(BORDER_COLOR);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }
    private void styleMenuButton(JButton button) {
        button.setBackground(BORDER_COLOR);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }
    
    private void highlightCurrentWord(int wordIndex) { 
        if (wordIndex >= wordsInSoal.length) return; 
        StyledDocument doc = paragraphPane.getStyledDocument(); 
        int start = 0; for (int i = 0; i < wordIndex; i++) start += wordsInSoal[i].length() + 1; 
        int length = wordsInSoal[wordIndex].length(); 
        doc.setCharacterAttributes(start, length, highlightStyle, true); }
    private void highlightWord(int wordIndex, Color color) { 
        StyledDocument doc = paragraphPane.getStyledDocument(); 
        int start = 0; 
        for (int i = 0; i < wordIndex; i++) start += wordsInSoal[i].length() + 1; 
        int length = wordsInSoal[wordIndex].length(); 
        Style typedStyle = paragraphPane.addStyle("TypedStyle", null); 
        StyleConstants.setForeground(typedStyle, color); 
        StyleConstants.setBackground(typedStyle, INPUT_BG_COLOR); 
        doc.setCharacterAttributes(start, length, typedStyle, true); }
    public void onPanelShown() { 
        userLabel.setText("User: " + mainApp.getCurrentUsername()); 
        prepareGame(); 
        startCountdown(); 
    }
    private void loadSoal() { 
        daftarSoal = db.getSoal(); 
        if (daftarSoal == null || daftarSoal.isEmpty()) { 
            daftarSoal = new ArrayList<>(); 
            daftarSoal.add("Database soal kosong. Silakan isi tabel soal."); 
        } 
    }
    
    private void prepareGame() {
 
        gameCardLayout.show(gameCardPanel, "COUNTDOWN");
        
        paragraphPane.setText(""); 
        
        currentSoal = daftarSoal.get(new Random().nextInt(daftarSoal.size()));
        wordsInSoal = currentSoal.split(" ");
        currentWordIndex = 0;
        timeLeft = 60;
        isGameRunning = false;
        totalCharBenar = 0;
        totalCharKetik = 0;
        timerLabel.setText("Waktu: 60s");
        wpmLabel.setText("WPM: 0");
        inputField.setText("");
        inputField.setEnabled(false);
    }

    private void startCountdown() {
        countdownVal = 3;
        
        countdownLabel.setFont(new Font("Arial", Font.BOLD, 120)); 
        
        countdownThread = new Thread(() -> {
            try {
                while (countdownVal > 0) {
                    SwingUtilities.invokeLater(() -> countdownLabel.setText(String.valueOf(countdownVal)));
                    Thread.sleep(1000);
                    countdownVal--;
                }
                SwingUtilities.invokeLater(() -> {
                    countdownLabel.setFont(new Font("Arial", Font.BOLD, 100)); 
                    countdownLabel.setText("Go!");
                });
                Thread.sleep(500);
                SwingUtilities.invokeLater(() -> {
             
                    startGame(); 
                });
            } catch (InterruptedException e) {
                System.out.println("Countdown diinterupsi");
            }
        });
        countdownThread.start();
    }

    private void startGame() {
   
        gameCardLayout.show(gameCardPanel, "GAME");

        paragraphPane.setText(currentSoal);
        StyledDocument doc = paragraphPane.getStyledDocument();
        SimpleAttributeSet left = new SimpleAttributeSet();
        StyleConstants.setAlignment(left, StyleConstants.ALIGN_LEFT);
        doc.setParagraphAttributes(0, doc.getLength(), left, false);
        doc.setCharacterAttributes(0, currentSoal.length(), defaultStyle, true);
        highlightCurrentWord(0);
        isGameRunning = true;
        timeLeft = 60;
        inputField.setEnabled(true);
        inputField.requestFocusInWindow();
        playSound();
        System.out.println("Game dimulai!");
        gameThread = new Thread(() -> {
            try {
                while (isGameRunning && timeLeft > 0) {
                    Thread.sleep(1000);
                    timeLeft--;
                    SwingUtilities.invokeLater(this::updateTimer);
                }
                if (isGameRunning && timeLeft <= 0) {
                    SwingUtilities.invokeLater(() -> stopGame(GameEndType.TIMER_UP));
                }
            } catch (InterruptedException e) {
                System.out.println("Game thread diinterupsi");
            }
        });
        gameThread.start();
    }

    private void stopGame(GameEndType reason) {
        if (!isGameRunning) return;
        stopSound();
        isGameRunning = false;
        inputField.setEnabled(false);
        if (gameThread != null && gameThread.isAlive()) gameThread.interrupt();
        
        if (reason == GameEndType.USER_QUIT) {
          
            return;
        }
    
        double timeElapsed = (60.0 - timeLeft) / 60.0;
        double finalWPM = (timeElapsed == 0) ? 0 : (totalCharBenar / 5.0) / timeElapsed;
        double finalAccuracy = (totalCharKetik == 0) ? 0 : ((double) totalCharBenar / totalCharKetik) * 100.0;
        

        String title = (reason == GameEndType.TIMER_UP) ? "Waktu Habis!" : "Game Selesai!";
        

        saveScoretoDB(finalWPM, finalAccuracy);
    

        GameEndPanel endPanel = mainApp.getGameEndPanel();
    

        endPanel.setResults(title, finalWPM, finalAccuracy);
        
 
        mainApp.showPanel("game_end");
    }
    
    private void cekAction() {
        if (!isGameRunning || currentWordIndex >= wordsInSoal.length) return;
        String typedWord = inputField.getText().trim();
        if (typedWord.isEmpty()) return;
        String correctWord = wordsInSoal[currentWordIndex];
        totalCharKetik += typedWord.length();
        boolean isCorrect = typedWord.equals(correctWord);
        if (isCorrect) {
            totalCharBenar += correctWord.length();
            highlightWord(currentWordIndex, CORRECT_COLOR);
        } else {
            highlightWord(currentWordIndex, WRONG_COLOR);
        }
        totalCharKetik++; 
        if (isCorrect) totalCharBenar++; 
        updateWPM();
        currentWordIndex++;
        inputField.setText("");
        if (currentWordIndex < wordsInSoal.length) {
            highlightCurrentWord(currentWordIndex);
        } else {
            stopGame(GameEndType.PARAGRAPH_COMPLETE);
        }
    }
    
    private void updateTimer() { timerLabel.setText("Waktu: " + timeLeft + "s"); }
    
    private void updateWPM() {
        if (timeLeft == 60) return;
        double timeElapsed = (60.0 - timeLeft) / 60.0;
        double wpm = (totalCharBenar / 5.0) / timeElapsed;
        wpmLabel.setText(String.format("WPM: %.0f", wpm));
    }
    
    private void playSound() {
        try {
            if (backgroundMusic != null && backgroundMusic.isRunning()) backgroundMusic.stop();
            File audioFile = new File("assets/background_music.wav");
            if (audioFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(audioStream);
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
                backgroundMusic.start();
            } else {
                System.err.println("File musik tidak ditemukan.");
            }
        } catch (Exception e) {
            System.err.println("Error memutar musik: " + e.getMessage());
        }
    }
    
    private void stopSound() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
            backgroundMusic.close();
        }
    }
    
    private void saveScoretoDB(double wpm, double accuracy) {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                db.saveScore(mainApp.getCurrentUserId(), wpm, accuracy);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    System.out.println("Skor berhasil disimpan.");
                } catch (Exception e) {
                    System.err.println("Gagal menyimpan skor: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
}