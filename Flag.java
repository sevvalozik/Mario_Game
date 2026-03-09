import java.awt.Color;
import java.awt.Graphics;
import java.util.List;

public class Flag extends GameObject {
    public Flag(int x, int y) {
        super(x, y, 40, 80); // Uzun bayrak
    }

    @Override
    public void draw(Graphics g, int cameraX) {
        g.setColor(Color.RED);
        g.fillRect(x - cameraX, y, width, height);  // direk
        g.setColor(Color.WHITE);
        g.fillRect(x - cameraX + width, y, 20, 20);  // bayrak
    }

    @Override
    public void update(List<GameObject> objects) {
        // Pasif nesne, işlem gerekmez
    }
}
