import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import com.mariogame.db.DBConfig;
import com.mariogame.db.ScoreManager;

public class Game extends JPanel implements KeyListener, Runnable {
    private static final long serialVersionUID = 1L;

    private Player player;
    public static ArrayList<GameObject> objects;
    private ScoreManager scoreManager;
    private String playerName;
    private boolean scoreSaved = false;
    private int cameraX = 0;
    private boolean movingLeft = false;
    private boolean movingRight = false;
    private Thread gameThread;

    public Game() {
        setFocusable(true);
        setPreferredSize(new Dimension(800, 600));
        addKeyListener(this);

        DBConfig.createTableIfNotExists(); // SQL tablosunu başta oluştur

        playerName = JOptionPane.showInputDialog("Oyuncu adını girin:");
        if (playerName == null || playerName.isBlank()) {
            playerName = "Player1";
        }

        scoreManager = new ScoreManager();
        objects = new ArrayList<>();
        player = (Player) GameObjectFactory.createPlayer(100, 500);
        objects.add(player);

        // Zemin blokları
        for (int i = 0; i < 40; i++) {
            objects.add(GameObjectFactory.createBlock(i * 50, 550));
        }

        // Kırılabilir bloklar
        objects.add(GameObjectFactory.createBlock(600, 450));
        objects.add(GameObjectFactory.createBlock(650, 450));
        objects.add(GameObjectFactory.createBlock(700, 450));
        objects.add(GameObjectFactory.createBlock(900, 400));
        objects.add(GameObjectFactory.createBlock(950, 400));
        objects.add(GameObjectFactory.createBlock(1000, 400));
        objects.add(GameObjectFactory.createBlock(1100, 350));
        objects.add(GameObjectFactory.createBlock(1150, 350));
        objects.add(GameObjectFactory.createBlock(1200, 350));
        objects.add(GameObjectFactory.createBlock(800, 480));
        objects.add(GameObjectFactory.createBlock(850, 430));
        objects.add(GameObjectFactory.createBlock(900, 380));

        // Düşmanlar
        objects.add(GameObjectFactory.createEnemy(750, 520));
        objects.add(GameObjectFactory.createEnemy(1050, 520));
        objects.add(GameObjectFactory.createEnemy(1300, 520));
        objects.add(GameObjectFactory.createEnemy(1450, 520));

        // Engeller
        objects.add(GameObjectFactory.createObstacle(950, 510));
        objects.add(GameObjectFactory.createObstacle(1350, 510));

        // Bayrak ve son bloklar
        objects.add(GameObjectFactory.createFlag(1850, 470));
        for (int i = 36; i < 40; i++) {
            objects.add(GameObjectFactory.createBlock(i * 50, 550));
        }

        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(135, 206, 250));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(124, 252, 0));
        g.fillRect(0, 550, getWidth(), 50);

        for (GameObject obj : objects) {
            obj.draw(g, cameraX);
        }

        g.setColor(Color.BLACK);
        g.drawString("Score: " + scoreManager.getScore(), 10, 20);
        g.drawString("Lives: " + scoreManager.getLives(), 10, 40);

        if (scoreManager.isGameOver()) {
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.setColor(Color.RED);
            g.drawString("GAME OVER", 300, 300);
        } else if (scoreManager.isGameWon()) {
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.setColor(Color.GREEN.darker());
            g.drawString("YOU WIN!", 320, 300);
        }
    }

    @Override
    public void run() {
        while (true) {
            if (!scoreManager.isGameOver() && !scoreManager.isGameWon()) {
                for (GameObject obj : objects) {
                    obj.update(objects);
                }
                if (movingLeft) player.move(-1, 0);
                if (movingRight) player.move(1, 0);
                cameraX = player.getX() - 200;
                checkCollisions();
            }

            if ((scoreManager.isGameOver() || scoreManager.isGameWon()) && !scoreSaved) {
                DBConfig.insertScore(playerName, scoreManager.getScore()); // skoru veritabanına yaz
                scoreSaved = true;
            }

            repaint();
            try { Thread.sleep(16); } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    private void checkCollisions() {
        ArrayList<GameObject> toRemove = new ArrayList<>();

        for (GameObject obj : objects) {
            if (obj != player && player.getBounds().intersects(obj.getBounds())) {
                if (obj instanceof Flag) {
                    scoreManager.setGameWon(true);
                }
                if (obj instanceof Enemy enemy) {
                    if (player.getYVelocity() > 0 && player.getY() + player.getHeight() <= enemy.getY() + 10) {
                        toRemove.add(enemy);
                        scoreManager.increaseScore(20);
                        player.setYVelocity(-10);
                    } else {
                        scoreManager.decreaseLife();
                        if (scoreManager.getLives() <= 0) {
                            scoreManager.setGameOver(true);
                        }
                    }
                }
                if (obj instanceof Block block && !block.isBroken()) {
                    if (player.getYVelocity() < 0 && player.getY() > block.getY()) {
                        block.breakBlock();
                        scoreManager.increaseScore(10);
                    }
                }
            }
        }
        objects.removeAll(toRemove);
    }

    @Override public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (!scoreManager.isGameOver() && !scoreManager.isGameWon()) {
            if (key == KeyEvent.VK_LEFT) { movingLeft = true; player.setRunning(true); }
            if (key == KeyEvent.VK_RIGHT) { movingRight = true; player.setRunning(true); }
            if (key == KeyEvent.VK_UP) { player.jump(); }
        }
    }
    @Override public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) movingLeft = false;
        if (key == KeyEvent.VK_RIGHT) movingRight = false;
        if (!movingLeft && !movingRight) player.setRunning(false);
    }
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Super Mario - Final Version");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new Game());
        frame.pack();
        frame.setVisible(true);
    }
}