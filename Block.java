import java.awt.*;
import java.util.List;

public class Block extends GameObject {
    private boolean broken = false;

    public Block(int x, int y) {
        super(x, y, 50, 50);
    }

    public void breakBlock() {
        broken = true;
    }

    public boolean isBroken() {
        return broken;
    }

    @Override
    public void draw(Graphics g, int cameraX) {
        if (!broken) {
            g.setColor(Color.ORANGE);
            g.fillRect(x - cameraX, y, width, height);
        }
    }

	@Override
	public void update(List<GameObject> objects) {
		// TODO Auto-generated method stub
		
	}
}
