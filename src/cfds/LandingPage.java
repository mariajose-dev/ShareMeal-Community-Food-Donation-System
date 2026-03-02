/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cfds;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
/**
 *
 * @author cclab42
 */
public class LandingPage extends JFrame  {
        public LandingPage() {

        setTitle("ShareMeal:Community Food Donation System");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== HEADER PANEL =====
        JPanel header = new JPanel();
        header.setBackground(new Color(34, 139, 34));
        header.setLayout(new FlowLayout(FlowLayout.RIGHT));

        JLabel title = new JLabel("ShareMeal");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JButton signupBtn = new JButton("Signup");
        JButton loginBtn = new JButton("Login");

        header.add(title);
        header.add(Box.createHorizontalStrut(400));
        header.add(signupBtn);
        header.add(loginBtn);

        add(header, BorderLayout.NORTH);

// ===== BACKGROUND PANEL =====
JPanel bgPanel = new BackgroundPanel();
bgPanel.setLayout(new BorderLayout());

// Transparent text container
JPanel textPanel = new JPanel();
textPanel.setOpaque(false);
textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

JLabel welcome = new JLabel(
        "Welcome to Community Food Donation System",
        JLabel.CENTER);

welcome.setForeground(Color.WHITE);
welcome.setFont(new Font("Arial", Font.BOLD, 30));
welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

JLabel quote = new JLabel(
        "\"A shared meal is life's simplest form of celebration\"",
        JLabel.CENTER);

quote.setForeground(new Color(240,240,240));
quote.setFont(new Font("Arial", Font.ITALIC, 18));
quote.setAlignmentX(Component.CENTER_ALIGNMENT);

// Proper vertical centering
textPanel.add(Box.createVerticalGlue());
textPanel.add(welcome);
textPanel.add(Box.createVerticalStrut(20));
textPanel.add(quote);
textPanel.add(Box.createVerticalGlue());

bgPanel.add(textPanel, BorderLayout.CENTER);

add(bgPanel, BorderLayout.CENTER);

        // Button Actions
        signupBtn.addActionListener(e -> new SignupFrame());
        loginBtn.addActionListener(e -> new LoginFrame());

        setVisible(true);
    }
        class BackgroundPanel extends JPanel {

    private Image backgroundImage;

    public BackgroundPanel() {
        backgroundImage = new ImageIcon(
                getClass().getResource("bg_real.jpg")
        ).getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(backgroundImage, 0, 0,
                getWidth(), getHeight(), this);

        // Optional soft dark overlay for readability
        g.setColor(new Color(0, 0, 0, 80));
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}

    public static void main(String[] args) {
        new LandingPage();
    }
    
}
