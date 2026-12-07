package brickbreaker;

import java.awt.Rectangle;
import java.util.Random;

public class Ball {

    double x;
    double y;
    double dx;
    double dy;

    int size = 16;

    public Ball() {
        this(new Random());
    }

    public Ball(Random random) {

        x = 50 + random.nextDouble() * 684;
        y = 300 + random.nextDouble() * 100;

        double speed = 4.25;

        double angle = Math.toRadians(
                -60 + random.nextDouble() * 120
        );

        dx = speed * Math.sin(angle);
        dy = -speed * Math.cos(angle);
    }

    public void move() {
        x += dx;
        y += dy;
    }

    public Rectangle getBounds() {
        return new Rectangle(
                (int) x,
                (int) y,
                size,
                size
        );
    }
}