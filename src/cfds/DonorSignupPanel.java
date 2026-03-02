/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cfds;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
/**
 *
 * @author cclab42
 */
public class DonorSignupPanel extends JPanel {
        JTextField email, name, phone, locality, pincode, address;
    JPasswordField password;
    JComboBox<String> donorType;

    public DonorSignupPanel() {

        setLayout(new GridBagLayout());
        setBackground(new Color(200, 230, 200)); // light green
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(450, 450));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(34,139,34),2));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        email = new JTextField(15);
        password = new JPasswordField(15);
        name = new JTextField(15);
        donorType = new JComboBox<>(new String[]{"Individual","Restaurant"});
        phone = new JTextField(15);
        locality = new JTextField(15);
        pincode = new JTextField(15);
        address = new JTextField(15);

        JButton submit = new JButton("Register");
        submit.setBackground(new Color(34,139,34));
        submit.setForeground(Color.WHITE);
        JLabel title = new JLabel("Donor Registration Form");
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

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Donor Name:"), gbc);
        gbc.gridx=1; formPanel.add(name, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Donor Type:"), gbc);
        gbc.gridx=1; formPanel.add(donorType, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx=1; formPanel.add(phone, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Locality:"), gbc);
        gbc.gridx=1; formPanel.add(locality, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Pincode:"), gbc);
        gbc.gridx=1; formPanel.add(pincode, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Google Maps Link:"), gbc);
        gbc.gridx=1; formPanel.add(address, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
        formPanel.add(submit, gbc);

        add(formPanel);

        submit.addActionListener(e -> registerDonor());
    }
    
    private void registerDonor() {      
        if (!email.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Invalid Email Format");
            return;
        }
        if (password.getPassword().length < 8) {
            JOptionPane.showMessageDialog(this, "Password must be at least 8 characters");
            return;
        }
        // Phone number validation: exactly 10 digits
        if (!phone.getText().trim().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits");
            return;
        }
    
        // Pincode validation: exactly 6 digits
        if (!pincode.getText().trim().matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this, "Pincode must be exactly 6 digits");
            return;
        }
        // Name validation: only letters and spaces
        if (!name.getText().trim().matches("^[A-Za-z ]+$")) {
            JOptionPane.showMessageDialog(this, "Name can only contain letters and spaces");
            return;
        }

        // Locality validation: only letters and spaces
        if (!locality.getText().trim().matches("^[A-Za-z ]+$")) {
            JOptionPane.showMessageDialog(this, "Locality can only contain letters and spaces");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            // Insert into USERS using sequence
            String userSql = "INSERT INTO users (user_id, username, password, role) VALUES (users_seq.NEXTVAL, ?, ?, 'DONOR')";
            PreparedStatement ps1 = con.prepareStatement(userSql);

            ps1.setString(1, email.getText());
            ps1.setString(2, new String(password.getPassword()));
            ps1.executeUpdate();

            // Get inserted user_id manually
            String getUserIdSql = "SELECT user_id FROM users WHERE username=?";
            PreparedStatement psGet = con.prepareStatement(getUserIdSql);
            psGet.setString(1, email.getText());
            ResultSet rs = psGet.executeQuery();

            int userId = 0;
            if(rs.next()){
                userId = rs.getInt("user_id");
            }

            // Insert into DONOR
            String donorSql = "INSERT INTO donor (donor_id, user_id, donor_name, donor_type, phone, do_locality, do_pincode, do_address_link) VALUES (donor_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps2 = con.prepareStatement(donorSql);

            ps2.setInt(1, userId);
            ps2.setString(2, name.getText());
            ps2.setString(3, donorType.getSelectedItem().toString());
            ps2.setString(4, phone.getText());
            ps2.setString(5, locality.getText());
            ps2.setString(6, pincode.getText());
            ps2.setString(7, address.getText());

            ps2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Donor Registered Successfully!");
            new LoginFrame();
            SwingUtilities.getWindowAncestor(this).dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
