import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class HowToPlayPanel extends JPanel {

    public HowToPlayPanel(CardLayout layout, JPanel root) {

        setLayout(new BorderLayout());
        setBackground(new Color(25, 25, 60));

        JLabel title = new JLabel("How to Play", SwingConstants.CENTER);
        title.setFont(App.loadFont(20f));
        title.setForeground(Color.white);
        title.setBorder(new EmptyBorder(100, 0, 10, 0));

        JTextArea text = new JTextArea(
                "Управління:\n" +
                        "← →  — рух ліворуч / праворуч\n" +
                        "Пробіл — постріл\n\n" +
                        "Завдання:\n" +
                        "Знищіть усіх прибульців,\n" +
                        "щоб перейти на наступний\nрівень.\n\n" +
                        "Якщо прибульці дістануться\n" +
                        "корабля — гра закінчена."
        );
        text.setEditable(false);
        text.setOpaque(false);
        text.setForeground(Color.white);
        text.setFont(App.loadFont(16f));

        JPanel textBox = new JPanel(new BorderLayout());
        textBox.setOpaque(false);
        textBox.setBorder(new CompoundBorder(
                new LineBorder(new Color(255, 255, 255, 180), 2, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        textBox.add(text, BorderLayout.CENTER);

        JPanel centerHolder = new JPanel(new GridBagLayout());
        centerHolder.setOpaque(false);
        centerHolder.add(textBox);

        JButton back = new JButton("Back");
        back.setFont(App.loadFont(18f));
        back.setFocusPainted(false);
        back.setBackground(Color.white);
        back.setForeground(Color.black);

        back.setPreferredSize(new Dimension(512, 55));

        back.addActionListener(e -> layout.show(root, "menu"));

        add(title, BorderLayout.NORTH);
        add(centerHolder, BorderLayout.CENTER);
        add(back, BorderLayout.SOUTH);
    }
}
