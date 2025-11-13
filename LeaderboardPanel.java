import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LeaderboardPanel extends JPanel {

    private Main mainApp;
    private KoneksiDatabase db;

    private JTable tabelLeaderboard;
    private DefaultTableModel modelTabel;
    private JButton kembaliButton;

    private static final Color BG_COLOR = new Color(34, 34, 34);
    private static final Color TEXT_COLOR = new Color(255, 193, 7);
    private static final Color BTN_COLOR = new Color(255, 193, 7);
    private static final Color BTN_TEXT_COLOR = Color.BLACK;
    private static final Color TABLE_BG_COLOR = new Color(45, 45, 45); 
    private static final Color TABLE_GRID_COLOR = new Color(70, 70, 70); 
    private static final Color TABLE_TEXT_COLOR = Color.WHITE; 

    public LeaderboardPanel(Main mainApp) {
        this.mainApp = mainApp;
        this.db = new KoneksiDatabase();
        initGUI();
    }

    private void initGUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_COLOR);
       
        setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

  
        JLabel titleLabel = new JLabel("Top 10 Leaderboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); 
        add(titleLabel, BorderLayout.NORTH);

        String[] namaKolom = {"Username", "WPM", "Akurasi (%)", "Waktu"};
        
        modelTabel = new DefaultTableModel(namaKolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelLeaderboard = new JTable(modelTabel);
        
       
        tabelLeaderboard.setFont(new Font("Arial", Font.PLAIN, 14));
        tabelLeaderboard.setRowHeight(30); 
        tabelLeaderboard.setBackground(TABLE_BG_COLOR);
        tabelLeaderboard.setForeground(TABLE_TEXT_COLOR);
        tabelLeaderboard.setGridColor(TABLE_GRID_COLOR);
        tabelLeaderboard.setShowVerticalLines(false); 
        tabelLeaderboard.setFillsViewportHeight(true); 
        
        
        tabelLeaderboard.setFocusable(false);
        tabelLeaderboard.setRowSelectionAllowed(false);
        
   
        JTableHeader tableHeader = tabelLeaderboard.getTableHeader();
        tableHeader.setFont(new Font("Arial", Font.BOLD, 16));
        tableHeader.setBackground(BTN_COLOR);
        tableHeader.setForeground(BTN_TEXT_COLOR); 
        tableHeader.setReorderingAllowed(false); 
        tableHeader.setResizingAllowed(false); 
        tableHeader.setBorder(BorderFactory.createLineBorder(BTN_COLOR)); 

    
        JScrollPane scrollPane = new JScrollPane(tabelLeaderboard);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); 
        scrollPane.getViewport().setBackground(TABLE_BG_COLOR); 
        
        add(scrollPane, BorderLayout.CENTER);

        
        kembaliButton = new JButton("« Kembali ke Menu"); 
        kembaliButton.setBackground(BTN_COLOR);
        kembaliButton.setForeground(BTN_TEXT_COLOR);
        kembaliButton.setFont(new Font("Arial", Font.BOLD, 16));
        kembaliButton.setFocusPainted(false); 
        kembaliButton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); 
        
        kembaliButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainApp.showPanel("menu");
            }
        });
        
     
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); 
        bottomPanel.add(kembaliButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }


    public void onPanelShown() { 
        modelTabel.setRowCount(0);
       
        List<Object[]> leaderboardData = db.getLeaderboard();
        for (Object[] row : leaderboardData) { 
            row[1] = String.format("%.0f", row[1]); 
            row[2] = String.format("%.2f%%", row[2]);       
           
            modelTabel.addRow(row); 
        }
    }
}