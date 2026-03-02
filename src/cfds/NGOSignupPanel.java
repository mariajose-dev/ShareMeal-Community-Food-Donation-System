package cfds;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class NGOSignupPanel extends JPanel {

    JTextField email, name, contact, phone, vehicle, locality, pincode, address, regno;
    JPasswordField password;

    public NGOSignupPanel() {

        setLayout(new GridBagLayout());
        setBackground(new Color(200, 230, 200)); // light green background

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(500, 520));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(34,139,34), 2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        email = new JTextField(15);
        password = new JPasswordField(15);
        name = new JTextField(15);
        contact = new JTextField(15);
        phone = new JTextField(15);
        vehicle = new JTextField(15);
        locality = new JTextField(15);
        pincode = new JTextField(15);
        address = new JTextField(15);
        regno = new JTextField(15);

        JButton submit = new JButton("Register NGO");
        submit.setBackground(new Color(34,139,34));
        submit.setForeground(Color.WHITE);
        
        JLabel title = new JLabel("NGO Registration Form");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(34,139,34));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        int y = 0;
        // Add Title
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 2;
        formPanel.add(title, gbc);
        y++;

        // Reset gridwidth for normal fields
        gbc.gridwidth = 1;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx=1; formPanel.add(email, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx=1; formPanel.add(password, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("NGO Name:"), gbc);
        gbc.gridx=1; formPanel.add(name, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Contact Person:"), gbc);
        gbc.gridx=1; formPanel.add(contact, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx=1; formPanel.add(phone, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Vehicle Number:"), gbc);
        gbc.gridx=1; formPanel.add(vehicle, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Locality:"), gbc);
        gbc.gridx=1; formPanel.add(locality, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Pincode:"), gbc);
        gbc.gridx=1; formPanel.add(pincode, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Google Maps Link:"), gbc);
        gbc.gridx=1; formPanel.add(address, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Gov Reg No:"), gbc);
        gbc.gridx=1; formPanel.add(regno, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
        formPanel.add(submit, gbc);

        add(formPanel);

        submit.addActionListener(e -> registerNGO());
    }

    private void registerNGO() {
        // Email validation
        if (!email.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Invalid Email Format");
            return;
        }

        // Password validation
        if (password.getPassword().length < 8) {
            JOptionPane.showMessageDialog(this, "Password must be at least 8 characters");
            return;
        }

        // NGO Name validation (letters and spaces only)
        if (!name.getText().trim().matches("^[A-Za-z ]+$")) {
            JOptionPane.showMessageDialog(this, "NGO Name can contain only letters and spaces");
            return;
        }

        // Contact Person validation (letters and spaces only)
        if (!contact.getText().trim().matches("^[A-Za-z ]+$")) {
            JOptionPane.showMessageDialog(this, "Contact Person can contain only letters and spaces");
            return;
        }

        // Phone validation (exactly 10 digits)
        if (!phone.getText().trim().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits");
            return;
        }

        // Vehicle number (letters, numbers and / only — no spaces)
        if (!vehicle.getText().trim().matches("^[A-Za-z0-9/]+$")) {
            JOptionPane.showMessageDialog(this, "Vehicle Number can contain only letters, numbers and '/' (no spaces)");
            return;
        }

        // Locality validation (letters and spaces only)
        if (!locality.getText().trim().matches("^[A-Za-z ]+$")) {
            JOptionPane.showMessageDialog(this, "Locality can contain only letters and spaces");
            return;
        }

        // Pincode validation (exactly 6 digits)
        if (!pincode.getText().trim().matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this, "Pincode must be exactly 6 digits");
            return;
        }

        // Gov Registration Number (letters, numbers and / only — no spaces)
        if (!regno.getText().trim().matches("^[A-Za-z0-9/]+$")) {
            JOptionPane.showMessageDialog(this, "Registration No can contain only letters, numbers and '/' (no spaces)");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            String userSql = "INSERT INTO users (user_id, username, password, role) VALUES (users_seq.NEXTVAL, ?, ?, 'NGO')";
            PreparedStatement ps1 = con.prepareStatement(userSql);

            ps1.setString(1, email.getText());
            ps1.setString(2, new String(password.getPassword()));
            ps1.executeUpdate();

            // Fetch user_id
            String getUserIdSql = "SELECT user_id FROM users WHERE username=?";
            PreparedStatement psGet = con.prepareStatement(getUserIdSql);
            psGet.setString(1, email.getText());
            ResultSet rs = psGet.executeQuery();

            int userId = 0;
            if(rs.next()){
                userId = rs.getInt("user_id");
            }

            String ngoSql = "INSERT INTO ngo (ngo_id, user_id, ngo_name, contact_person, phone, vehicle_number, ngo_locality, ngo_pincode, ngo_address_link, gov_registration_no) VALUES (ngo_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps2 = con.prepareStatement(ngoSql);

            ps2.setInt(1, userId);
            ps2.setString(2, name.getText());
            ps2.setString(3, contact.getText());
            ps2.setString(4, phone.getText());
            ps2.setString(5, vehicle.getText());
            ps2.setString(6, locality.getText());
            ps2.setString(7, pincode.getText());
            ps2.setString(8, address.getText());
            ps2.setString(9, regno.getText());

            ps2.executeUpdate();

            JOptionPane.showMessageDialog(this, "NGO Registered Successfully!");

            new LoginFrame();
            SwingUtilities.getWindowAncestor(this).dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}