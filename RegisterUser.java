import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RegisterUser extends JFrame {
    private JTextField n, r, b, s;
    private String event, user; 
    private ArrayList<Confetti> confettiList = new ArrayList<>();
    private Timer effectTimer;
    private float flashOpacity = 0f;

    public RegisterUser(String e, String user) {
        this.event = e;
        this.user = user;
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setTitle("Event Registration - " + event);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // --- CUSTOM CONTENT PANE FOR GRADIENT & CONFETTI ---
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(13, 17, 23), 0, getHeight(), new Color(25, 30, 45)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                synchronized(confettiList) {
                    for (int i = 0; i < confettiList.size(); i++) {
                        Confetti c = confettiList.get(i);
                        g2.setColor(c.color);
                        Graphics2D gRotation = (Graphics2D) g2.create();
                        gRotation.translate(c.x + Math.sin(c.wobble) * 30, c.y);
                        gRotation.rotate(Math.toRadians(c.rotation));
                        gRotation.fillRect(-c.width/2, -c.height/2, c.width, c.height);
                        gRotation.dispose();
                    }
                }

                if (flashOpacity > 0) {
                    g2.setColor(new Color(255, 255, 255, (int)(flashOpacity * 255)));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                g2.dispose();
            }
        };
        setContentPane(mainPanel);

        // --- NAVIGATION ---
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navBar.setOpaque(false);
        navBar.setBorder(new EmptyBorder(30, 40, 0, 0));
        
        JButton backBtn = new JButton("← CANCEL");
        styleNavButton(backBtn);
        backBtn.addActionListener(al -> {
            dispose();
            new UserPage(user).setVisible(true); 
        });
        navBar.add(backBtn);
        add(navBar, BorderLayout.NORTH);

        // --- FORM CONTAINER ---
        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setOpaque(false);
        
        JPanel glassCard = new JPanel();
        glassCard.setLayout(new BoxLayout(glassCard, BoxLayout.Y_AXIS));
        glassCard.setPreferredSize(new Dimension(500, 600));
        glassCard.setOpaque(false);
        glassCard.setBorder(new EmptyBorder(40, 50, 40, 50));
        
        JLabel titleLabel = new JLabel("Register: " + event);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(88, 166, 255));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        glassCard.add(titleLabel);
        glassCard.add(Box.createVerticalStrut(30));

        // UI FIX: Using 8 rows to separate labels and fields
        JPanel inputsPanel = new JPanel(new GridLayout(8, 1, 5, 5)); 
        inputsPanel.setOpaque(false);
        
        inputsPanel.add(createLabel("FULL NAME"));
        n = createField(); inputsPanel.add(n);
        
        inputsPanel.add(createLabel("ROLL NUMBER"));
        r = createField(); inputsPanel.add(r);
        
        inputsPanel.add(createLabel("BRANCH"));
        b = createField(); inputsPanel.add(b);
        
        inputsPanel.add(createLabel("SECTION"));
        s = createField(); inputsPanel.add(s);

        glassCard.add(inputsPanel);
        glassCard.add(Box.createVerticalStrut(35));

        JButton btn = new JButton("CONFIRM & REGISTER");
        stylePrimaryButton(btn);
        btn.addActionListener(e2 -> register());
        glassCard.add(btn);

        JPanel glassWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 30, 30);
                g2.dispose();
            }
        };
        glassWrapper.setOpaque(false);
        glassWrapper.add(glassCard);
        
        centerContainer.add(glassWrapper);
        add(centerContainer, BorderLayout.CENTER);
        setVisible(true);
    }

    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t); 
        l.setFont(new Font("Segoe UI", Font.BOLD, 12)); 
        l.setForeground(new Color(139, 148, 158));
        return l;
    }

    private JTextField createField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tf.setForeground(Color.WHITE); 
        tf.setCaretColor(new Color(88, 166, 255));
        tf.setBackground(new Color(13, 17, 23));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 54, 61), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        return tf;
    }

    private void styleNavButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(33, 38, 45));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void stylePrimaryButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setBackground(new Color(35, 134, 54)); 
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
    }

    void register() {
        if(n.getText().trim().isEmpty() || r.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Roll No are required!");
            return;
        }
        try {
            Connection c = DB.get();
            // DB FIX: Matching your CMD output (roll, name, branch, section, event)
            String sql = "INSERT INTO registrations (roll, name, branch, section, event) VALUES (?,?,?,?,?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, r.getText().trim()); 
            ps.setString(2, n.getText().trim());
            ps.setString(3, b.getText().trim()); 
            ps.setString(4, s.getText().trim());
            ps.setString(5, event); 
            ps.executeUpdate();
            
            triggerSuccessEffect();
            JOptionPane.showMessageDialog(this, "Successfully Registered for " + event);
            dispose();
            new UserPage(user).setVisible(true); 
            
        } catch(Exception ex) { 
            // Handles errors like "Unknown column" if names still don't match
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void triggerSuccessEffect() {
        flashOpacity = 0.4f;
        Random rnd = new Random();
        synchronized(confettiList) {
            confettiList.clear();
            for(int i=0; i<150; i++) {
                confettiList.add(new Confetti(rnd.nextInt(getWidth()), -rnd.nextInt(500), rnd));
            }
        }
        effectTimer = new Timer(15, e -> {
            flashOpacity = Math.max(0, flashOpacity - 0.02f);
            synchronized(confettiList) {
                for(int i = confettiList.size() - 1; i >= 0; i--) {
                    Confetti c = confettiList.get(i);
                    c.y += c.speed;
                    c.rotation += c.rotSpeed;
                    c.wobble += 0.1;
                    if(c.y > getHeight() + 50) confettiList.remove(i);
                }
            }
            repaint();
            if(confettiList.isEmpty() && flashOpacity <= 0) effectTimer.stop();
        });
        effectTimer.start();
    }

    class Confetti {
        double x, y, speed, rotSpeed, rotation, wobble;
        int width, height;
        Color color;
        Confetti(int x, int y, Random r) {
            this.x = x; this.y = y;
            this.speed = r.nextDouble() * 8 + 4;
            this.rotSpeed = r.nextDouble() * 15 - 7;
            this.rotation = r.nextInt(360);
            this.wobble = r.nextDouble() * Math.PI;
            this.width = r.nextInt(8) + 8;
            this.height = r.nextInt(6) + 6;
            Color[] colors = {new Color(88, 166, 255), Color.YELLOW, Color.GREEN, Color.MAGENTA, Color.ORANGE};
            this.color = colors[r.nextInt(colors.length)];
        }
    }
}