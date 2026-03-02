/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cfds;
import javax.swing.*;
import java.awt.*;
/**
 *
 * @author mariajose
 */
public class SignupFrame extends JFrame{
    CardLayout cardLayout;
    JPanel mainPanel;

    public SignupFrame() {

        setTitle("ShareMeal - Signup");
        setSize(700, 600);
        setLocationRelativeTo(null);
        BackgroundPanel bgPanel = new BackgroundPanel("/cfds/signupbg.jpg");
        setContentPane(bgPanel);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Role Selection Panel
        JPanel rolePanel = new JPanel(new GridBagLayout());
        rolePanel.setBackground(new Color(200,230,200));

        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(350,200));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(34,139,34),2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15,15,15,15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JButton donorBtn = new JButton("Signup as Donor");
        JButton ngoBtn = new JButton("Signup as NGO");

        donorBtn.setBackground(new Color(34,139,34));
        donorBtn.setForeground(Color.WHITE);

        ngoBtn.setBackground(new Color(34,139,34));
        ngoBtn.setForeground(Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        card.add(donorBtn, gbc);

        gbc.gridy = 1;
        card.add(ngoBtn, gbc);

        rolePanel.add(card);

        mainPanel.add(rolePanel, "ROLE");
        mainPanel.add(new DonorSignupPanel(), "DONOR");
        mainPanel.add(new NGOSignupPanel(), "NGO");

        donorBtn.addActionListener(e -> cardLayout.show(mainPanel, "DONOR"));
        ngoBtn.addActionListener(e -> cardLayout.show(mainPanel, "NGO"));

        add(mainPanel);
        setVisible(true);
    }
    class BackgroundPanel extends JPanel {

    private Image backgroundImage;

    public BackgroundPanel(String path) {
        backgroundImage = new ImageIcon(
                getClass().getResource(path)
        ).getImage();
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage, 0, 0,
                getWidth(), getHeight(), this);
    }
}
}
