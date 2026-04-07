import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ViewEvents extends JPanel {
    private JPanel gridPanel;
    private String user;
    private JPanel parentPanel;
    private CardLayout layout;

    public ViewEvents(String user, JPanel parentPanel, CardLayout layout) {
        this.user = user;
        this.parentPanel = parentPanel;
        this.layout = layout;

        setLayout(new BorderLayout());
        setOpaque(false);

        // --- FIX: USE FLOWLAYOUT WRAPPER ---
        // This prevents cards from stretching when there are few items
        gridPanel = new JPanel(new GridLayout(0, 3, 30, 30)); 
        gridPanel.setOpaque(false);

        JPanel topAlignWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        topAlignWrapper.setOpaque(false);
        topAlignWrapper.add(gridPanel);

        JScrollPane scroll = new JScrollPane(topAlignWrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        // Faster scrolling
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scroll, BorderLayout.CENTER);

        loadEventsFromDB(); 
    }

    public void loadEventsFromDB() {
        gridPanel.removeAll(); 
        try (Connection c = DB.get()) {
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM events");
            int count = 0;
            while (rs.next()) {
                gridPanel.add(createAdminCard(
                    rs.getString("name"),
                    rs.getString("info"),
                    rs.getString("time"),
                    rs.getString("location")
                ));
                count++;
            }
            
            // Adjust grid height based on count to keep cards tight
            gridPanel.revalidate();
        } catch (Exception e) { e.printStackTrace(); }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createAdminCard(String name, String info, String time, String loc) {
        // Card Container
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout()); // Use BorderLayout for internal spacing
        card.setBackground(new Color(22, 27, 34));
        card.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 61), 1));
        
        // IMPORTANT: Hard limit the size so they don't grow
        card.setPreferredSize(new Dimension(320, 220));
        card.setMaximumSize(new Dimension(320, 220));

        // Content Panel
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel(name.toUpperCase());
        title.setForeground(new Color(88, 166, 255));
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel timeLbl = new JLabel("🕒 " + time);
        timeLbl.setForeground(Color.LIGHT_GRAY);
        timeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton editBtn = new JButton("EDIT EVENT");
        editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        editBtn.setBackground(new Color(35, 134, 54)); 
        editBtn.setForeground(Color.WHITE);
        editBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        editBtn.setFocusPainted(false);
        editBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        editBtn.addActionListener(e -> {
            EditEvent editPage = new EditEvent(user, name, info, time, loc, parentPanel, layout, this);
            parentPanel.add(editPage, "EDIT_EVENT");
            layout.show(parentPanel, "EDIT_EVENT");
        });

        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(timeLbl);
        content.add(Box.createVerticalGlue());
        content.add(editBtn);

        card.add(content, BorderLayout.CENTER);
        return card;
    }
}