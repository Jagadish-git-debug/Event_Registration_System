import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DeleteEvent extends JPanel {
    private JComboBox<String> eventList;
    private String user;

    public DeleteEvent(String u) {
        this.user = u;
        setLayout(new BorderLayout());
        setOpaque(false);

        // --- THE REFRESH FIX ---
        // This listener triggers every time the panel is shown (switched to)
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadEventNames();
            }
        });

        // Center the glass card within the dashboard area
        JPanel mainContainer = new JPanel(new GridBagLayout());
        mainContainer.setOpaque(false);

        // --- THE GLASS CARD ---
        JPanel glassCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 20)); 
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setStroke(new BasicStroke(1));
                g2.setColor(new Color(255, 255, 255, 40));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
                g2.dispose();
            }
        };

        glassCard.setLayout(new BoxLayout(glassCard, BoxLayout.Y_AXIS));
        glassCard.setOpaque(false);
        glassCard.setPreferredSize(new Dimension(750, 500));
        glassCard.setBorder(new EmptyBorder(60, 80, 60, 80));

        // 1. Title
        JLabel title = new JLabel("DELETE AN EVENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(88, 166, 255));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        glassCard.add(title);
        glassCard.add(Box.createVerticalStrut(20));

        // 2. Instructions
        JLabel instruction = new JLabel("<html><center>Select an event from the list below to remove it<br>from the system permanently.</center></html>");
        instruction.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        instruction.setForeground(new Color(200, 200, 200));
        instruction.setAlignmentX(Component.CENTER_ALIGNMENT);
        glassCard.add(instruction);
        glassCard.add(Box.createVerticalStrut(50));

        // 3. Dropdown (JComboBox)
        eventList = new JComboBox<>();
        eventList.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        eventList.setMaximumSize(new Dimension(600, 50));
        eventList.setAlignmentX(Component.CENTER_ALIGNMENT);
        eventList.setMaximumRowCount(10); 
        glassCard.add(eventList);
        glassCard.add(Box.createVerticalStrut(50));

        // 4. Delete Button
        JButton b = new JButton("CONFIRM DELETION");
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setBackground(new Color(248, 81, 73));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(600, 55));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setBorder(BorderFactory.createLineBorder(new Color(248, 81, 73).brighter()));
        glassCard.add(b);

        mainContainer.add(glassCard);
        add(mainContainer, BorderLayout.CENTER);

        // --- ACTIONS ---
        b.addActionListener(e -> del());
        
        // Initial load
        loadEventNames();
    }

    private void loadEventNames() {
        // Use SwingUtilities to ensure the UI updates happen on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try (Connection c = DB.get();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT name FROM events ORDER BY name ASC")) {
                
                eventList.removeAllItems();
                boolean found = false;
                
                while (rs.next()) {
                    eventList.addItem(rs.getString("name"));
                    found = true;
                }
                
                if (!found) {
                    eventList.addItem("No events available");
                    eventList.setEnabled(false);
                } else {
                    eventList.setEnabled(true);
                }
                
                eventList.revalidate();
                eventList.repaint();
                
            } catch (Exception e) {
                System.err.println("Database Error (Load): " + e.getMessage());
            }
        });
    }

    void del() {
        String selectedEvent = (String) eventList.getSelectedItem();
        
        if (selectedEvent == null || selectedEvent.equals("No events available")) {
            JOptionPane.showMessageDialog(this, "Please select a valid event to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete:\n'" + selectedEvent + "'?\n\nThis cannot be undone.",
            "Warning",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection c = DB.get();
                 PreparedStatement ps = c.prepareStatement("DELETE FROM events WHERE name = ?")) {
                
                ps.setString(1, selectedEvent);
                int i = ps.executeUpdate();
                
                if (i > 0) {
                    JOptionPane.showMessageDialog(this, "Event successfully removed.");
                    loadEventNames();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error during deletion: " + e.getMessage());
            }
        }
    }
}