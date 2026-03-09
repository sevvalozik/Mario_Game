import java.awt.*;
import java.util.List;

public class Enemy extends GameObject {
    private int direction = 1;

    public Enemy(int x, int y) {
        super(x, y, 30, 30);
    }

    @Override
    public void update(List<GameObject> objects) {
        x += direction;
        if (x < 100 || x > 1400) direction *= -1;
    }

    @Override
    public void draw(Graphics g, int cameraX) {
        // Düşmanın vücudunu çiz
        g.setColor(new Color(139, 69, 19)); // Kahverengi
        g.fillOval(x - cameraX, y, width, height); // Vücut

        // Düşmanın gözlerini çiz
        g.setColor(Color.WHITE);
        g.fillOval(x - cameraX + 10, y + 10, 8, 8); // Sol göz
        g.fillOval(x - cameraX + 22, y + 10, 8, 8); // Sağ göz

        // Düşmanın ağız kısmını çiz
        g.setColor(Color.BLACK);
        g.drawArc(x - cameraX + 10, y + 20, 20, 10, 0, -180); // Ağız

        // Düşmanın bıyığını çiz
        g.setColor(Color.BLACK);
        g.drawLine(x - cameraX + 5, y + 18, x - cameraX, y + 16); // Sol bıyık
        g.drawLine(x - cameraX + 5, y + 18, x - cameraX + 10, y + 16); // Sağ bıyık
    }
}