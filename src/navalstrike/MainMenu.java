
package navalstrike;

import java.awt.*;
import java.awt.event.*;

public class MainMenu extends Frame implements ActionListener {

    Button createButton, joinButton, exitButton;
    Image logoImage;
    Canvas logoCanvas;

    MainMenu() {

        // Window settings
        setTitle("Naval Strike - Multiplayer Battleship");
        setSize(700, 600);
        setMinimumSize(new Dimension(450, 450));
        setLocationRelativeTo(null);
        setBackground(new Color(10, 25, 47));
        setLayout(new BorderLayout(8, 8));

        // Header Panel
        Panel header = new Panel(new BorderLayout(5, 5));
        header.setBackground(new Color(10, 25, 47));

        // Load Logo
        logoImage = Toolkit.getDefaultToolkit().getImage(
                getClass().getClassLoader().getResource("resources/logo.png"));

        MediaTracker tracker = new MediaTracker(this);
        tracker.addImage(logoImage, 1);

        try {
            tracker.waitForID(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Logo Canvas
        logoCanvas = new Canvas() {

            @Override
            public void paint(Graphics g) {

                int cw = getWidth();
                int ch = getHeight();

                int iw = logoImage.getWidth(this);
                int ih = logoImage.getHeight(this);

                if (iw <= 0 || ih <= 0)
                    return;

                // Logo padding
                int padding = 15;

                int availableW = cw - 2 * padding;
                int availableH = ch - 2 * padding;

                double scale = Math.min(
                        (double) availableW / iw,
                        (double) availableH / ih);

                int w = (int) (iw * scale);
                int h = (int) (ih * scale);

                int x = (cw - w) / 2;
                int y = (ch - h) / 2;

                g.drawImage(logoImage, x, y, w, h, this);
            }
        };

        logoCanvas.setBackground(new Color(10, 25, 47));
        logoCanvas.setPreferredSize(new Dimension(600, 180));

        header.add(logoCanvas, BorderLayout.CENTER);

        // Title
        Label title = new Label("NAVAL STRIKE", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        Label subtitle = new Label(
                "MULTIPLAYER BATTLE ARENA", Label.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(90, 190, 230));

        Panel titlePanel = new Panel(new GridLayout(2, 1, 3, 3));
        titlePanel.setBackground(new Color(10, 25, 47));

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.SOUTH);

        // Center Panel
        Panel center = new Panel(new GridBagLayout());
        center.setBackground(new Color(10, 25, 47));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(8, 10, 8, 10);

        Label welcome = new Label(
                "WELCOME, COMMANDER!", Label.CENTER);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 20));
        welcome.setForeground(Color.WHITE);

        // Buttons
        createButton = new Button("CREATE GAME");
        joinButton = new Button("JOIN GAME");
        exitButton = new Button("EXIT");

        Font buttonFont = new Font("SansSerif", Font.BOLD, 15);

        createButton.setFont(buttonFont);
        joinButton.setFont(buttonFont);
        exitButton.setFont(buttonFont);

        createButton.setForeground(Color.BLACK);
        joinButton.setForeground(Color.BLACK);
        exitButton.setForeground(Color.BLACK);

        // Initial button size
        Dimension buttonSize = new Dimension(240, 48);

        createButton.setPreferredSize(buttonSize);
        joinButton.setPreferredSize(buttonSize);
        exitButton.setPreferredSize(buttonSize);

        // Event handling
        createButton.addActionListener(this);
        joinButton.addActionListener(this);
        exitButton.addActionListener(this);

        // Adding components
        gbc.gridy = 0;
        center.add(welcome, gbc);

        gbc.gridy = 1;
        center.add(createButton, gbc);

        gbc.gridy = 2;
        center.add(joinButton, gbc);

        gbc.gridy = 3;
        center.add(exitButton, gbc);

        // Footer
        Label footer = new Label(
                "STRATEGIZE. ATTACK. DOMINATE.",
                Label.CENTER);

        footer.setForeground(new Color(90, 190, 230));
        footer.setFont(new Font("SansSerif", Font.BOLD, 12));

        // Adding panels
        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        // Responsive resizing
        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {

                int frameWidth = getWidth();
                int frameHeight = getHeight();

                // Button width changes with window size
                int buttonWidth = Math.min(
                        340,
                        Math.max(220, (int) (frameWidth * 0.40)));

                // Button height changes with window size
                int buttonHeight = Math.min(
                        58,
                        Math.max(45, (int) (frameHeight * 0.085)));

                Dimension newSize = new Dimension(
                        buttonWidth, buttonHeight);

                createButton.setPreferredSize(newSize);
                joinButton.setPreferredSize(newSize);
                exitButton.setPreferredSize(newSize);

                // Responsive logo area
                int logoHeight = Math.min(
                        230,
                        Math.max(150, frameHeight / 3));

                logoCanvas.setPreferredSize(
                        new Dimension(frameWidth, logoHeight));

                header.validate();
                center.validate();
                validate();
                repaint();
            }
        });

        // Window closing
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }

    // Button click handling
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == createButton) {

            setVisible(false);
            new ConnectionScreen(this, true);

        } else if (e.getSource() == joinButton) {

            setVisible(false);
            new ConnectionScreen(this, false);

        } else if (e.getSource() == exitButton) {

            dispose();
        }
    }
}
