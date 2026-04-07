import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EditEvent extends JPanel {
    JTextField n, i, t, l;
    JLabel photoPreview; // To show the current/new selected image
    File selectedFile = null; // To store the new image path
    String user, oldName;
    JPanel parentPanel;
    CardLayout layout;
    ViewEvents listView;

    public EditEvent(String user, String name, String info, String time, String loc, 
                     JPanel parentPanel, CardLayout layout, ViewEvents listView) {
        this.user = user;
        this.oldName = name;
        this.parentPanel = parentPanel;
        this.layout = layout;
        this.listView = listView; 

        setLayout(new BorderLayout());
        setOpaque(false);

        // --- HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(20, 30, 10, 30));

        JButton backBtn = new JButton("← BACK TO LIST");
        styleNavButton(backBtn);
        
        JLabel title = new JLabel("EDIT EVENT DETAILS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(88, 166, 255));
        title.setHorizontalAlignment(JLabel.CENTER);

        header.add(backBtn, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // --- FORM PANEL ---
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel(new GridLayout(0, 1, 5, 5)); // Adjusted spacing
        card.setPreferredSize(new Dimension(550, 650)); // Increased height for photo
        card.setBackground(new Color(22, 27, 34));
        card.setBorder(new EmptyBorder(20, 40, 20, 40));

        // Form Fields
        card.add(createLabel("EVENT NAME:"));
        n = createField(name); card.add(n);

        card.add(createLabel("TIME / SCHEDULE:"));
        t = createField(time); card.add(t);

        card.add(createLabel("LOCATION / VENUE:"));
        l = createField(loc); card.add(l);

        card.add(createLabel("EVENT DESCRIPTION:"));
        i = createField(info); card.add(i);

        // --- PHOTO SECTION ---
        card.add(createLabel("EVENT PHOTO:"));
        photoPreview = new JLabel("No New Image Selected", JLabel.CENTER);
        photoPreview.setForeground(Color.GRAY);
        photoPreview.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 61)));
        photoPreview.setPreferredSize(new Dimension(100, 100));
        card.add(photoPreview);

        JButton uploadBtn = new JButton("SELECT NEW PHOTO");
        styleButton(uploadBtn, new Color(48, 54, 61));
        uploadBtn.addActionListener(e -> choosePhoto());
        card.add(uploadBtn);

        // Buttons Section
        JButton updateBtn = new JButton("UPDATE CHANGES");
        styleButton(updateBtn, new Color(35, 134, 54)); 

        JButton deleteBtn = new JButton("DELETE PERMANENTLY");
        styleButton(deleteBtn, new Color(248, 81, 73)); 

        card.add(Box.createVerticalStrut(10));
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        card.add(btnPanel);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);

        // Actions
        backBtn.addActionListener(e -> layout.show(parentPanel, "VIEW_EVENTS"));
        updateBtn.addActionListener(e -> updateEvent());
        deleteBtn.addActionListener(e -> deleteEvent());
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            ImageIcon icon = new ImageIcon(new ImageIcon(selectedFile.getAbsolutePath())
                             .getImage().getScaledInstance(150, 80, Image.SCALE_SMOOTH));
            photoPreview.setIcon(icon);
            photoPreview.setText("");
        }
    }

    private void updateEvent() {
        try (Connection c = DB.get()) {
            String sql;
            PreparedStatement ps;

            if (selectedFile != null) {
                // Update text AND photo
                sql = "UPDATE events SET name=?, info=?, time=?, location=?, photo=? WHERE name=?";
                ps = c.prepareStatement(sql);
                ps.setString(1, n.getText());
                ps.setString(2, i.getText());
                ps.setString(3, t.getText());
                ps.setString(4, l.getText());
                
                // Convert file to bytes
                byte[] imgBytes = Files.readAllBytes(selectedFile.toPath());
                ps.setBytes(5, imgBytes);
                ps.setString(6, oldName);
            } else {
                // Update text only
                sql = "UPDATE events SET name=?, info=?, time=?, location=? WHERE name=?";
                ps = c.prepareStatement(sql);
                ps.setString(1, n.getText());
                ps.setString(2, i.getText());
                ps.setString(3, t.getText());
                ps.setString(4, l.getText());
                ps.setString(5, oldName);
            }

            ps.executeUpdate();
            listView.loadEventsFromDB(); 
            JOptionPane.showMessageDialog(this, "Event & Photo Updated!");
            layout.show(parentPanel, "VIEW_EVENTS");
        } catch (Exception ex) { 
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // --- (Keep your existing createLabel, createField, styleNavButton, styleButton, and deleteEvent methods) ---

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(139, 148, 158));
        return lbl;
    }

    private JTextField createField(String text) {
        JTextField tf = new JTextField(text);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setForeground(Color.WHITE);
        tf.setBackground(new Color(13, 17, 23));
        tf.setCaretColor(new Color(88, 166, 255));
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

    private void styleButton(JButton b, Color bg) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void deleteEvent() {
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this event?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection c = DB.get()) {
                PreparedStatement ps = c.prepareStatement("DELETE FROM events WHERE name=?");
                ps.setString(1, oldName);
                ps.executeUpdate();
                listView.loadEventsFromDB();
                layout.show(parentPanel, "VIEW_EVENTS");
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }
}