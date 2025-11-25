import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PixelBorderButton extends JButton {

    private Color borderColor = new Color(80, 255, 120);

    public PixelBorderButton(String text) {
        super(text);

        setFont(App.loadFont(16f));
        setForeground(Color.black);
        setBackground(Color.white);
        setFocusPainted(false);

        setHorizontalAlignment(SwingConstants.CENTER);
        setVerticalAlignment(SwingConstants.CENTER);

        setContentAreaFilled(true);
        setOpaque(true);

        setPreferredSize(new Dimension(200, 55)); // ↓ менші кнопки
        setMinimumSize(new Dimension(200, 55));
        setMaximumSize(new Dimension(200, 55));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                borderColor = new Color(120, 255, 160);
                repaint();
            }

            public void mouseExited(MouseEvent e) {
                borderColor = new Color(80, 255, 120);
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // спочатку фон + ТЕКСТ

        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(borderColor);

        int thickness = 5;

        for (int i = 0; i < thickness; i++) {
            g2.drawRect(i, i, getWidth() - i*2 - 1, getHeight() - i*2 - 1);
        }
    }
}
