import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ChangeCredentials extends JPanel {
    JTextField u1, u2;
    JPasswordField p1, p2;
    String oldUser;

    public ChangeCredentials(String oldUser) {
        this.oldUser = oldUser;
        
        setLayout(new BorderLayout());
        setOpaque(false); 

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(25, 30, 10, 30));

        JLabel title = new JLabel("SECURITY SETTINGS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(88, 166, 255));
        title.setHorizontalAlignment(JLabel.CENTER);

        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // --- CENTER CARD ---
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 30));
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(480, 520)); // Adjusted height
        card.setBackground(new Color(22, 27, 34)); 
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 54, 61), 1),
            new EmptyBorder(30, 45, 30, 45)
        ));

        u1 = createStyledField();
        u2 = createStyledField();
        p1 = createStyledPasswordField();
        p2 = createStyledPasswordField();

        JButton confirmBtn = new JButton("UPDATE & LOGOUT"); // Clearer label
        stylePrimaryButton(confirmBtn);

        card.add(createLabel("NEW USERNAME"));
        card.add(u1);
        card.add(Box.createVerticalStrut(15));
        
        card.add(createLabel("CONFIRM USERNAME"));
        card.add(u2);
        card.add(Box.createVerticalStrut(15));
        
        card.add(createLabel("NEW PASSWORD"));
        card.add(p1);
        card.add(Box.createVerticalStrut(15));
        
        card.add(createLabel("CONFIRM PASSWORD"));
        card.add(p2);
        card.add(Box.createVerticalStrut(35));
        
        card.add(confirmBtn);

        centerWrapper.add(card);
        
        JScrollPane scroll = new JScrollPane(centerWrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        confirmBtn.addActionListener(e -> update());
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(139, 148, 158));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 5, 0));
        return lbl;
    }

    private JTextField createStyledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setForeground(Color.WHITE);
        f.setBackground(new Color(13, 17, 23));
        f.setCaretColor(new Color(88, 166, 255));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 54, 61), 1),
            new EmptyBorder(5, 12, 5, 12)
        ));
        return f;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setForeground(Color.WHITE);
        f.setBackground(new Color(13, 17, 23));
        f.setCaretColor(new Color(88, 166, 255));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 54, 61), 1),
            new EmptyBorder(5, 12, 5, 12)
        ));
        return f;
    }

    private void stylePrimaryButton(JButton b) {
        // Force text visibility
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(31, 111, 235)); 
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    void update() {
        String newUser = u1.getText().trim();
        String pass = new String(p1.getPassword()).trim();

        if (newUser.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        if (!u1.getText().equals(u2.getText()) || !new String(p1.getPassword()).equals(new String(p2.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Confirm inputs do not match!");
            return;
        }

        try (Connection c = DB.get()) {
            PreparedStatement ps = c.prepareStatement("UPDATE admins SET username=?, password=? WHERE username=?");
            ps.setString(1, newUser);
            ps.setString(2, pass);
            ps.setString(3, oldUser);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Success! Please login again with your new credentials.");
            
            // --- REDIRECT LOGIC ---
            // 1. Find the parent JFrame (Admin Dashboard)
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            
            // 2. Open Login Page
            new AdminLogin().setVisible(true); // Replace AdminLogin with your actual Login class name
            
            // 3. Close the Dashboard
            if (parentWindow != null) {
                parentWindow.dispose();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}