package game.core;

import java.awt.*;
import java.util.*;
import java.util.List;

public class SnakeBot {
    public static char determineNextMove(Snake bot, Snake player, Point applePosition, int screenWidth, int screenHeight, int unitSize, int xMin, int xMax, Collection<Point> extraObstacles) {
        Point head = bot.getHead();
        
        // Build set of occupied points (obstacles)
        Set<Point> obstacles = new HashSet<>();
        obstacles.addAll(player.getBody());
        obstacles.addAll(bot.getBody());
        if (extraObstacles != null) {
            obstacles.addAll(extraObstacles);
        }
        
        // BFS to find the shortest path to apple
        Queue<Node> queue = new LinkedList<>();
        Set<Point> visited = new HashSet<>();
        
        Node startNode = new Node(head, null, ' ');
        queue.add(startNode);
        visited.add(head);
        
        Node targetNode = null;
        char[] dirs = {'U', 'D', 'L', 'R'};
        
        while (!queue.isEmpty()) {
            Node curr = queue.poll();
            
            if (curr.point.equals(applePosition)) {
                targetNode = curr;
                break;
            }
            
            // Check neighbors
            for (char dir : dirs) {
                Point nextPt = getNextPoint(curr.point, dir, unitSize);
                
                // Check bounds — next cell must not touch any wall
                if (nextPt.x >= xMin + unitSize && nextPt.x + unitSize < xMax
                        && nextPt.y >= 50 && nextPt.y + unitSize < screenHeight) {
                    if (!obstacles.contains(nextPt) && !visited.contains(nextPt)) {
                        visited.add(nextPt);
                        queue.add(new Node(nextPt, curr, dir));
                    }
                }
            }
        }
        
        // If path found, backtrack to find the first move
        if (targetNode != null) {
            Node step = targetNode;
            while (step.parent != null && step.parent.parent != null) {
                step = step.parent;
            }
            return step.moveDirection;
        }
        
        // Fallback: Pick any safe neighbor to survive as long as possible (within boundaries)
        for (char dir : dirs) {
            Point nextPt = getNextPoint(head, dir, unitSize);
            if (nextPt.x >= xMin + unitSize && nextPt.x + unitSize < xMax
                    && nextPt.y >= 50 && nextPt.y + unitSize < screenHeight) {
                if (!obstacles.contains(nextPt)) {
                    // Make sure we don't reverse direction instantly
                    char currentDir = bot.getDirection();
                    if ((currentDir == 'L' && dir == 'R') ||
                        (currentDir == 'R' && dir == 'L') ||
                        (currentDir == 'U' && dir == 'D') ||
                        (currentDir == 'D' && dir == 'U')) {
                        continue;
                    }
                    return dir;
                }
            }
        }
        
        // If trapped, return current direction (death is unavoidable)
        return bot.getDirection();
    }
    
    private static Point getNextPoint(Point p, char dir, int unitSize) {
        Point next = new Point(p);
        switch (dir) {
            case 'U' -> next.translate(0, -unitSize);
            case 'D' -> next.translate(0, unitSize);
            case 'L' -> next.translate(-unitSize, 0);
            case 'R' -> next.translate(unitSize, 0);
        }
        return next;
    }
    
    private static class Node {
        Point point;
        Node parent;
        char moveDirection;
        
        Node(Point point, Node parent, char moveDirection) {
            this.point = point;
            this.parent = parent;
            this.moveDirection = moveDirection;
        }
    }
}
