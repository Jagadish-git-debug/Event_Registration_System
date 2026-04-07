import java.awt.*;
import java.sql.*;
import javax.swing.*;

class AdminLogin extends JFrame {
    JTextField u;
    JPasswordField p;

    AdminLogin() {
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- BACKGROUND IMAGE LOGIC ---
        ImageIcon bgIcon = null;
        java.net.URL imgUrl = getClass().getResource("/wallpaper.jpg");
        if (imgUrl != null) {
            bgIcon = new ImageIcon(imgUrl);
        } else {
            bgIcon = new ImageIcon("wallpaper.jpg");
        }
        
        JLabel background = (bgIcon != null) ? new JLabel(bgIcon) : new JLabel();
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        // --- LOGIN PANEL ---
        // Changed GridLayout to (5,2) to accommodate the Back button
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBackground(new Color(255, 253, 208)); // Cream color
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setPreferredSize(new Dimension(450, 300)); // Increased height slightly

        JLabel title = new JLabel("Admin Login", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(title);
        panel.add(new JLabel()); // Spacer

        u = new JTextField();
        p = new JPasswordField();
        u.setFont(new Font("SansSerif", Font.PLAIN, 16));
        p.setFont(new Font("SansSerif", Font.PLAIN, 16));
        
        JButton b = new JButton("Login");
        JButton backBtn = new JButton("Back"); // New Back Button
        
        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        
        // Match the blue style of your Admin Panel buttons
        b.setBackground(new Color(100, 149, 237));
        backBtn.setBackground(Color.LIGHT_GRAY); 

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        panel.add(userLabel);
        panel.add(u);
        panel.add(passLabel);
        panel.add(p);
        
        // Add Buttons to the bottom row
        panel.add(backBtn); 
        panel.add(b);

        // --- BUTTON ACTIONS ---
        
        b.addActionListener(e -> login());

        backBtn.addActionListener(e -> {
            dispose();
            new HomePage(); // Returns to your main Home page
        });

        // Center the panel on the screen
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        background.add(panel, gbc);

        setVisible(true);
    }

    void login() {
        try {
            Connection c = DB.get();
            PreparedStatement ps = c.prepareStatement(
                    "select * from admins where username=? and password=?");
            ps.setString(1, u.getText());
            ps.setString(2, String.valueOf(p.getPassword()));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                dispose();
                new AdminPanel(u.getText());
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}