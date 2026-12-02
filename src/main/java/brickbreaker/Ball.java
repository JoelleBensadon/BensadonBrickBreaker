package brickbreaker;

import java.awt.Rectangle;

public class Ball {

    double x = 390;
    double y = 400;
    double dx = 3;
    double dy = -3;
    int size = 16;

    public void move() {
        x += dx;
        y += dy;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }
}