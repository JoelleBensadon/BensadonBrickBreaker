package brickbreaker;

import org.neuroph.nnet.MultiLayerPerceptron;
import org.neuroph.util.TransferFunctionType;

import java.util.Random;

class AIPlayer {

    MultiLayerPerceptron network;

    Random random = new Random();

    double fitness;
    double averageBricks;
    double averagePaddleHits;
    double averageEmptyHits;
    double averageWinningSteps;

    int wins;
    int misses;
    int emptyHitLosses;
    int timeouts;

    public AIPlayer() {

        network = new MultiLayerPerceptron(
                TransferFunctionType.TANH,
                8, 16, 8, 3
        );
    }

    public Brick findClosestBrick(Game game) {

        Brick closestBrick = null;

        double shortestDistance = Double.MAX_VALUE;

        double ballX = game.ball.x + game.ball.size / 2.0;
        double ballY = game.ball.y + game.ball.size / 2.0;

        for (Brick brick : game.bricks) {

            if (!brick.destroyed) {

                double brickX = brick.x + brick.width / 2.0;
                double brickY = brick.y + brick.height / 2.0;

                double distance = Math.hypot(
                        brickX - ballX,
                        brickY - ballY
                );

                if (distance < shortestDistance) {

                    shortestDistance = distance;
                    closestBrick = brick;
                }
            }
        }

        return closestBrick;
    }

    public void play(Game game) {

        Brick target = findClosestBrick(game);

        double targetX = 0;
        double targetY = 0;

        if (target != null) {

            targetX = target.x + target.width / 2.0;
            targetY = target.y + target.height / 2.0;
        }

        double[] inputs = {

                game.ball.x / 400.0 - 1,

                game.ball.y / 300.0 - 1,

                game.paddle.x / 340.0 - 1,

                game.paddle.y / 300.0 - 1,

                game.ball.dx / 5.0,

                game.ball.dy / 5.0,

                targetX / 400.0 - 1,

                targetY / 300.0 - 1
        };

        network.setInput(inputs);
        network.calculate();

        double[] outputs = network.getOutput();

        int action = 0;

        for (int i = 1; i < outputs.length; i++) {

            if (outputs[i] > outputs[action]) {
                action = i;
            }
        }

        if (action == 0) {

            game.paddle.moveLeft();

        } else if (action == 1) {

            game.paddle.moveRight();
        }
    }

    public AIPlayer crossover(AIPlayer other) {

        AIPlayer child = new AIPlayer();

        Double[] firstWeights = network.getWeights();

        Double[] secondWeights =
                other.network.getWeights();

        double[] childWeights =
                new double[firstWeights.length];

        for (int i = 0; i < childWeights.length; i++) {

            childWeights[i] = random.nextBoolean()
                    ? firstWeights[i]
                    : secondWeights[i];
        }

        child.network.setWeights(childWeights);

        return child;
    }

    public AIPlayer copy() {

        AIPlayer child = new AIPlayer();

        Double[] weights = network.getWeights();

        double[] copiedWeights =
                new double[weights.length];

        for (int i = 0; i < weights.length; i++) {

            copiedWeights[i] = weights[i];
        }

        child.network.setWeights(copiedWeights);

        return child;
    }

    public void mutate(double mutationStrength) {

        Double[] weights = network.getWeights();

        double[] mutatedWeights =
                new double[weights.length];

        for (int i = 0; i < weights.length; i++) {

            mutatedWeights[i] = weights[i];

            if (random.nextDouble() < 0.15) {

                mutatedWeights[i] +=
                        random.nextGaussian()
                                * mutationStrength;
            }
        }

        network.setWeights(mutatedWeights);
    }
}