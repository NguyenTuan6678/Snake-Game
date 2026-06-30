package game.core;

import java.awt.*;
import java.util.List;
import java.util.Random;

public class Apple {
    public enum AppleType {
        STANDARD, GOLDEN, POISON
    }

    private Point position;
    private final int screenWidth;
    private final int screenHeight;
    private final int unitSize;
    
    private AppleType type = AppleType.STANDARD;
    private int goldenTimer = 0; // remaining seconds for golden apple

    public Apple(int screenWidth, int screenHeight, int unitSize) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.unitSize = unitSize;
        spawn(null);
    }

    public void spawn(List<Point> occupiedPoints, int xMin, int xMax, int yMin, int yMax) {
        Random random = new Random();
        int x, y;
        boolean onSnake;
        int attempts = 0;
        
        int cols = (xMax - xMin) / unitSize;
        int rows = (yMax - yMin) / unitSize;
        
        if (cols <= 0) cols = 1;
        if (rows <= 0) rows = 1;

        do {
            x = random.nextInt(cols) * unitSize + xMin;
            y = random.nextInt(rows) * unitSize + yMin;
            onSnake = false;
            
            if (occupiedPoints != null) {
                for (Point p : occupiedPoints) {
                    if (p.x == x && p.y == y) {
                        onSnake = true;
                        break;
                    }
                }
            }
            attempts++;
        } while (onSnake && attempts < 200);
        
        position = new Point(x, y);

        // Randomize type: 75% standard, 15% golden, 10% poison
        double rand = random.nextDouble();
        if (rand < 0.75) {
            type = AppleType.STANDARD;
            goldenTimer = 0;
        } else if (rand < 0.90) {
            type = AppleType.GOLDEN;
            goldenTimer = 5; // survives for 5 seconds
        } else {
            type = AppleType.POISON;
            goldenTimer = 0;
        }
    }

    public void spawn(List<Point> occupiedPoints) {
        spawn(occupiedPoints, 0, screenWidth, 50, screenHeight);
    }

    public void spawn() {
        spawn(null);
    }

    public Point getPosition() {
        return position;
    }

    public AppleType getType() {
        return type;
    }

    public void setType(AppleType type) {
        this.type = type;
    }

    public int getGoldenTimer() {
        return goldenTimer;
    }

    public void decrementGoldenTimer() {
        if (goldenTimer > 0) {
            goldenTimer--;
        }
    }
}
