import java.awt.*;
import java.util.List;

public class Obstacle extends GameObject {
    public Obstacle(int x, int y) {
        super(x, y, 40, 40);
    }

    @Override
    public void update(List<GameObject> objects) {}

    @Override
    public void draw(Graphics g, int cameraX) {
        g.setColor(Color.GRAY);
        g.fillRect(x - cameraX, y, width, height);
    }
}