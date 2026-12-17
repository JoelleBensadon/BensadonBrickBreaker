package brickbreaker;

import java.awt.Rectangle;
import java.util.Random;

public class Paddle {

    int x;
    int y = 550;
    int width = 120;
    int height = 15;
    int speed = 7;

    public Paddle() {
        Random random = new Random();
        x = random.nextInt(800 - width + 1);
    }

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