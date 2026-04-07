import java.awt.*;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ViewRegistrations extends JPanel {
    private String user;
    private DefaultTableModel model;
    private JTable table;
    private JComboBox<String> eventFilter;

    public ViewRegistrations(String u) {
        this.user = u;
        
        setLayout(new BorderLayout());
        setBackground(new Color(13, 17, 23)); // Matches AdminPanel background

        // --- MODERN HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(30, 50, 10, 50));

        JLabel title = new JLabel("REGISTRATION ANALYTICS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(88, 166, 255));

        // Stylish Filter Section
        JPanel filterContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        filterContainer.setOpaque(false);
        
        JLabel filterLabel = new JLabel("FILTER BY EVENT");
        filterLabel.setForeground(new Color(139, 148, 158));
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        eventFilter = new JComboBox<>(getUniqueEvents());
        styleModernComboBox(eventFilter);
        eventFilter.addActionListener(e -> filterData((String) eventFilter.getSelectedItem()));

        filterContainer.add(filterLabel);
        filterContainer.add(eventFilter);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(filterContainer, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- GLASS-MORPHIC TABLE CONTAINER ---
        String[] cols = {"ROLL NO", "FULL NAME", "BRANCH", "SECTION", "EVENT NAME"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        styleNeonTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(new LineBorder(new Color(255, 255, 255, 10), 1, true));
        
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);
        tableWrapper.setBorder(new EmptyBorder(10, 50, 50, 50));
        tableWrapper.add(scrollPane);
        
        add(tableWrapper, BorderLayout.CENTER);

        loadData();
    }

    private void styleNeonTable(JTable t) {
        t.setBackground(new Color(22, 27, 34)); // Darker card color
        t.setForeground(Color.WHITE);
        t.setRowHeight(50);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        t.setGridColor(new Color(255, 255, 255, 10));
        t.setSelectionBackground(new Color(88, 166, 255, 40));
        t.setSelectionForeground(new Color(88, 166, 255));
        t.setShowVerticalLines(false);

        JTableHeader h = t.getTableHeader();
        h.setOpaque(false);
        h.setBackground(new Color(13, 17, 23));
        h.setForeground(new Color(88, 166, 255));
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
        h.setPreferredSize(new Dimension(0, 50));
        
        ((DefaultTableCellRenderer)h.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);
        
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        center.setOpaque(false);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(center);
        }
    }

    private void styleModernComboBox(JComboBox<String> cb) {
        cb.setBackground(new Color(13, 17, 23));
        cb.setForeground(Color.WHITE);
        cb.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cb.setBorder(new LineBorder(new Color(88, 166, 255, 50), 1));
        ((JLabel)cb.getRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    }

    private Vector<String> getUniqueEvents() {
        Vector<String> events = new Vector<>();
        events.add("ALL EVENTS");
        try (Connection c = DB.get()) {
            ResultSet rs = c.createStatement().executeQuery("SELECT DISTINCT event FROM registrations");
            while (rs.next()) {
                String eventName = rs.getString("event");
                if (eventName != null) events.add(eventName.toUpperCase());
            }
        } catch (Exception e) { e.printStackTrace(); }
        return events;
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection c = DB.get()) {
            ResultSet rs = c.createStatement().executeQuery("SELECT roll, name, branch, section, event FROM registrations");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("roll"), 
                    rs.getString("name").toUpperCase(),
                    rs.getString("branch").toUpperCase(), 
                    rs.getString("section"),
                    rs.getString("event").toUpperCase()
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void filterData(String query) {
        TableRowSorter<DefaultTableModel> s = new TableRowSorter<>(model);
        table.setRowSorter(s);
        if (query == null || query.equals("ALL EVENTS")) {
            s.setRowFilter(null);
        } else {
            s.setRowFilter(RowFilter.regexFilter("^" + query + "$", 4));
        }
    }
}