import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;

public class UserPage extends JFrame {
    private JPanel gridPanel;
    private String user;
    private Image bgImage;

    public UserPage(String user) {
        this.user = user;
        try {
            bgImage = new ImageIcon("wallpaper1.jpg").getImage();
        } catch (Exception e) {
            System.out.println("Background image not found.");
        }

        setTitle("Discover Events");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                if (bgImage != null) {
                    g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
                g2.setColor(new Color(13, 17, 23, 220)); 
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        setContentPane(mainContainer);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(30, 50, 20, 50));

        // --- FIXED BACK BUTTON ---
        JButton backBtn = new JButton("← BACK TO HOME");
        styleHeaderButton(backBtn);
        backBtn.addActionListener(e -> {
            dispose(); // Closes UserPage
            new HomePage().setVisible(true); // Open your Home/Main page
        });

        JLabel title = new JLabel("AVAILABLE EVENTS", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);

        header.add(backBtn, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        mainContainer.add(header, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(0, 3, 30, 30)); 
        gridPanel.setOpaque(false);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 30));
        wrapper.setOpaque(false);
        wrapper.add(gridPanel);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        mainContainer.add(scroll, BorderLayout.CENTER);

        loadEventsFromDB();
        setVisible(true);
    }

    private void loadEventsFromDB() {
        try (Connection c = DB.get()) {
            ResultSet rs = c.createStatement().executeQuery("SELECT name, college, time, location, photo FROM events");
            gridPanel.removeAll();
            
            Color[] btnColors = {new Color(0, 255, 200), new Color(255, 0, 255), new Color(31, 111, 235)};
            int count = 0;

            while (rs.next()) {
                byte[] imgData = rs.getBytes("photo");
                Image img = null;
                if (imgData != null) {
                    img = Toolkit.getDefaultToolkit().createImage(imgData);
                }
                
                gridPanel.add(createEventCard(
                    rs.getString("name"), 
                    rs.getString("college"),
                    rs.getString("time"), 
                    rs.getString("location"), 
                    img, 
                    btnColors[count % 3]
                ));
                count++;
            }
            gridPanel.revalidate();
            gridPanel.repaint();
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
    }

    private JPanel createEventCard(String name, String college, String time, String loc, Image img, Color btnColor) {
        JPanel card = new JPanel(new BorderLayout()); 
        card.setPreferredSize(new Dimension(350, 420)); 
        card.setBackground(new Color(22, 27, 34, 235)); 
        card.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 61), 1));

        JLabel imgLabel = new JLabel();
        imgLabel.setPreferredSize(new Dimension(350, 200));
        if (img != null) {
            imgLabel.setIcon(new ImageIcon(img.getScaledInstance(350, 200, Image.SCALE_SMOOTH)));
        } else {
            imgLabel.setText("NO IMAGE AVAILABLE");
            imgLabel.setForeground(Color.GRAY);
            imgLabel.setHorizontalAlignment(JLabel.CENTER);
        }
        card.add(imgLabel, BorderLayout.NORTH);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);
        details.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLbl = new JLabel(name.toUpperCase());
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLbl.setForeground(new Color(88, 166, 255));
        
        JLabel collLbl = new JLabel(college);
        collLbl.setForeground(Color.LIGHT_GRAY);
        collLbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));

        JLabel timeLbl = new JLabel("📅 " + time);
        timeLbl.setForeground(Color.WHITE);
        
        JLabel locLbl = new JLabel("📍 " + loc);
        locLbl.setForeground(new Color(139, 148, 158));

        // --- FIXED REGISTER BUTTON ---
        JButton regBtn = new JButton("REGISTER NOW");
        styleActionBtn(regBtn, btnColor);
        regBtn.addActionListener(e -> {
            dispose(); // Close UserPage
            new RegisterUser(name, user).setVisible(true); // Open the actual Registration Page
        });

        details.add(titleLbl);
        details.add(collLbl);
        details.add(Box.createVerticalStrut(10));
        details.add(timeLbl);
        details.add(Box.createVerticalStrut(5));
        details.add(locLbl);
        details.add(Box.createVerticalStrut(25)); 
        details.add(regBtn);

        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private void styleActionBtn(JButton b, Color bg) {
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setBackground(bg); 
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleHeaderButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(48, 54, 61));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void main(String[] args) {
        new UserPage("Guest");
    }
}