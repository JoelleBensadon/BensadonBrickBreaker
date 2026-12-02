package brickbreaker;

import java.awt.Rectangle;

public class Paddle {

    int x = 340;
    int y = 550;
    int width = 120;
    int height = 15;
    int speed = 7;

    public void moveLeft() {
        x = Math.max(0, x - speed);
    }

    public void moveRight() {
        x = Math.min(800 - width, x + speed);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}