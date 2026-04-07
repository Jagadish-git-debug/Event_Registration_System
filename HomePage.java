import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import javax.swing.*;

class BackgroundPanel extends JPanel {
    private Image gifImage;
    BackgroundPanel() {
        URL res = getClass().getResource("/event.gif");
        if (res != null) gifImage = new ImageIcon(res).getImage();
        else gifImage = new ImageIcon("event.gif").getImage();
        setOpaque(false);
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (gifImage != null) g2d.drawImage(gifImage, 0, 0, getWidth(), getHeight(), this);
        else { g2d.setColor(new Color(30, 45, 90)); g2d.fillRect(0, 0, getWidth(), getHeight()); }
        GradientPaint lightOverlay = new GradientPaint(0, 0, new Color(100, 149, 237, 40), 0, getHeight(), new Color(20, 30, 60, 100));
        g2d.setPaint(lightOverlay);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
}

class EventIcon extends JComponent {
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE); 
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(10, 15, 40, 35, 10, 10);
        g2.drawLine(10, 28, 50, 28); 
        g2.fillOval(18, 8, 6, 12);
        g2.fillOval(36, 8, 6, 12);
    }
    @Override
    public Dimension getPreferredSize() { return new Dimension(60, 60); }
}

class ModernButton extends JButton {
    private Color baseColor = new Color(100, 149, 237);
    private Color hoverColor = Color.WHITE; 
    private boolean isHovered = false;
    ModernButton(String text) {
        super(text);
        setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false);
        setForeground(Color.WHITE); setFont(new Font("Segoe UI", Font.BOLD, 16));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { isHovered = true; repaint(); }
            public void mouseExited(MouseEvent e) { isHovered = false; repaint(); }
        });
    }
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isHovered ? hoverColor : baseColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.setColor(isHovered ? Color.BLACK : Color.WHITE);
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}

public class HomePage extends JFrame {
    String user = "Guest"; 

    public HomePage() {
        setTitle("Event Registration Portal");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        BackgroundPanel background = new BackgroundPanel();
        background.setLayout(new GridBagLayout());
        setContentPane(background);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 45)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 50, 50);
                g2.setStroke(new BasicStroke(2));
                g2.setColor(new Color(255, 255, 255, 80));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 50, 50);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(500, 500)); 

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(10, 50, 10, 50);

        gbc.gridy = 0; card.add(new EventIcon(), gbc);
        JLabel title = new JLabel("EVENT PORTAL", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 42));
        title.setForeground(Color.WHITE);
        gbc.gridy = 1; card.add(title, gbc);

        JPanel line = new JPanel();
        line.setPreferredSize(new Dimension(80, 3)); line.setBackground(Color.WHITE);
        gbc.gridy = 2; gbc.insets = new Insets(5, 120, 30, 120);
        card.add(line, gbc);

        ModernButton userBtn = new ModernButton("EXPLORE EVENTS");
        ModernButton adminBtn = new ModernButton("ADMIN LOGIN");

        gbc.insets = new Insets(10, 50, 10, 50);
        gbc.gridy = 3; card.add(userBtn, gbc);
        gbc.gridy = 4; card.add(adminBtn, gbc);

        background.add(card);

        // --- FIXED LISTENERS ---
        userBtn.addActionListener(e -> {
            dispose();
            // Changed from UserHome to UserPage to match your file
            new UserPage(user).setVisible(true); 
        });

        adminBtn.addActionListener(e -> {
            dispose();
            new AdminLogin().setVisible(true); 
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HomePage::new);
    }
}