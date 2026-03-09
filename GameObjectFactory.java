public class GameObjectFactory {
    public static GameObject createPlayer(int x, int y) {
        return new Player(x, y);
    }

    public static GameObject createEnemy(int x, int y) {
        return new Enemy(x, y);
    }

    public static GameObject createBlock(int x, int y) {
        return new Block(x, y);
    }

    public static GameObject createObstacle(int x, int y) {
        return new Obstacle(x, y);
    }
    public static GameObject createFlag(int x, int y) {
        return new Flag(x, y);  // Bayrak objesini oluştur
    }
}