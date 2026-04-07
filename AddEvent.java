import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.sql.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AddEvent extends JPanel {
    private JTextField nameField, collegeField, locField;
    private JTextArea infoArea;
    private JSpinner dateTimeSpinner;
    private JLabel photoPreview;
    private File selectedFile;
    private String user;

    public AddEvent(String user) {
        this.user = user;
        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        // --- THE FORM CARD ---
        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(850, 850)); 
        card.setBackground(new Color(22, 27, 34)); // Dark Background
        card.setBorder(new EmptyBorder(40, 60, 40, 60));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0); 
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel title = new JLabel("CREATE NEW EVENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(0, 0, 30, 0);
        card.add(title, gbc);
        gbc.insets = new Insets(8, 0, 8, 0);

        // Fields based on DB schema
        card.add(createLabel("EVENT NAME:"), gbc);
        nameField = createField();
        card.add(nameField, gbc);

        card.add(createLabel("COLLEGE / ORGANIZATION:"), gbc);
        collegeField = createField();
        card.add(collegeField, gbc);

        card.add(createLabel("SELECT DATE & TIME:"), gbc);
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateTimeSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateTimeSpinner, "yyyy-MM-dd HH:mm:ss");
        dateTimeSpinner.setEditor(editor);
        styleSpinner(dateTimeSpinner);
        card.add(dateTimeSpinner, gbc);

        card.add(createLabel("LOCATION:"), gbc);
        locField = createField();
        card.add(locField, gbc);

        card.add(createLabel("DESCRIPTION:"), gbc);
        infoArea = new JTextArea(5, 20);
        styleTextArea(infoArea);
        JScrollPane scrollInfo = new JScrollPane(infoArea);
        scrollInfo.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 61)));
        card.add(scrollInfo, gbc);

        card.add(createLabel("EVENT PHOTO:"), gbc);
        photoPreview = new JLabel("No Image Selected", JLabel.CENTER);
        photoPreview.setPreferredSize(new Dimension(0, 100));
        photoPreview.setForeground(new Color(139, 148, 158));
        photoPreview.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 61)));
        card.add(photoPreview, gbc);

        // --- BUTTONS WITH FORCED VISIBILITY ---
        gbc.insets = new Insets(20, 0, 0, 0);
        JButton uploadBtn = new JButton("CHOOSE IMAGE FROM COMPUTER");
        styleButton(uploadBtn, new Color(48, 54, 61)); // Gray
        uploadBtn.addActionListener(e -> choosePhoto());
        card.add(uploadBtn, gbc);

        gbc.insets = new Insets(10, 0, 0, 0);
        JButton saveBtn = new JButton("PUBLISH EVENT");
        styleButton(saveBtn, new Color(35, 134, 54)); // Green
        saveBtn.addActionListener(e -> saveEvent());
        card.add(saveBtn, gbc);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private void styleButton(JButton b, Color bg) {
        // This line is crucial: it prevents Windows/System UI from making text invisible
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI()); 
        
        b.setBackground(bg);
        b.setForeground(Color.WHITE); // Manually set to White
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 45));
        b.setBorder(BorderFactory.createLineBorder(bg.brighter(), 1));
        b.setContentAreaFilled(true);
        b.setOpaque(true);
    }

    private void saveEvent() {
        try (Connection c = DB.get()) {
            String sql = "INSERT INTO events (name, college, info, time, location, photo) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, nameField.getText());
            ps.setString(2, collegeField.getText());
            ps.setString(3, infoArea.getText());
            
            java.util.Date spinnerDate = (java.util.Date) dateTimeSpinner.getValue();
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            ps.setString(4, sdf.format(spinnerDate)); 
            
            ps.setString(5, locField.getText());

            if (selectedFile != null) {
                ps.setBytes(6, Files.readAllBytes(selectedFile.toPath()));
            } else {
                ps.setNull(6, Types.BLOB);
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Event Created Successfully!");
            clearFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            photoPreview.setText(selectedFile.getName());
            photoPreview.setForeground(Color.WHITE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        collegeField.setText("");
        locField.setText("");
        infoArea.setText("");
        selectedFile = null;
        photoPreview.setText("No Image Selected");
        photoPreview.setForeground(new Color(139, 148, 158));
    }

    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(new Color(139, 148, 158));
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return l;
    }

    private JTextField createField() {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(0, 40)); 
        tf.setBackground(new Color(13, 17, 23));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(48, 54, 61)),
            new EmptyBorder(5, 10, 5, 10)));
        return tf;
    }

    private void styleTextArea(JTextArea ta) {
        ta.setBackground(new Color(13, 17, 23));
        ta.setForeground(Color.WHITE);
        ta.setCaretColor(Color.WHITE);
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
    }

    private void styleSpinner(JSpinner s) {
        s.setPreferredSize(new Dimension(0, 40));
        JComponent editor = s.getEditor();
        editor.getComponent(0).setBackground(new Color(13, 17, 23));
        editor.getComponent(0).setForeground(Color.WHITE);
        s.setBorder(BorderFactory.createLineBorder(new Color(48, 54, 61)));
    }
}