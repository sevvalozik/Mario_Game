import java.awt.*;
import java.util.List;

public class Player extends GameObject implements Movable {
    private boolean jumping = false;
    private boolean falling = true;
    private int yVelocity = 0;
    private final int gravity = 1;
    private final int moveSpeed = 2;
    private boolean running = false;

    public Player(int x, int y) {
        super(x, y, 30, 40);
    }

    @Override
    public void update(List<GameObject> objects) {
        boolean onGround = false;

        y += yVelocity;

        for (GameObject obj : objects) {
            Rectangle playerBounds = getBounds();
            Rectangle objBounds = obj.getBounds();

            if (obj instanceof Block block && !block.isBroken()) {
                if (playerBounds.intersects(objBounds)) {
                    if (yVelocity > 0 && getY() + height <= obj.getY() + yVelocity) {
                        y = obj.getY() - height;
                        yVelocity = 0;
                        falling = false;
                        jumping = false;
                        onGround = true;
                    } else if (yVelocity < 0 && getY() >= obj.getY() + obj.getHeight() - yVelocity) {
                        y = obj.getY() + obj.getHeight();
                        yVelocity = 0;
                    }
                }
            }

            // 🧱 ENGEL (Obstacle) için aynı mantık
            if (obj instanceof Obstacle) {
                if (playerBounds.intersects(objBounds)) {
                    if (yVelocity > 0 && getY() + height <= obj.getY() + yVelocity) {
                        y = obj.getY() - height;
                        yVelocity = 0;
                        falling = false;
                        jumping = false;
                        onGround = true;
                    } else if (yVelocity < 0 && getY() >= obj.getY() + obj.getHeight() - yVelocity) {
                        y = obj.getY() + obj.getHeight();
                        yVelocity = 0;
                    }
                }
            }
        }

        if (!onGround) {
            falling = true;
        }

        if (falling) {
            yVelocity += gravity;
            if (yVelocity > 10) yVelocity = 10;
        }
    }



    @Override
    public void draw(Graphics g, int cameraX) {
        int drawX = x - cameraX;

        // Şapka (Kırmızı)
        g.setColor(Color.RED);
        g.fillRect(drawX + 5, y, 20, 10);

        // Yüz (Ten rengi)
        g.setColor(new Color(255, 220, 180));
        g.fillRect(drawX + 5, y + 10, 20, 15);

        // Gözler (Siyah noktalar)
        g.setColor(Color.BLACK);
        g.fillRect(drawX + 8, y + 12, 3, 3);  // Sol göz
        g.fillRect(drawX + 19, y + 12, 3, 3); // Sağ göz

        // Bıyık (Ortada)
        g.fillRect(drawX + 8, y + 18, 14, 2);

        // Tulum (Mavi)
        g.setColor(Color.BLUE);
        g.fillRect(drawX, y + 25, width, height - 25);

        // Ayaklar (Kahverengi)
        g.setColor(new Color(139, 69, 19));
        g.fillRect(drawX, y + height - 5, width, 5);
    }

    @Override
    public void move(int dx, int dy) {
        int speed = running ? moveSpeed * 2 : moveSpeed;
        int nextX = x + dx * speed;

        // Geçici olarak yeni konuma taşı, çarpışma kontrolü yap
        Rectangle nextBounds = new Rectangle(nextX, y, width, height);

        boolean blocked = false;

        for (GameObject obj : Game.objects) { // Game class'ındaki objeleri erişiyoruz
            if ((obj instanceof Block block && !block.isBroken()) || obj instanceof Obstacle) {
                if (nextBounds.intersects(obj.getBounds())) {
                    blocked = true;
                    break;
                }
            }
        }

        if (!blocked) {
            x = nextX;
        }
    }


    public void jump() {
        if (!jumping && !falling) {
            jumping = true;
            falling = true;
            yVelocity = -15;
        }
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public int getYVelocity() {
        return yVelocity;
    }

    public void setYVelocity(int yVelocity) {
        this.yVelocity = yVelocity;
    }

    public void setFalling(boolean falling) {
        this.falling = falling;
    }

    public boolean isJumping() {
        return jumping;
    }

    public boolean isFalling() {
        return falling;
    }
}
