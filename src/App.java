import javax.swing.*;
import java.awt.*;

public class App {
    static Font pixelFont;

    public static Font loadFont(float size) {
        if (pixelFont == null) {
            try {
                pixelFont = Font.createFont(
                        Font.TRUETYPE_FONT,
                        App.class.getResourceAsStream("PressStart2P-Regular.ttf")
                );
            } catch (Exception e) {
                e.printStackTrace();
                return new Font("Arial", Font.PLAIN, (int)size);
            }
        }
        return pixelFont.deriveFont(size);
    }

    public static void main(String[] args) throws Exception {

        JFrame frame = new JFrame("Space Invaders");
        CardLayout layout = new CardLayout();
        JPanel root = new JPanel(layout);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        SpaceInvaders game = new SpaceInvaders(layout, root);
        MainMenuPanel menu = new MainMenuPanel(layout, root);
        HowToPlayPanel how = new HowToPlayPanel(layout, root);

        root.add(menu, "menu");
        root.add(how, "how");
        root.add(game, "game");

        frame.add(root);
        frame.pack();
        frame.setVisible(true);

        layout.show(root, "menu");
    }
}