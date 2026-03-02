package cfds;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    JPanel contentPanel;
    JTable table;
    DefaultTableModel model;

    public AdminDashboard() {

        setTitle("ShareMeal - Admin Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= HEADER =================
        JPanel header = new JPanel();
        header.setBackground(new Color(34,139,34));
        header.setPreferredSize(new Dimension(1000, 60));
        header.setLayout(new BorderLayout());

        JLabel title = new JLabel("ADMIN DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(45,160,45));
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setLayout(new GridLayout(7,1,10,10));

        JButton viewDonorBtn = new JButton("View Donors");
        JButton viewNgoBtn = new JButton("View NGOs");
        JButton logoutBtn = new JButton("Logout");
        JButton statsBtn = new JButton("System Statistics");
JButton savedKgBtn = new JButton("Food Saved (Kg)");
JButton donationsBtn = new JButton("View All Donations");
JButton collectionsBtn = new JButton("View All Collections");

        styleSidebarButton(viewDonorBtn);
        styleSidebarButton(viewNgoBtn);
        styleSidebarButton(logoutBtn);
        styleSidebarButton(statsBtn);
styleSidebarButton(savedKgBtn);
styleSidebarButton(donationsBtn);
styleSidebarButton(collectionsBtn);

        sidebar.add(viewDonorBtn);
        sidebar.add(viewNgoBtn);
        sidebar.add(statsBtn);
sidebar.add(savedKgBtn);
sidebar.add(donationsBtn);
sidebar.add(collectionsBtn);
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // ================= CONTENT PANEL =================
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(230,245,230));
        add(contentPanel, BorderLayout.CENTER);

        viewDonorBtn.addActionListener(e -> loadDonors());
        viewNgoBtn.addActionListener(e -> loadNGOs());
        statsBtn.addActionListener(e -> showStatistics());
savedKgBtn.addActionListener(e -> showFoodSaved());
donationsBtn.addActionListener(e -> loadAllDonations());
collectionsBtn.addActionListener(e -> loadAllCollections());
        logoutBtn.addActionListener(e -> {
            new LandingPage();
            dispose();
        });

        setVisible(true);
        showWelcome();
    }
private void showWelcome(){

    contentPanel.removeAll();
    contentPanel.setLayout(new GridBagLayout());

    

    JPanel card = new JPanel(new BorderLayout());
    card.setPreferredSize(new Dimension(500,200));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createLineBorder(
            new Color(34,139,34),3));

    JLabel welcomeLabel = new JLabel(
            "Welcome, Admin",
            JLabel.CENTER);

    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 26));
    welcomeLabel.setForeground(new Color(34,139,34));

    JLabel subText = new JLabel(
            "",
            JLabel.CENTER);

    subText.setFont(new Font("Arial", Font.PLAIN, 16));

    card.add(welcomeLabel, BorderLayout.CENTER);
    card.add(subText, BorderLayout.SOUTH);

    contentPanel.add(card);

    contentPanel.revalidate();
    contentPanel.repaint();
}
private void showStatistics() {

    contentPanel.removeAll();
    contentPanel.setLayout(new GridLayout(2,2,20,20));

    try {
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT " +
            "(SELECT COUNT(*) FROM users), " +
            "(SELECT COUNT(*) FROM donor), " +
            "(SELECT COUNT(*) FROM ngo), " +
            "(SELECT COUNT(*) FROM food_donation)"
        );

        ResultSet rs = ps.executeQuery();

        if(rs.next()) {
            contentPanel.add(statCard("Total Users", rs.getInt(1), Color.BLUE));
            contentPanel.add(statCard("Total Donors", rs.getInt(2), Color.ORANGE));
            contentPanel.add(statCard("Total NGOs", rs.getInt(3), Color.MAGENTA));
            contentPanel.add(statCard("Total Donations", rs.getInt(4), Color.GREEN));
        }

    } catch(Exception ex) {
        ex.printStackTrace();
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}
private JPanel statCard(String title, int value, Color color) {

    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createLineBorder(color,3));

    JLabel t = new JLabel(title, JLabel.CENTER);
    t.setFont(new Font("Arial",Font.BOLD,16));

    JLabel v = new JLabel(String.valueOf(value), JLabel.CENTER);
    v.setFont(new Font("Arial",Font.BOLD,30));

    p.add(t,BorderLayout.NORTH);
    p.add(v,BorderLayout.CENTER);

    return p;
}
    private void styleSidebarButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(34,139,34));
    }
