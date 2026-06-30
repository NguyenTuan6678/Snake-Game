package game.core;

import java.awt.*;
import java.util.ArrayList;

public class Snake {
    private ArrayList<Point> body = new ArrayList<>();
    private char direction = 'R'; 
    private final int unitSize;
    private boolean directionChangedThisTick = false;
    private Color color;

    public Snake(int startLength, int unitSize, Point startPoint, char startDirection, Color color) {
        this.unitSize = unitSize;
        this.direction = startDirection;
        this.color = color;
        
        // Spawn the snake body backwards from the head direction
        int dx = 0, dy = 0;
        switch (startDirection) {
            case 'U' -> dy = unitSize;
            case 'D' -> dy = -unitSize;
            case 'L' -> dx = unitSize;
            case 'R' -> dx = -unitSize;
        }
        
        for (int i = 0; i < startLength; i++) {
            body.add(new Point(startPoint.x + i * dx, startPoint.y + i * dy));
        }
    }

    public Snake(int startLength, int unitSize) {
        this(startLength, unitSize, new Point(100, 100), 'R', Color.GREEN);
    }

    public void move() {
        for (int i = body.size() - 1; i > 0; i--) {
            body.set(i, new Point(body.get(i - 1)));
        }
        Point head = new Point(body.get(0));
        switch (direction) {
            case 'U' -> head.translate(0, -unitSize);
            case 'D' -> head.translate(0, unitSize);
            case 'L' -> head.translate(-unitSize, 0);
            case 'R' -> head.translate(unitSize, 0);
        }
        body.set(0, head);
        directionChangedThisTick = false; // Reset lock after movement
    }

    public void grow() {
        body.add(new Point(body.get(body.size() - 1)));
    }

    public void shrink(int amount) {
        for (int i = 0; i < amount && body.size() > 3; i++) {
            body.remove(body.size() - 1);
        }
    }

    public boolean checkCollision() {
        Point head = body.get(0);
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }

    public boolean checkCollisionWith(Snake other) {
        Point head = this.getHead();
        for (Point part : other.getBody()) {
            if (head.equals(part)) {
                return true;
            }
        }
        return false;
    }

    public void setDirection(char newDirection) {
        if (directionChangedThisTick) {
            return;
        }
        // Prevent reversing direction
        if ((direction == 'L' && newDirection != 'R') ||
            (direction == 'R' && newDirection != 'L') ||
            (direction == 'U' && newDirection != 'D') ||
            (direction == 'D' && newDirection != 'U')) {
            direction = newDirection;
            directionChangedThisTick = true;
        }
    }

    public ArrayList<Point> getBody() {
        return body;
    }

    public Point getHead() {
        return body.get(0);
    }

    public Color getColor() {
        return color;
    }

    public char getDirection() {
        return direction;
    }
}
