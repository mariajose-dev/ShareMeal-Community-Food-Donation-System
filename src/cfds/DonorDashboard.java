package cfds;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.sql.*;
import java.util.Calendar;

public class DonorDashboard extends JFrame {

    private int userId;
    private int donorId;

    private JPanel contentPanel;
    private JTable table;
    private DefaultTableModel model;
   
    public DonorDashboard(int userId) {
        this.userId = userId;
        this.donorId = fetchDonorId(userId);

        setTitle("ShareMeal - Donor Dashboard");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel();
        header.setBackground(new Color(34,139,34));
        header.setPreferredSize(new Dimension(1100,60));

        JLabel title = new JLabel("DONOR DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        header.add(title);
        add(header, BorderLayout.NORTH);

        // SIDEBAR
        JPanel sidebar = new JPanel(new GridLayout(5,1,10,10));
        sidebar.setBackground(new Color(45,160,45));
        sidebar.setPreferredSize(new Dimension(200,600));

        JButton addBtn = new JButton("Add Donation");
        JButton viewBtn = new JButton("My Donations");
        JButton statsBtn = new JButton("Statistics");
        JButton profileBtn = new JButton("Edit Profile");
        styleButton(profileBtn);
        sidebar.add(profileBtn);
        JButton logoutBtn = new JButton("Logout");

        styleButton(addBtn);
        styleButton(viewBtn);
        styleButton(statsBtn);
        styleButton(logoutBtn);

        sidebar.add(addBtn);
        sidebar.add(viewBtn);
        sidebar.add(statsBtn);
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        addBtn.addActionListener(e -> showAddDonation());
        viewBtn.addActionListener(e -> showMyDonations());
        profileBtn.addActionListener(e -> showEditProfile());
        statsBtn.addActionListener(e -> showStatistics());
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

    String donorName = "";
    double totalSavedKg = 0;

    try{
        Connection con = DBConnection.getConnection();

        // 1️⃣ Get donor name
        PreparedStatement ps1 = con.prepareStatement(
                "SELECT donor_name FROM donor WHERE donor_id=?");
        ps1.setInt(1, donorId);
        ResultSet rs1 = ps1.executeQuery();

        if(rs1.next()){
            donorName = rs1.getString(1);
        }

        // 2️⃣ Calculate total kg saved (only collected)
        PreparedStatement ps2 = con.prepareStatement(
                "SELECT NVL(SUM(quantity_kg),0) " +
                "FROM food_donation " +
                "WHERE donor_id=? AND status='COLLECTED'");
        ps2.setInt(1, donorId);
        ResultSet rs2 = ps2.executeQuery();

        if(rs2.next()){
            totalSavedKg = rs2.getDouble(1);
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setPreferredSize(new Dimension(500,250));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createLineBorder(
            new Color(34,139,34),3));

    JLabel welcomeLabel = new JLabel(
            "Welcome, " + donorName,
            JLabel.CENTER);

    welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
    welcomeLabel.setForeground(new Color(34,139,34));

    JLabel impactLabel = new JLabel(
            "Food Saved: " + totalSavedKg + " Kg",
            JLabel.CENTER);

    impactLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    impactLabel.setFont(new Font("Arial", Font.BOLD, 20));
    impactLabel.setForeground(new Color(0,128,0));

    JLabel subText = new JLabel(
            "Thank you for reducing food waste :)",
            JLabel.CENTER);

    subText.setAlignmentX(Component.CENTER_ALIGNMENT);
    subText.setFont(new Font("Arial", Font.PLAIN, 16));

    card.add(Box.createVerticalStrut(25));
    card.add(welcomeLabel);
    card.add(Box.createVerticalStrut(20));
    card.add(impactLabel);
    card.add(Box.createVerticalStrut(15));
    card.add(subText);

    contentPanel.add(card);

    contentPanel.revalidate();
    contentPanel.repaint();
}

    private void styleButton(JButton btn){
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(34,139,34));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
    }
    
    private void showEditProfile(){

    contentPanel.removeAll();
    contentPanel.setLayout(new GridBagLayout());

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setPreferredSize(new Dimension(500,400));
    panel.setBorder(BorderFactory.createLineBorder(new Color(34,139,34),2));
    panel.setBackground(Color.WHITE);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10,10,10,10);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JTextField nameField = new JTextField(15);
    JTextField phoneField = new JTextField(15);
    JTextField localityField = new JTextField(15);
    JTextField pincodeField = new JTextField(15);
    JTextField addressField = new JTextField(15);

    JButton editBtn = new JButton("Edit");
    JButton saveBtn = new JButton("Save Changes");
    JButton changePassBtn = new JButton("Change Password");

    saveBtn.setEnabled(false);

    // Load existing values
    try{
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "SELECT donor_name, phone, do_locality, do_pincode, do_address_link "
          + "FROM donor WHERE donor_id=?");
        ps.setInt(1, donorId);
        ResultSet rs = ps.executeQuery();

        if(rs.next()){
            nameField.setText(rs.getString(1));
            phoneField.setText(rs.getString(2));
            localityField.setText(rs.getString(3));
            pincodeField.setText(rs.getString(4));
            addressField.setText(rs.getString(5));
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    // Initially read-only
    JTextField[] fields = {
        nameField, phoneField, localityField, pincodeField, addressField
    };

    for(JTextField f : fields){
        f.setEditable(false);
    }

    // Layout
    int y=0;
    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Name:"), gbc);
    gbc.gridx=1; panel.add(nameField, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Phone:"), gbc);
    gbc.gridx=1; panel.add(phoneField, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Locality:"), gbc);
    gbc.gridx=1; panel.add(localityField, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Pincode:"), gbc);
    gbc.gridx=1; panel.add(pincodeField, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(new JLabel("Address Link:"), gbc);
    gbc.gridx=1; panel.add(addressField, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; panel.add(editBtn, gbc);
    gbc.gridx=1; panel.add(saveBtn, gbc); y++;

    gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
    panel.add(changePassBtn, gbc);

    // Edit button
    editBtn.addActionListener(e -> {
        for(JTextField f : fields){
            f.setEditable(true);
        }
        saveBtn.setEnabled(true);
    });

saveBtn.addActionListener(e -> {

    String name = nameField.getText().trim();
    String phone = phoneField.getText().trim();
    String locality = localityField.getText().trim();
    String pincode = pincodeField.getText().trim();
    String address = addressField.getText().trim();

    // Name validation
    if(!name.matches("^[A-Za-z ]+$")){
        JOptionPane.showMessageDialog(this,
                "Name can only contain letters and spaces");
        return;
    }

    // Phone validation
    if(!phone.matches("\\d{10}")){
        JOptionPane.showMessageDialog(this,
                "Phone number must be exactly 10 digits");
        return;
    }

    // Locality validation
    if(!locality.matches("^[A-Za-z ]+$")){
        JOptionPane.showMessageDialog(this,
                "Locality can only contain letters and spaces");
        return;
    }

    // Pincode validation
    if(!pincode.matches("\\d{6}")){
        JOptionPane.showMessageDialog(this,
                "Pincode must be exactly 6 digits");
        return;
    }

    try{
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "UPDATE donor SET donor_name=?, phone=?, do_locality=?, do_pincode=?, do_address_link=? "
          + "WHERE donor_id=?");

        ps.setString(1, name);
        ps.setString(2, phone);
        ps.setString(3, locality);
        ps.setString(4, pincode);
        ps.setString(5, address);
        ps.setInt(6, donorId);

        ps.executeUpdate();

        JOptionPane.showMessageDialog(this,
                "Profile updated successfully");

        showEditProfile();

    }catch(Exception ex){
        ex.printStackTrace();
    }
});

    // Change password
    changePassBtn.addActionListener(e -> showChangePassword());

    contentPanel.add(panel);
    contentPanel.revalidate();
    contentPanel.repaint();
}
    
private void showChangePassword(){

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

    // New password validation
    if(newPassword.length() < 8){
        JOptionPane.showMessageDialog(this,
                "Password must be at least 8 characters");
        return;
    }

    try{
        Connection con = DBConnection.getConnection();

        // Verify old password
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

        // Update password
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

    private int fetchDonorId(int userId){
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT donor_id FROM donor WHERE user_id=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getInt("donor_id");
            }
        }catch(Exception ex){
            ex.printStackTrace();
        }
        return 0;
    }

    // ================= ADD DONATION =================
    private void showAddDonation(){

        contentPanel.removeAll();
        contentPanel.setLayout(new GridBagLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(500,400));
        form.setBorder(BorderFactory.createLineBorder(new Color(34,139,34),2));
        form.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField foodName = new JTextField(15);
        JComboBox<String> foodType = new JComboBox<>(new String[]{"VEG","NON-VEG"});
        JTextField quantity = new JTextField(15);
        SpinnerDateModel dateModel = new SpinnerDateModel();
        JSpinner dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        SpinnerDateModel timeModel = new SpinnerDateModel();
        JSpinner timeSpinner = new JSpinner(timeModel);
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "HH:mm:ss"));
        
        JButton imageBtn = new JButton("Select Image (Optional)");
        JLabel imageLabel = new JLabel("No file selected");
        JButton submit = new JButton("Add Donation");

        final File[] selectedFile = new File[1];

        imageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if(chooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                selectedFile[0] = chooser.getSelectedFile();
                imageLabel.setText(selectedFile[0].getName());
            }
        });

        int y=0;
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Food Name:"), gbc);
        gbc.gridx=1; form.add(foodName, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Food Type:"), gbc);
        gbc.gridx=1; form.add(foodType, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Quantity (kg):"), gbc);
        gbc.gridx=1; form.add(quantity, gbc); y++;

        gbc.gridx=0; gbc.gridy=y;
        form.add(new JLabel("Expiry Date:"), gbc);

        gbc.gridx=1;
        form.add(dateSpinner, gbc);
        y++;

        gbc.gridx=0; gbc.gridy=y;
        form.add(new JLabel("Expiry Time:"), gbc);

        gbc.gridx=1;
        form.add(timeSpinner, gbc);
        y++;

        gbc.gridx=0; gbc.gridy=y; form.add(imageBtn, gbc);
        gbc.gridx=1; form.add(imageLabel, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
        form.add(submit, gbc);

        submit.addActionListener(e -> {
            try{
                
            if(foodName.getText().trim().isEmpty()){
            JOptionPane.showMessageDialog(this,"Food name is required");
            return;
        }

        double qty;

        try{
            qty = Double.parseDouble(quantity.getText().trim());
            if(qty <= 0){
                JOptionPane.showMessageDialog(this,"Quantity must be greater than 0");
                return;
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Invalid quantity");
            return;
        }
        
                Connection con = DBConnection.getConnection();
                String sql = "INSERT INTO food_donation "
        + "(donation_id, donor_id, food_name, food_type, quantity_kg, expiry_time, food_image) "
        + "VALUES (food_donation_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, donorId);
                ps.setString(2, foodName.getText().trim());
                ps.setString(3, foodType.getSelectedItem().toString());
                ps.setDouble(4, qty);
                java.util.Date dateValue = (java.util.Date) dateSpinner.getValue();
java.util.Date timeValue = (java.util.Date) timeSpinner.getValue();

Calendar calDate = Calendar.getInstance();
calDate.setTime(dateValue);

Calendar calTime = Calendar.getInstance();
calTime.setTime(timeValue);

calDate.set(Calendar.HOUR_OF_DAY, calTime.get(Calendar.HOUR_OF_DAY));
calDate.set(Calendar.MINUTE, calTime.get(Calendar.MINUTE));
calDate.set(Calendar.SECOND, calTime.get(Calendar.SECOND));

Timestamp ts = new Timestamp(calDate.getTimeInMillis());
if(ts.before(new Timestamp(System.currentTimeMillis()))){
    JOptionPane.showMessageDialog(this,"Expiry must be future time");
    return;
}

ps.setTimestamp(5, ts);

                if(selectedFile[0]!=null){
                    FileInputStream fis = new FileInputStream(selectedFile[0]);
                    ps.setBinaryStream(6, fis, selectedFile[0].length());
                } else {
                    ps.setNull(6, Types.BLOB);
                }

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this,"Donation Added Successfully");
                showMyDonations();

            }catch(Exception ex){
                ex.printStackTrace();
            }
        });

        contentPanel.add(form);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ================= AUTO EXPIRY =================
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

    // ================= VIEW DONATIONS =================
private void showMyDonations(){

    autoExpire();

    contentPanel.removeAll();
    contentPanel.setLayout(new BorderLayout());

    model = new DefaultTableModel();
    table = new JTable(model);

    model.addColumn("ID");
    model.addColumn("Food");
    model.addColumn("Type");
    model.addColumn("Qty(kg)");
    model.addColumn("Expiry");
    model.addColumn("Status");

    try{
        Connection con = DBConnection.getConnection();

        String sql =
            "SELECT donation_id, food_name, food_type, quantity_kg, expiry_time, status "
          + "FROM food_donation WHERE donor_id=?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, donorId);

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            model.addRow(new Object[]{
                rs.getInt("donation_id"),
                rs.getString("food_name"),
                rs.getString("food_type"),
                rs.getDouble("quantity_kg"),
                rs.getTimestamp("expiry_time"),
                rs.getString("status")
            });
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    // STATUS COLORING
    table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
        public Component getTableCellRendererComponent(
            JTable table,Object value,boolean isSelected,
            boolean hasFocus,int row,int col){

            Component c = super.getTableCellRendererComponent(
                table,value,isSelected,hasFocus,row,col);

            String status = table.getValueAt(row,5).toString();

            if(status.equals("COLLECTED"))
    c.setBackground(new Color(200,255,200)); // Green
else if(status.equals("PENDING"))
    c.setBackground(new Color(255,255,200)); // Yellow
else if(status.equals("COLLECTION_INITIATED"))
    c.setBackground(new Color(200,230,255)); // Light Blue
else
    c.setBackground(new Color(255,200,200)); // Red (Expired)

            return c;
        }
    });

    JPanel btnPanel = new JPanel();
    JButton edit = new JButton("Edit");
    JButton cancel = new JButton("Cancel Donation");

    btnPanel.add(edit);
    btnPanel.add(cancel);

    cancel.addActionListener(e -> cancelDonation());
    edit.addActionListener(e -> editDonation());

    contentPanel.add(new JScrollPane(table),BorderLayout.CENTER);
    contentPanel.add(btnPanel,BorderLayout.SOUTH);

    contentPanel.revalidate();
    contentPanel.repaint();
}

private void cancelDonation(){

    int row = table.getSelectedRow();
    if(row == -1){
        JOptionPane.showMessageDialog(this,"Select a donation first");
        return;
    }

    String status = model.getValueAt(row,5).toString();

    if(!status.equals("PENDING")){
        JOptionPane.showMessageDialog(this,
                "Only pending donations can be cancelled");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel this donation? Note: Will not be able to Reverse this operation",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if(confirm != JOptionPane.YES_OPTION){
        return;
    }

    int id = (int) model.getValueAt(row,0);

    try{
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "UPDATE food_donation " +
            "SET status='CANCELLED' " +
            "WHERE donation_id=? " +
            "AND status='PENDING'"
        );

        ps.setInt(1, id);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this,
                "Donation cancelled successfully");

        showMyDonations();

    }catch(Exception ex){
        ex.printStackTrace();
    }
}

 private void editDonation(){

    int row = table.getSelectedRow();
    if(row == -1){
        JOptionPane.showMessageDialog(this,"Select a row first");
        return;
    }

    String status = model.getValueAt(row,5).toString();
    if(!status.equals("PENDING")){
        JOptionPane.showMessageDialog(this,"Only pending donation can be edited");
        return;
    }

    int id = (int)model.getValueAt(row,0);

    String newQty = JOptionPane.showInputDialog(this,"Enter new quantity:");

    if(newQty == null) return; // user pressed cancel

    double qty;

    try{
        qty = Double.parseDouble(newQty.trim());
        if(qty <= 0){
            JOptionPane.showMessageDialog(this,"Quantity must be positive number");
            return;
        }
    }catch(Exception ex){
        JOptionPane.showMessageDialog(this,"Quantity must be numeric");
        return;
    }

    String newExp = JOptionPane.showInputDialog(this,
            "Enter new expiry (yyyy-MM-dd HH:mm:ss)");

    if(newExp == null) return;

    Timestamp ts;

    try{
        ts = Timestamp.valueOf(newExp.trim());
    }catch(Exception ex){
        JOptionPane.showMessageDialog(this,
                "Invalid date format. Use yyyy-MM-dd HH:mm:ss");
        return;
    }

    // Expiry must be future
    Timestamp now = new Timestamp(System.currentTimeMillis());

    if(!ts.after(now)){
        JOptionPane.showMessageDialog(this,
                "Expiry must be future date/time");
        return;
    }

    try{
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "UPDATE food_donation SET quantity_kg=?, expiry_time=? WHERE donation_id=?");

        ps.setDouble(1, qty);
        ps.setTimestamp(2, ts);
        ps.setInt(3, id);

        ps.executeUpdate();

        JOptionPane.showMessageDialog(this,"Donation updated successfully");

        showMyDonations();

    }catch(Exception ex){
        ex.printStackTrace();
    }
}

// ================= STATISTICS =================
private void showStatistics(){

    contentPanel.removeAll();

    // 2 rows × 3 columns
    contentPanel.setLayout(new GridLayout(2,3,20,20));

    try{
        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "SELECT COUNT(*), " +
            "NVL(SUM(CASE WHEN status='PENDING' THEN 1 END),0), " +
            "NVL(SUM(CASE WHEN status='COLLECTION_INITIATED' THEN 1 END),0), " +
            "NVL(SUM(CASE WHEN status='COLLECTED' THEN 1 END),0), " +
            "NVL(SUM(CASE WHEN status='EXPIRED' THEN 1 END),0), " +
            "NVL(SUM(CASE WHEN status='CANCELLED' THEN 1 END),0) " +
            "FROM food_donation WHERE donor_id=?"
        );

        ps.setInt(1, donorId);
        ResultSet rs = ps.executeQuery();

        if(rs.next()){

            int total      = rs.getInt(1);
            int pending    = rs.getInt(2);
            int initiated  = rs.getInt(3);
            int collected  = rs.getInt(4);
            int expired    = rs.getInt(5);
            int cancelled  = rs.getInt(6);

            contentPanel.add(statCard("Total", total, Color.BLUE));
            contentPanel.add(statCard("Pending", pending, Color.ORANGE));
            contentPanel.add(statCard("Initiated", initiated, new Color(70,130,180)));
            contentPanel.add(statCard("Collected", collected, new Color(34,139,34)));
            contentPanel.add(statCard("Expired", expired, Color.RED));
            contentPanel.add(statCard("Cancelled", cancelled, Color.GRAY));
        }

    }catch(Exception ex){
        ex.printStackTrace();
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}

    private JPanel statCard(String title,int value,Color color){
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(color,3));
        JLabel t = new JLabel(title,JLabel.CENTER);
        t.setFont(new Font("Arial",Font.BOLD,16));
        JLabel v = new JLabel(String.valueOf(value),JLabel.CENTER);
        v.setFont(new Font("Arial",Font.BOLD,30));
        p.add(t,BorderLayout.NORTH);
        p.add(v,BorderLayout.CENTER);
        return p;
    }
}