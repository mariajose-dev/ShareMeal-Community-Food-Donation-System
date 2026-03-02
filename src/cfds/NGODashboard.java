package cfds;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.awt.Desktop;
import java.util.*;
import java.awt.event.ActionListener;

public class NGODashboard extends JFrame {

    int userId;
    int ngoId;

    JPanel contentPanel;
    JTable table;
    DefaultTableModel model;

    public NGODashboard(int userId) {

        this.userId = userId;
        this.ngoId = fetchNgoId(userId);

        setTitle("ShareMeal - NGO Dashboard");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(new Color(34,139,34));
        header.setPreferredSize(new Dimension(1100,60));

        JLabel title = new JLabel("NGO DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        header.add(title);
        add(header, BorderLayout.NORTH);

        // SIDEBAR
        JPanel sidebar = new JPanel(new GridLayout(4,1,10,10));
        sidebar.setBackground(new Color(45,160,45));
        sidebar.setPreferredSize(new Dimension(200,600));

        JButton availableBtn = new JButton("Available Donations");
        JButton historyBtn = new JButton("My Collections");
        JButton profileBtn = new JButton("Edit Profile");
styleButton(profileBtn);
sidebar.add(profileBtn);

profileBtn.addActionListener(e -> showEditProfile());
        JButton logoutBtn = new JButton("Logout");
        

        styleButton(availableBtn);
        styleButton(historyBtn);
        styleButton(logoutBtn);

        sidebar.add(availableBtn);
        sidebar.add(historyBtn);
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        availableBtn.addActionListener(e -> showAvailable());
        historyBtn.addActionListener(e -> showHistory("All"));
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

    String ngoName = "";
    int activePickups = 0;
    int completedCollections = 0;
    double totalCollectedKg = 0;

    try{
        Connection con = DBConnection.getConnection();

        // NGO name
        PreparedStatement ps1 = con.prepareStatement(
                "SELECT ngo_name FROM ngo WHERE ngo_id=?");
        ps1.setInt(1, ngoId);
        ResultSet rs1 = ps1.executeQuery();

        if(rs1.next()){
            ngoName = rs1.getString(1);
        }

        // Collection stats + total kg
        PreparedStatement ps2 = con.prepareStatement(
            "SELECT " +
            "NVL(SUM(CASE WHEN f.status='COLLECTION_INITIATED' THEN 1 END),0), " +
            "NVL(SUM(CASE WHEN f.status='COLLECTED' THEN 1 END),0), " +
            "NVL(SUM(CASE WHEN f.status='COLLECTED' THEN f.quantity_kg END),0) " +
            "FROM collection c " +
            "JOIN food_donation f ON c.donation_id=f.donation_id " +
            "WHERE c.ngo_id=?");

        ps2.setInt(1, ngoId);
        ResultSet rs2 = ps2.executeQuery();

        if(rs2.next()){
            activePickups = rs2.getInt(1);
            completedCollections = rs2.getInt(2);
            totalCollectedKg = rs2.getDouble(3);
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setPreferredSize(new Dimension(520,300));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createLineBorder(
            new Color(34,139,34),3));

    JLabel welcomeLabel = new JLabel(
            "Welcome, " + ngoName + " NGO!",
            JLabel.CENTER);

    welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
    welcomeLabel.setForeground(new Color(34,139,34));

    JLabel activeLabel = new JLabel(
            "Active Pickups: " + activePickups);
    activeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    activeLabel.setFont(new Font("Arial", Font.PLAIN, 18));

    JLabel completedLabel = new JLabel(
            "Completed Collections: " + completedCollections);
    completedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    completedLabel.setFont(new Font("Arial", Font.PLAIN, 18));

    JLabel impactLabel = new JLabel(
            "Total Saved: " + totalCollectedKg + " Kg Keep Going :)");
    impactLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    impactLabel.setFont(new Font("Arial", Font.BOLD, 20));
    impactLabel.setForeground(new Color(0,128,0));

    card.add(Box.createVerticalStrut(25));
    card.add(welcomeLabel);
    card.add(Box.createVerticalStrut(25));
    card.add(activeLabel);
    card.add(Box.createVerticalStrut(10));
    card.add(completedLabel);
    card.add(Box.createVerticalStrut(20));
    card.add(impactLabel);

    contentPanel.add(card);

    contentPanel.revalidate();
    contentPanel.repaint();
}
    
    private void showEditProfile(){

    contentPanel.removeAll();
    contentPanel.setLayout(new GridBagLayout());

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setPreferredSize(new Dimension(550,500));
    panel.setBorder(BorderFactory.createLineBorder(new Color(34,139,34),2));
    panel.setBackground(Color.WHITE);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8,8,8,8);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JTextField name = new JTextField(15);
    JTextField contact = new JTextField(15);
    JTextField phone = new JTextField(15);
    JTextField vehicle = new JTextField(15);
    JTextField locality = new JTextField(15);
    JTextField pincode = new JTextField(15);
    JTextField address = new JTextField(15);
    JTextField regno = new JTextField(15);

    JButton editBtn = new JButton("Edit");
    JButton saveBtn = new JButton("Save Changes");
    JButton changePassBtn = new JButton("Change Password");

    saveBtn.setEnabled(false);

    // Load existing NGO values
    try{
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT ngo_name, contact_person, phone, vehicle_number, " +
            "ngo_locality, ngo_pincode, ngo_address_link, gov_registration_no " +
            "FROM ngo WHERE ngo_id=?");

        ps.setInt(1, ngoId);
        ResultSet rs = ps.executeQuery();

        if(rs.next()){
            name.setText(rs.getString(1));
            contact.setText(rs.getString(2));
            phone.setText(rs.getString(3));
            vehicle.setText(rs.getString(4));
            locality.setText(rs.getString(5));
            pincode.setText(rs.getString(6));
            address.setText(rs.getString(7));
            regno.setText(rs.getString(8));
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    JTextField[] fields = {name,contact,phone,vehicle,locality,pincode,address,regno};
    for(JTextField f : fields){
        f.setEditable(false);
    }

    int y=0;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("NGO Name:"), gbc);
    gbc.gridx=1; panel.add(name, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Contact Person:"), gbc);
    gbc.gridx=1; panel.add(contact, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Phone:"), gbc);
    gbc.gridx=1; panel.add(phone, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Vehicle No:"), gbc);
    gbc.gridx=1; panel.add(vehicle, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Locality:"), gbc);
    gbc.gridx=1; panel.add(locality, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Pincode:"), gbc);
    gbc.gridx=1; panel.add(pincode, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Address Link:"), gbc);
    gbc.gridx=1; panel.add(address, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Gov Reg No:"), gbc);
    gbc.gridx=1; panel.add(regno, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(editBtn, gbc);
    gbc.gridx=1; panel.add(saveBtn, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
    panel.add(changePassBtn, gbc);

    // Enable editing
    editBtn.addActionListener(e -> {
        for(JTextField f : fields){
            f.setEditable(true);
        }
        saveBtn.setEnabled(true);
    });

    // ================= SAVE WITH FULL VALIDATION =================
    saveBtn.addActionListener(e -> {

        // Password validation removed here (only in change password)

        // NGO Name validation
        if(!name.getText().trim().matches("^[A-Za-z ]+$")){
            JOptionPane.showMessageDialog(this,
                    "NGO Name can contain only letters and spaces");
            return;
        }

        // Contact Person validation
        if(!contact.getText().trim().matches("^[A-Za-z ]+$")){
            JOptionPane.showMessageDialog(this,
                    "Contact Person can contain only letters and spaces");
            return;
        }

        // Phone validation
        if(!phone.getText().trim().matches("\\d{10}")){
            JOptionPane.showMessageDialog(this,
                    "Phone number must be exactly 10 digits");
            return;
        }

        // Vehicle validation
        if(!vehicle.getText().trim().matches("^[A-Za-z0-9/]+$")){
            JOptionPane.showMessageDialog(this,
                    "Vehicle Number can contain only letters, numbers and '/' (no spaces)");
            return;
        }

        // Locality validation
        if(!locality.getText().trim().matches("^[A-Za-z ]+$")){
            JOptionPane.showMessageDialog(this,
                    "Locality can contain only letters and spaces");
            return;
        }

        // Pincode validation
        if(!pincode.getText().trim().matches("\\d{6}")){
            JOptionPane.showMessageDialog(this,
                    "Pincode must be exactly 6 digits");
            return;
        }

        // Registration validation
        if(!regno.getText().trim().matches("^[A-Za-z0-9/]+$")){
            JOptionPane.showMessageDialog(this,
                    "Registration No can contain only letters, numbers and '/' (no spaces)");
            return;
        }

        try{
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "UPDATE ngo SET ngo_name=?, contact_person=?, phone=?, " +
                "vehicle_number=?, ngo_locality=?, ngo_pincode=?, " +
                "ngo_address_link=?, gov_registration_no=? " +
                "WHERE ngo_id=?");

            ps.setString(1, name.getText().trim());
            ps.setString(2, contact.getText().trim());
            ps.setString(3, phone.getText().trim());
            ps.setString(4, vehicle.getText().trim());
            ps.setString(5, locality.getText().trim());
            ps.setString(6, pincode.getText().trim());
            ps.setString(7, address.getText().trim());
            ps.setString(8, regno.getText().trim());
            ps.setInt(9, ngoId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Profile updated successfully");

            showEditProfile();

        }catch(Exception ex){
            ex.printStackTrace();
        }
    });

    changePassBtn.addActionListener(e -> showNGOChangePassword());

    contentPanel.add(panel);
    contentPanel.revalidate();
    contentPanel.repaint();
}
    
    private void showNGOChangePassword(){

    JPasswordField oldPass = new JPasswordField();
    JPasswordField newPass = new JPasswordField();

    JPanel panel = new JPanel(new GridLayout(2,2));
    panel.add(new JLabel("Old Password:"));
    panel.add(oldPass);
    panel.add(new JLabel("New Password:"));
    panel.add(newPass);

    int result = JOptionPane.showConfirmDialog(
            this, panel,
            "Change Password",
            JOptionPane.OK_CANCEL_OPTION);

    if(result != JOptionPane.OK_OPTION)
        return;

    String oldPassword = new String(oldPass.getPassword());
    String newPassword = new String(newPass.getPassword());

    if(newPassword.length() < 8){
        JOptionPane.showMessageDialog(this,
                "Password must be at least 8 characters");
        return;
    }

    try{
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT password FROM users WHERE user_id=?");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        if(rs.next()){
            String dbPass = rs.getString(1);
            if(!dbPass.equals(oldPassword)){
                JOptionPane.showMessageDialog(this,
                        "Old password incorrect");
                return;
            }
        }

        PreparedStatement ps2 = con.prepareStatement(
            "UPDATE users SET password=? WHERE user_id=?");
        ps2.setString(1, newPassword);
        ps2.setInt(2, userId);
        ps2.executeUpdate();

        JOptionPane.showMessageDialog(this,
                "Password updated successfully");

    }catch(Exception ex){
        ex.printStackTrace();
    }
}

    private void styleButton(JButton btn){
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(34,139,34));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
    }

    private int fetchNgoId(int userId){
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT ngo_id FROM ngo WHERE user_id=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if(rs.next())
                return rs.getInt(1);
        }catch(Exception ex){
            ex.printStackTrace();
        }
        return 0;
    }

    // ================= 1️⃣ VIEW AVAILABLE =================
    private void showAvailable(){
    autoExpire();
    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    JComboBox<String> typeFilter =
            new JComboBox<>(new String[]{"All","VEG","NON-VEG"});

    JComboBox<String> localityFilter = new JComboBox<>();
    JComboBox<String> pincodeFilter = new JComboBox<>();
    JComboBox<String> donorTypeFilter =
    new JComboBox<>(new String[]{"All","Restaurant","Individual"});

    localityFilter.addItem("All");
    pincodeFilter.addItem("All");

    loadLocalities(localityFilter);
    loadPincodes(pincodeFilter);
    
    topPanel.add(new JLabel("Donor Type: "));
    topPanel.add(donorTypeFilter);
    
    topPanel.add(new JLabel("Food Type: "));
    topPanel.add(typeFilter);

    topPanel.add(new JLabel("Locality: "));
    topPanel.add(localityFilter);

    topPanel.add(new JLabel("Pincode: "));
    topPanel.add(pincodeFilter);

    contentPanel.add(topPanel, BorderLayout.NORTH);

    loadAvailableTable("All","All","All","All");

    ActionListener refresh = e ->
    loadAvailableTable(
        typeFilter.getSelectedItem().toString(),
        localityFilter.getSelectedItem().toString(),
        pincodeFilter.getSelectedItem().toString(),
        donorTypeFilter.getSelectedItem().toString()
    );

typeFilter.addActionListener(refresh);
localityFilter.addActionListener(refresh);
pincodeFilter.addActionListener(refresh);
donorTypeFilter.addActionListener(refresh);

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    private void loadLocalities(JComboBox<String> combo){
    try{
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT DISTINCT do_locality FROM donor ORDER BY do_locality");
        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            combo.addItem(rs.getString(1));
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }
}

private void loadPincodes(JComboBox<String> combo){
    try{
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT DISTINCT do_pincode FROM donor ORDER BY do_pincode");
        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            combo.addItem(rs.getString(1));
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }
}

    private void loadAvailableTable(String type,
                                String locality,
                                String pincode,
                                String donorType){
            Component northPanel = null;

    if(contentPanel.getComponentCount() > 0){
        northPanel = contentPanel.getComponent(0);
    }

    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    if(northPanel != null){
        contentPanel.add(northPanel, BorderLayout.NORTH);
    }

    model = new DefaultTableModel();
    table = new JTable(model);
        table.setRowHeight(70);




model.addColumn("ID");
model.addColumn("Food");
model.addColumn("Type");
model.addColumn("Qty(kg)");
model.addColumn("Expiry");
model.addColumn("Photo");
model.addColumn("Donor Name");
model.addColumn("Phone");
model.addColumn("Locality");
model.addColumn("Address Link");
table.getColumn("Photo").setCellRenderer(new DefaultTableCellRenderer(){
    @Override
    protected void setValue(Object value){
        if(value instanceof ImageIcon){
            setIcon((ImageIcon)value);
            setText("");
        }else{
            setIcon(null);
            setText("");
        }
    }
});
table.getColumn("Address Link")
     .setCellRenderer(new DefaultTableCellRenderer(){
         @Override
         public Component getTableCellRendererComponent(
                 JTable table, Object value,
                 boolean isSelected, boolean hasFocus,
                 int row, int column){

             JLabel label = new JLabel(value.toString());
             label.setForeground(Color.BLUE);
             return label;
         }
     });
        try{
            Connection con = DBConnection.getConnection();

            String sql =
    "SELECT f.donation_id, f.food_name, f.food_type, f.quantity_kg, "
  + "f.expiry_time, f.food_image, "
  + "d.donor_name, d.phone, d.do_locality, d.do_address_link "
  + "FROM food_donation f "
  + "JOIN donor d ON f.donor_id=d.donor_id "
  + "WHERE f.status='PENDING' "
  + "AND f.expiry_time > CURRENT_TIMESTAMP ";

java.util.List<String> params = new java.util.ArrayList<>();

if(!type.equals("All")){
    sql += "AND f.food_type=? ";
    params.add(type);
}

if(!locality.equals("All")){
    sql += "AND d.do_locality=? ";
    params.add(locality);
}

if(!pincode.equals("All")){
    sql += "AND d.do_pincode=? ";
    params.add(pincode);
}
if(!donorType.equals("All")){
    sql += "AND d.donor_type=? ";
    params.add(donorType);
}

PreparedStatement ps = con.prepareStatement(sql);

for(int i=0;i<params.size();i++){
    ps.setString(i+1, params.get(i));
}

            ResultSet rs = ps.executeQuery();

            while(rs.next()){

    byte[] imageBytes = rs.getBytes("food_image");
    ImageIcon icon = null;

    if(imageBytes != null){
        ImageIcon original = new ImageIcon(imageBytes);
        Image scaled = original.getImage()
                .getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        icon = new ImageIcon(scaled);
    }

    model.addRow(new Object[]{
        rs.getInt("donation_id"),
        rs.getString("food_name"),
        rs.getString("food_type"),
        rs.getDouble("quantity_kg"),
        rs.getTimestamp("expiry_time"),
        icon,
        rs.getString("donor_name"),
        rs.getString("phone"),
        rs.getString("do_locality"),
        rs.getString("do_address_link")
    });

            }

        }catch(Exception ex){
            ex.printStackTrace();
        }

        JButton collectBtn = new JButton("Collect Selected");
        collectBtn.addActionListener(e -> collectDonation());

        
        // Make Address Link clickable
table.addMouseListener(new java.awt.event.MouseAdapter(){
    public void mouseClicked(java.awt.event.MouseEvent e){
        int row = table.rowAtPoint(e.getPoint());
        int col = table.columnAtPoint(e.getPoint());

        if(table.getColumnName(col).equals("Address Link")){
            String url = table.getValueAt(row,col).toString();
            try{
                Desktop.getDesktop().browse(new java.net.URI(url));
            }catch(Exception ex){
                ex.printStackTrace();
            }
        }
    }
});
        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
contentPanel.add(collectBtn, BorderLayout.SOUTH);
contentPanel.revalidate();
contentPanel.repaint();

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ================= 2️⃣ COLLECT FOOD =================
 private void collectDonation(){

    int row = table.getSelectedRow();
    if(row == -1){
        JOptionPane.showMessageDialog(this,"Select donation first");
        return;
    }

    int donationId = (int) model.getValueAt(row,0);

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Confirm collection initiation?",
            "Confirm",
            JOptionPane.YES_NO_OPTION);

    if(confirm != JOptionPane.YES_OPTION)
        return;

    try{
        Connection con = DBConnection.getConnection();

        // 1️⃣ Insert into collection table
        PreparedStatement ps1 = con.prepareStatement(
            "INSERT INTO collection (collection_id, donation_id, ngo_id) "
          + "VALUES (collection_seq.NEXTVAL, ?, ?)");

        ps1.setInt(1, donationId);
        ps1.setInt(2, ngoId);
        ps1.executeUpdate();

        // 2️⃣ Update donation status to COLLECTION_INITIATED
        PreparedStatement ps2 = con.prepareStatement(
            "UPDATE food_donation "
          + "SET status='COLLECTION_INITIATED' "
          + "WHERE donation_id=?");

        ps2.setInt(1, donationId);
        ps2.executeUpdate();

        JOptionPane.showMessageDialog(this,
                "Collection Initiated Successfully");

        showAvailable();

    }catch(Exception ex){
        ex.printStackTrace();
    }
}
    
    private void autoExpire(){
    try{
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "UPDATE food_donation SET status='EXPIRED' "
          + "WHERE expiry_time < CURRENT_TIMESTAMP AND status IN ('PENDING','COLLECTION_INITIATED')");
        ps.executeUpdate();
    }catch(Exception ex){
        ex.printStackTrace();
    }
}
    
 private void markCollected(){

    int row = table.getSelectedRow();
    if(row == -1){
        JOptionPane.showMessageDialog(this,"Select a row");
        return;
    }

    String status = model.getValueAt(row,7).toString();

    if(!status.equals("COLLECTION_INITIATED")){
        JOptionPane.showMessageDialog(this,
                "Only initiated collections can be completed");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Mark this collection as completed?",
            "Confirm Completion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE
    );

    if(confirm != JOptionPane.YES_OPTION)
        return;

    int donationId = (int) model.getValueAt(row,0);

    try{
        Connection con = DBConnection.getConnection();

        // 1️⃣ Update donation status
        PreparedStatement ps1 = con.prepareStatement(
            "UPDATE food_donation SET status='COLLECTED' WHERE donation_id=?");
        ps1.setInt(1, donationId);
        ps1.executeUpdate();

        // 2️⃣ Update collection table timestamp
        PreparedStatement ps2 = con.prepareStatement(
            "UPDATE collection "
          + "SET collection_date = CURRENT_TIMESTAMP "
          + "WHERE donation_id=?");

        ps2.setInt(1, donationId);
        ps2.executeUpdate();

        JOptionPane.showMessageDialog(this,"Collection Completed");

        // Reload history with collected filter
        showHistory("COLLECTED");

    }catch(Exception ex){
        ex.printStackTrace();
    }
}

    // ================= 3️⃣ MY COLLECTION HISTORY =================
private void showHistory(String statusFilterValue){

    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    // ================= TOP FILTER PANEL =================
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    JComboBox<String> statusFilter =
            new JComboBox<>(new String[]{
                    "All",
                    "COLLECTION_INITIATED",
                    "COLLECTED"
            });

    statusFilter.setSelectedItem(statusFilterValue);

    topPanel.add(new JLabel("Filter: "));
    topPanel.add(statusFilter);

    contentPanel.add(topPanel, BorderLayout.NORTH);

    // ================= TABLE =================
    model = new DefaultTableModel();
    table = new JTable(model);

    model.addColumn("Donation ID");
    model.addColumn("Food");
    model.addColumn("Qty");
    model.addColumn("Donor Name");
    model.addColumn("Phone");
    model.addColumn("Address Link");

    // 🔁 Dynamic Column Heading
    if(statusFilterValue.equals("COLLECTION_INITIATED")){
        model.addColumn("Collection Initiation Date");
    }else{
        model.addColumn("Collection Date");
    }

    model.addColumn("Status");

    // Address link styling
    table.getColumn("Address Link")
            .setCellRenderer(new DefaultTableCellRenderer(){
                @Override
                public Component getTableCellRendererComponent(
                        JTable table, Object value,
                        boolean isSelected, boolean hasFocus,
                        int row, int column){

                    JLabel label = new JLabel(value.toString());
                    label.setForeground(Color.BLUE);
                    return label;
                }
            });

    try{
        Connection con = DBConnection.getConnection();

        String sql =
                "SELECT f.donation_id, f.food_name, f.quantity_kg, "
              + "d.donor_name, d.phone, d.do_address_link, "
              + "c.collection_date, f.status "
              + "FROM collection c "
              + "JOIN food_donation f ON c.donation_id=f.donation_id "
              + "JOIN donor d ON f.donor_id=d.donor_id "
              + "WHERE c.ngo_id=? ";

        if(!statusFilterValue.equals("All")){
            sql += "AND f.status=? ";
        }

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, ngoId);

        if(!statusFilterValue.equals("All")){
            ps.setString(2, statusFilterValue);
        }

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            model.addRow(new Object[]{
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getDouble(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getString(6),
                    rs.getTimestamp(7),
                    rs.getString(8)
            });
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);

    // ================= OPTIONAL PROFESSIONAL TOUCH =================
    JButton doneBtn = new JButton("Collection Done");
    doneBtn.addActionListener(e -> markCollected());

    // 👇 Show button ONLY if initiated filter
    if(statusFilterValue.equals("COLLECTION_INITIATED")){
        contentPanel.add(doneBtn, BorderLayout.SOUTH);
    }

    // ================= Clickable Address =================
    table.addMouseListener(new java.awt.event.MouseAdapter(){
        public void mouseClicked(java.awt.event.MouseEvent e){
            int row = table.rowAtPoint(e.getPoint());
            int col = table.columnAtPoint(e.getPoint());

            if(table.getColumnName(col).equals("Address Link")){
                String url = table.getValueAt(row,col).toString();
                try{
                    Desktop.getDesktop().browse(new java.net.URI(url));
                }catch(Exception ex){
                    ex.printStackTrace();
                }
            }
        }
    });

    // 🔁 Reload when filter changes
    statusFilter.addActionListener(e ->
            showHistory(statusFilter.getSelectedItem().toString())
    );

    contentPanel.revalidate();
    contentPanel.repaint();
}
}

