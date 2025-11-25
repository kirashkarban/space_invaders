import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import java.io.*;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener {

    CardLayout layout;
    JPanel root;
    PixelBorderButton menuButton;
    PixelBorderButton pauseButton;
    boolean paused = false;

    class Block {
        int x, y, width, height;
        Image img;
        boolean alive = true;
        boolean used = false;
        long lastShotTime = 0;

        Block(int x, int y, int w, int h, Image img){
            this.x = x;
            this.y = y;
            this.width = w;
            this.height = h;
            this.img = img;
        }
    }

    int tileSize = 32;
    int rows = 16;
    int columns = 16;
    int boardWidth = tileSize * columns;
    int boardHeight = tileSize * rows;

    Image shipImg;
    Image bg;
    ArrayList<Image> alienImgArray;

    int shipWidth = tileSize * 2;
    int shipHeight = tileSize;
    int shipX = tileSize * columns / 2 - tileSize;
    int shipY = boardHeight - tileSize * 2;
    int shipVelocityX = tileSize;
    Block ship;

    ArrayList<Block> alienArray;
    int alienWidth = tileSize * 2;
    int alienHeight = tileSize;
    int alienX = tileSize;
    int alienY = tileSize;

    int alienRows = 2;
    int alienColumns = 3;
    int alienCount = 0;
    int alienVelocityX = 1;

    ArrayList<Block> bulletArray;
    int bulletWidth = tileSize / 8;
    int bulletHeight = tileSize / 2;
    int bulletVelocityY = -10;

    ArrayList<Block> alienBullets = new ArrayList<>();
    int alienBulletVelocityY = 5;
    int alienShootCooldown = 4000;
    Random random = new Random();

    Timer gameLoop;
    int score = 0;
    boolean gameOver = false;
    int level = 1;
    int highScore = loadHighScore();
    int lives = 10;

    boolean doubleShot = false;
    int nextUpgradeScore = 20000;
    long doubleShotEndTime = 0;
    long levelTextTime = 0;

    SpaceInvaders(CardLayout layout, JPanel root) {
        this();
        this.layout = layout;
        this.root = root;

        menuButton = new PixelBorderButton("Menu");
        menuButton.setFont(App.loadFont(12f));
        menuButton.setBounds(boardWidth / 2 - 100, boardHeight / 2 + 25, 200, 50);
        menuButton.setFocusPainted(false);
        menuButton.setVisible(false);
        menuButton.addActionListener(e -> layout.show(root, "menu"));
        add(menuButton);

        pauseButton = new PixelBorderButton("Pause");
        pauseButton.setFont(App.loadFont(14f));
        pauseButton.setBounds(boardWidth - 120, 10, 100, 40);
        pauseButton.addActionListener(e -> togglePause());
        add(pauseButton);
    }

    SpaceInvaders() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        addKeyListener(this);

        shipImg = new ImageIcon(getClass().getResource("ship.png")).getImage();
        bg = new ImageIcon(getClass().getResource("Pixel Starry Space.jpeg")).getImage();

        alienImgArray = new ArrayList<>();
        alienImgArray.add(new ImageIcon(getClass().getResource("alien_green.png")).getImage());
        alienImgArray.add(new ImageIcon(getClass().getResource("alien_orange.png")).getImage());
        alienImgArray.add(new ImageIcon(getClass().getResource("alien_pink.png")).getImage());
        alienImgArray.add(new ImageIcon(getClass().getResource("alien_purple.png")).getImage());

        ship = new Block(shipX, shipY, shipWidth, shipHeight, shipImg);
        alienArray = new ArrayList<>();
        bulletArray = new ArrayList<>();

        setLayout(null);

        gameLoop = new Timer(1000 / 60, this);
        createAliens();
        gameLoop.start();

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(bg, 0, 0, boardWidth, boardHeight, null);

        g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);

        for (Block alien : alienArray)
            if (alien.alive)
                g.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);

        g.setColor(Color.yellow);
        for (Block b : bulletArray)
            if (!b.used)
                g.drawRect(b.x, b.y, b.width, b.height);

        g.setColor(Color.red);
        for (Block b : alienBullets)
            if (!b.used)
                g.fillRect(b.x, b.y, b.width, b.height);

        g.setColor(Color.white);
        g.setFont(App.loadFont(18f));

        if (gameOver) {
            Graphics2D g2 = (Graphics2D) g;
            int boxX = 20;
            int boxY = 150;
            int boxW = boardWidth - 40;
            int boxH = 120;

            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRoundRect(boxX, boxY, boxW, boxH, 20, 20);

            g2.setColor(new Color(255, 255, 255, 180));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(boxX, boxY, boxW, boxH, 20, 20);

            g2.setColor(Color.white);
            g2.setFont(App.loadFont(14f));
            g2.drawString("Game Over! Ваш рахунок: " + score, boxX + 30, boxY + 50);
            g2.drawString("Ваш найкращий рахунок: " + highScore, boxX + 30, boxY + 90);
        } else {
            g.drawString(String.valueOf(score), 10, 30);
        }

        g.drawString("Lives: " + lives, 10, 60);

        if (System.currentTimeMillis() - levelTextTime < 2000) {
            String s = "LEVEL " + level;
            g.setFont(App.loadFont(28f));

            float alpha = 1f - (System.currentTimeMillis() - levelTextTime) / 2000f;
            alpha = Math.max(0, Math.min(1, alpha));

            Graphics2D g2 = (Graphics2D) g;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            int textWidth = g.getFontMetrics().stringWidth(s);
            g2.setColor(Color.white);
            g2.drawString(s, (boardWidth - textWidth) / 2, 80);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
    }

    public void move() {
        for (Block alien : alienArray) {
            if (!alien.alive) continue;

            alien.x += alienVelocityX;

            if (alien.x + alien.width >= boardWidth || alien.x <= 0) {
                alienVelocityX *= -1;
                alien.x += alienVelocityX * 2;

                for (Block a : alienArray)
                    a.y += alienHeight;
            }

            long now = System.currentTimeMillis();
            if (now - alien.lastShotTime > alienShootCooldown) {
                if (random.nextInt(2300) == 0) {
                    alienBullets.add(new Block(
                            alien.x + alien.width / 2,
                            alien.y + alien.height,
                            bulletWidth,
                            bulletHeight,
                            null
                    ));
                    alien.lastShotTime = now;
                }
            }

            if (alien.y + alien.height >= ship.y) {
                lives--;
                if (lives <= 0) {
                    gameOver = true;
                    return;
                }
            }
        }

        for (Block bullet : bulletArray) {
            bullet.y += bulletVelocityY;

            for (Block alien : alienArray) {
                if (!bullet.used && alien.alive && detectCollision(bullet, alien)) {
                    bullet.used = true;
                    alien.alive = false;
                    alienCount--;
                    score += 100;
                }
            }
        }
        bulletArray.removeIf(b -> b.used || b.y < 0);

        for (Block b : alienBullets) {
            b.y += alienBulletVelocityY;

            if (!b.used && detectCollision(b, ship)) {
                b.used = true;
                lives--;
                if (lives <= 0) {
                    gameOver = true;
                    return;
                }
            }
        }
        alienBullets.removeIf(b -> b.used || b.y > boardHeight);

        if (alienCount == 0)
            nextLevel();

        if (score >= nextUpgradeScore) {
            doubleShot = true;
            doubleShotEndTime = System.currentTimeMillis() + 10000;
            nextUpgradeScore += 20000;
        }
    }

    public void createAliens() {
        Random rand = new Random();
        for (int r = 0; r < alienRows; r++)
            for (int c = 0; c < alienColumns; c++) {
                int i = rand.nextInt(alienImgArray.size());
                alienArray.add(new Block(
                        alienX + c * alienWidth,
                        alienY + r * alienHeight,
                        alienWidth,
                        alienHeight,
                        alienImgArray.get(i)
                ));
            }
        alienCount = alienArray.size();
    }

    public void togglePause() {
        if (paused) {
            paused = false;
            pauseButton.setText("Pause");
            gameLoop.start();
            requestFocusInWindow();
        } else {
            paused = true;
            pauseButton.setText("Resume");
            gameLoop.stop();
        }
    }

    public boolean detectCollision(Block a, Block b) {
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    private void nextLevel() {
        level++;
        score += alienColumns * alienRows * 100;

        alienColumns = Math.min(alienColumns + 1, columns / 2 - 2);
        alienRows   = Math.min(alienRows + 1, rows - 6);

        alienArray.clear();
        bulletArray.clear();
        alienBullets.clear();
        alienVelocityX = 1;

        createAliens();
        levelTextTime = System.currentTimeMillis();
    }

    public void resetGame() {
        ship.x = shipX;

        alienArray.clear();
        bulletArray.clear();
        alienBullets.clear();

        score = 0;
        level = 1;
        lives = 3;

        alienVelocityX = 1;
        alienColumns = 3;
        alienRows = 2;

        doubleShot = false;
        nextUpgradeScore = 20000;
        gameOver = false;

        menuButton.setVisible(false);
        createAliens();
        gameLoop.start();

        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    private int loadHighScore() {
        File file = new File("highscore.dat");
        if (!file.exists()) return 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            return Integer.parseInt(br.readLine().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void saveHighScore(int score) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("highscore.dat"))) {
            pw.println(score);
        } catch (Exception e) {}
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (doubleShot && System.currentTimeMillis() > doubleShotEndTime)
            doubleShot = false;

        if (paused) {
            repaint();
            return;
        }

        if (!gameOver)
            move();

        repaint();

        if (gameOver) {
            alienArray.clear();
            bulletArray.clear();
            alienBullets.clear();

            if (score > highScore) {
                highScore = score;
                saveHighScore(highScore);
            }
            gameLoop.stop();
            menuButton.setVisible(true);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver || paused) return;

        if (e.getKeyCode() == KeyEvent.VK_LEFT && ship.x - shipVelocityX >= 0)
            ship.x -= shipVelocityX;

        else if (e.getKeyCode() == KeyEvent.VK_RIGHT && ship.x + ship.width + shipVelocityX <= boardWidth)
            ship.x += shipVelocityX;

        else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (doubleShot) {
                bulletArray.add(new Block(ship.x + 8, ship.y, bulletWidth, bulletHeight, null));
                bulletArray.add(new Block(ship.x + shipWidth - 12, ship.y, bulletWidth, bulletHeight, null));
            } else {
                bulletArray.add(new Block(
                        ship.x + shipWidth * 15 / 32,
                        ship.y,
                        bulletWidth,
                        bulletHeight,
                        null
                ));
            }
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyPressed(KeyEvent e) {}
}