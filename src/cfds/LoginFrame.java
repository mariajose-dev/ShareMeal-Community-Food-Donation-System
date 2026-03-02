package cfds;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    JTextField username;
    JPasswordField password;
    JComboBox<String> roleBox;

    public LoginFrame() {

        setTitle("ShareMeal - Login");
        setSize(500, 450);
        setLocationRelativeTo(null);

        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(200,230,200));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(350,300));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createLineBorder(new Color(34,139,34),2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        username = new JTextField(15);
        password = new JPasswordField(15);
        roleBox = new JComboBox<>(new String[]{"DONOR","NGO","ADMIN"});

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(34,139,34));
        loginBtn.setForeground(Color.WHITE);

                JLabel title = new JLabel("Login Form");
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

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Email/Username:"), gbc);
        gbc.gridx=1; formPanel.add(username, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx=1; formPanel.add(password, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx=1; formPanel.add(roleBox, gbc); y++;

        gbc.gridx=0; gbc.gridy=y; gbc.gridwidth=2;
        formPanel.add(loginBtn, gbc);

        add(formPanel);

        loginBtn.addActionListener(e -> loginUser());

        setVisible(true);
    }

    private void loginUser() {
        
        if(username.getText().equals("admin") &&
            new String(password.getPassword()).equals("pass") &&
            roleBox.getSelectedItem().toString().equals("ADMIN")) {

            JOptionPane.showMessageDialog(this, "Admin Login Successful");
            new AdminDashboard();
            dispose();
            return;
        }
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM users WHERE username=? AND password=? AND role=? AND status='Active'";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, username.getText());
            ps.setString(2, new String(password.getPassword()));
            ps.setString(3, roleBox.getSelectedItem().toString());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful");

                String role = rs.getString("role");

                if(role.equals("ADMIN")) {
                    new AdminDashboard();
                } else if(role.equals("DONOR")) {
                    new DonorDashboard(rs.getInt("user_id"));
                } else {
                    new NGODashboard(rs.getInt("user_id"));
                }

                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
