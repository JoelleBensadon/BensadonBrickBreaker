package brickbreaker;

import java.awt.Rectangle;

public class Brick {

    int x;
    int y;
    int width;
    int height;
    boolean destroyed;

    public Brick(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}