private void showFoodSaved() {

    contentPanel.removeAll();
    contentPanel.setLayout(new GridBagLayout());

    try {
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT NVL(SUM(quantity_kg),0) " +
            "FROM food_donation WHERE status='COLLECTED'"
        );

        ResultSet rs = ps.executeQuery();

        double total = 0;
        if(rs.next()) total = rs.getDouble(1);

        JLabel label = new JLabel(
            "Total Food Saved: " + total + " Kg"
        );

        label.setFont(new Font("Arial",Font.BOLD,28));
        label.setForeground(new Color(34,139,34));

        contentPanel.add(label);

    } catch(Exception ex){
        ex.printStackTrace();
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}
private void loadAllDonations() {

    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    model = new DefaultTableModel();
    table = new JTable(model);

    model.addColumn("Donation ID");
    model.addColumn("Donor");
    model.addColumn("Food");
    model.addColumn("Qty (Kg)");
    model.addColumn("Status");
    model.addColumn("Expiry");

    try {
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT f.donation_id, d.donor_name, f.food_name, " +
            "f.quantity_kg, f.status, f.expiry_time " +
            "FROM food_donation f " +
            "JOIN donor d ON f.donor_id=d.donor_id"
        );

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            model.addRow(new Object[]{
                rs.getInt(1),
                rs.getString(2),
                rs.getString(3),
                rs.getDouble(4),
                rs.getString(5),
                rs.getTimestamp(6)
            });
        }

    } catch(Exception ex){
        ex.printStackTrace();
    }

    contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
    contentPanel.revalidate();
    contentPanel.repaint();
}
private void loadAllCollections() {

    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    model = new DefaultTableModel();
    table = new JTable(model);

    model.addColumn("Collection ID");
    model.addColumn("Donation ID");
    model.addColumn("Food");
    model.addColumn("Donor");
    model.addColumn("NGO");
    model.addColumn("Collection Date");
    model.addColumn("Status");

    try {
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT c.collection_id, f.donation_id, f.food_name, " +
            "d.donor_name, n.ngo_name, c.collection_date, f.status " +
            "FROM collection c " +
            "JOIN food_donation f ON c.donation_id=f.donation_id " +
            "JOIN donor d ON f.donor_id=d.donor_id " +
            "JOIN ngo n ON c.ngo_id=n.ngo_id"
        );

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            model.addRow(new Object[]{
                rs.getInt(1),
                rs.getInt(2),
                rs.getString(3),
                rs.getString(4),
                rs.getString(5),
                rs.getTimestamp(6),
                rs.getString(7)
            });
        }

    } catch(Exception ex){
        ex.printStackTrace();
    }

    contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
    contentPanel.revalidate();
    contentPanel.repaint();
}
    // ================= LOAD DONORS =================
    private void loadDonors() {

    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    topPanel.setBackground(new Color(230,245,230));

    JLabel filterLabel = new JLabel("Filter by Type: ");

    JComboBox<String> typeFilter = new JComboBox<>(
            new String[]{"All", "Restaurant", "Individual"}
    );

    topPanel.add(filterLabel);
    topPanel.add(typeFilter);

    contentPanel.add(topPanel, BorderLayout.NORTH);

    // Load default table
    loadDonorTable("All");

    typeFilter.addActionListener(e -> {
        String selected = typeFilter.getSelectedItem().toString();
        loadDonorTable(selected);
    });

    contentPanel.revalidate();
    contentPanel.repaint();
}
    
    // ================= LOAD DONOR TABLE based on type =================
    private void loadDonorTable(String type) {
    BorderLayout layout = (BorderLayout) contentPanel.getLayout();
    Component center = layout.getLayoutComponent(BorderLayout.CENTER);

    if(center != null) {
        contentPanel.remove(center);
    }
        JPanel tablePanel = new JPanel(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);

        model.addColumn("User ID");
        model.addColumn("Name");
        model.addColumn("Type");
        model.addColumn("Phone");
        model.addColumn("Status");

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT u.user_id, d.donor_name, d.donor_type, d.phone, u.status " +
                     "FROM donor d JOIN users u ON d.user_id = u.user_id";

            if(!type.equals("All")) {
                sql += " WHERE d.donor_type = ?";
            }

            PreparedStatement ps = con.prepareStatement(sql);

            if(!type.equals("All")) {
                ps.setString(1, type);
            }

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("donor_name"),
                    rs.getString("donor_type"),
                    rs.getString("phone"),
                    rs.getString("status")
                });
            }

        } catch(Exception ex) {
            ex.printStackTrace();
        }

        // Row coloring
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                    Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                    String status = table.getValueAt(row, 4).toString();

                    if(status.equals("Inactive")) {
                        c.setBackground(new Color(255,220,220));
                    } else {
                        c.setBackground(Color.WHITE);
                    }

                    return c;
            }
        });

        JPanel buttonPanel = new JPanel();

        JButton activateBtn = new JButton("Activate");
        JButton deactivateBtn = new JButton("Deactivate");

        activateBtn.setBackground(new Color(34,139,34));
        activateBtn.setForeground(Color.WHITE);

        deactivateBtn.setBackground(Color.RED);
        deactivateBtn.setForeground(Color.WHITE);

        activateBtn.addActionListener(e -> updateStatus("Active"));
        deactivateBtn.addActionListener(e -> updateStatus("Inactive"));

        buttonPanel.add(activateBtn);
        buttonPanel.add(deactivateBtn);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(tablePanel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
        }

    // ================= LOAD NGOs =================
    private void loadNGOs() {
        loadData(
            "SELECT u.user_id, n.ngo_name AS name, n.phone, u.status " +
            "FROM ngo n JOIN users u ON n.user_id = u.user_id",
            "NGO"
        );
    }

    // ================= COMMON TABLE LOADER =================
    private void loadData(String sql, String type) {

        contentPanel.removeAll();

        model = new DefaultTableModel();
        table = new JTable(model);

        model.addColumn("User ID");
        model.addColumn("Name");
        model.addColumn("Phone");
        model.addColumn("Status");

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("status")
                });
            }

        } catch(Exception ex) {
            ex.printStackTrace();
        }

        // Row coloring
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                String status = table.getValueAt(row, 3).toString();

                if(status.equals("Inactive")) {
                    c.setBackground(new Color(255,220,220));
                } else {
                    c.setBackground(Color.WHITE);
                }

                return c;
            }
        });

        JPanel buttonPanel = new JPanel();

        JButton activateBtn = new JButton("Activate");
        JButton deactivateBtn = new JButton("Deactivate");

        activateBtn.setBackground(new Color(34,139,34));
        activateBtn.setForeground(Color.WHITE);

        deactivateBtn.setBackground(Color.RED);
        deactivateBtn.setForeground(Color.WHITE);

        activateBtn.addActionListener(e -> updateStatus("Active"));
        deactivateBtn.addActionListener(e -> updateStatus("Inactive"));

        buttonPanel.add(activateBtn);
        buttonPanel.add(deactivateBtn);

        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ================= UPDATE STATUS =================
    private void updateStatus(String newStatus) {

        int row = table.getSelectedRow();

        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row first");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if(confirm != JOptionPane.YES_OPTION) return;

        int userId = (int) model.getValueAt(row, 0);

        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE users SET status=? WHERE user_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, newStatus);
            ps.setInt(2, userId);
            ps.executeUpdate();

            int statusColumn = model.getColumnCount() - 1;
            model.setValueAt(newStatus, row, statusColumn);

        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
}