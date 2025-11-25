import javax.swing.*;
import java.awt.*;

public class MainMenuPanel extends JPanel {

    private final Image bg;

    public MainMenuPanel(CardLayout layout, JPanel root) {

        bg = new ImageIcon(getClass().getResource("background.jpg")).getImage();

        setLayout(new GridBagLayout());
        setOpaque(true);

        PixelBorderButton start = new PixelBorderButton("Start Game");
        PixelBorderButton how   = new PixelBorderButton("How to Play");

        start.setFont(App.loadFont(12f));
        how.setFont(App.loadFont(11f));

        styleButton(start);
        styleButton(how);

        start.addActionListener(e -> {
            layout.show(root, "game");

            for (Component c : root.getComponents()) {
                if (c instanceof SpaceInvaders si) {
                    si.resetGame();
                    si.requestFocusInWindow();
                }
            }
        });

        how.addActionListener(e -> layout.show(root, "how"));

        JPanel buttons = new JPanel(new GridLayout(2, 1, 20, 20));
        buttons.setOpaque(false);
        buttons.add(start);
        buttons.add(how);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.insets = new Insets(0, 0, 100, 0);

        add(buttons, gbc);
    }

    private void styleButton(JButton b) {
        b.setOpaque(true);
        b.setBackground(Color.white);
        b.setForeground(Color.black);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 35, 12, 35));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
    }
}
