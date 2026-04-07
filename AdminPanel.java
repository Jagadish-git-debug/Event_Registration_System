import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AdminPanel extends JFrame {
    private String user;
    private JPanel rightContentPanel; 
    private CardLayout cardLayout;
    private JLabel currentViewTitle;

    public AdminPanel(String user) {
        this.user = user;
        setTitle("Admin Dashboard - Management System");
        setExtendedState(MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Main background color (GitHub-style Light Theme)
        Color bgLight = new Color(246, 248, 250);
        Color borderLight = new Color(216, 222, 228);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(bgLight);
        setContentPane(mainContainer);

        // --- SIDEBAR ---
        JPanel sidebar = new JPanel();
        // Increased sidebar width to accommodate larger buttons
        sidebar.setPreferredSize(new Dimension(300, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE); 
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, borderLight)); 

        // Dashboard Logo/Title Section
        sidebar.add(Box.createVerticalStrut(30));
        JLabel menuTitle = new JLabel("DASHBOARD");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        menuTitle.setForeground(new Color(31, 35, 40)); 
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(40));

        // Navigation Buttons - Increased size and spacing
        addSidebarButton(sidebar, "Event Details", "VIEW_EVENTS");
        addSidebarButton(sidebar, "Registered Users", "VIEW_REGS");
        addSidebarButton(sidebar, "Add New Event", "ADD_EVENT");
        addSidebarButton(sidebar, "Delete Event", "DEL_EVENT");
        addSidebarButton(sidebar, "Credentials", "CREDENTIALS");

        sidebar.add(Box.createVerticalGlue());
        
        // --- LOGOUT BUTTON ---
        JButton logoutBtn = new JButton("LOGOUT");
        styleLogoutButton(logoutBtn);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to logout?", "Logout Confirmation", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose(); 
                new HomePage().setVisible(true); 
            }
        });
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(30));

        // --- CONTENT AREA (Header + Cards) ---
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);

        // Dynamic Header
        JPanel contentHeader = new JPanel(new BorderLayout());
        contentHeader.setBackground(Color.WHITE);
        contentHeader.setPreferredSize(new Dimension(getWidth(), 80));
        contentHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderLight));
        contentHeader.setBorder(BorderFactory.createCompoundBorder(
            contentHeader.getBorder(), new EmptyBorder(0, 30, 0, 30)));

        currentViewTitle = new JLabel("Welcome Overview");
        currentViewTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        currentViewTitle.setForeground(new Color(31, 35, 40));
        contentHeader.add(currentViewTitle, BorderLayout.WEST);

        // Center Content with CardLayout
        cardLayout = new CardLayout();
        rightContentPanel = new JPanel(cardLayout);
        rightContentPanel.setOpaque(false);
        rightContentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Module Initialization
        rightContentPanel.add(createWelcomePage(), "WELCOME");
        
        // This block initializes your existing project classes
        try {
            rightContentPanel.add(new ViewEvents(user, rightContentPanel, cardLayout), "VIEW_EVENTS");
            rightContentPanel.add(new ViewRegistrations(user), "VIEW_REGS");
            rightContentPanel.add(new AddEvent(user), "ADD_EVENT");
            rightContentPanel.add(new DeleteEvent(user), "DEL_EVENT");
            rightContentPanel.add(new ChangeCredentials(user), "CREDENTIALS");
        } catch (Exception e) {
            System.err.println("Module initialization error: " + e.getMessage());
        }

        contentWrapper.add(contentHeader, BorderLayout.NORTH);
        contentWrapper.add(rightContentPanel, BorderLayout.CENTER);

        mainContainer.add(sidebar, BorderLayout.WEST);
        mainContainer.add(contentWrapper, BorderLayout.CENTER);

        cardLayout.show(rightContentPanel, "WELCOME");
        setVisible(true);
    }

    private void addSidebarButton(JPanel panel, String text, String cardName) {
        JButton btn = new JButton(text);
        // INCREASED SIZE: Width 260, Height 55
        btn.setMaximumSize(new Dimension(260, 55)); 
        btn.setPreferredSize(new Dimension(260, 55));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        Color blueTheme = new Color(31, 111, 235);
        btn.setForeground(Color.WHITE);
        btn.setBackground(blueTheme);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(20, 90, 200)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(blueTheme); }
        });

        btn.addActionListener(e -> {
            currentViewTitle.setText(text); // Update header title
            
            // Logic to refresh events if that module is selected
            if(cardName.equals("VIEW_EVENTS")) {
                for (Component comp : rightContentPanel.getComponents()) {
                    if (comp instanceof ViewEvents) {
                        ((ViewEvents) comp).loadEventsFromDB();
                    }
                }
            }
            
            // Switching the card to your module
            cardLayout.show(rightContentPanel, cardName);
            rightContentPanel.revalidate();
            rightContentPanel.repaint();
        });
        
        panel.add(btn);
        panel.add(Box.createVerticalStrut(15)); // Increased spacing between buttons
    }

    private JPanel createWelcomePage() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        
        JLabel welcome = new JLabel("Welcome back, " + user.toUpperCase());
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 36));
        welcome.setForeground(new Color(31, 35, 40));
        
        JLabel subtext = new JLabel("Use the sidebar to manage events, users, and credentials.");
        subtext.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtext.setForeground(Color.GRAY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        p.add(welcome, gbc);
        gbc.gridy = 1;
        p.add(Box.createVerticalStrut(15), gbc);
        gbc.gridy = 2;
        p.add(subtext, gbc);
        
        return p;
    }

    private void styleLogoutButton(JButton b) {
        b.setMaximumSize(new Dimension(260, 50));
        b.setPreferredSize(new Dimension(260, 50));
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(new Color(209, 36, 47));
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createLineBorder(new Color(209, 36, 47), 1));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(255, 245, 245)); }
            public void mouseExited(MouseEvent e) { b.setBackground(Color.WHITE); }
        });
    }

    public static void main(String[] args) { 
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception e) {
            e.printStackTrace();
        }
        new AdminPanel("ADMIN"); 
    }
}