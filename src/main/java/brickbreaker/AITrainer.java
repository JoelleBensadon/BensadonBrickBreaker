
package brickbreaker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Comparator;

public class AITrainer {

    int populationSize = 1000;
    int generations = 30;
    int eliteCount = 50;
    int gamesPerPlayer = 5;
    int maxSteps = 20000;

    Random random = new Random();
    AIStorage storage = new AIStorage();

    public AIPlayer train() {

        List<AIPlayer> population = new ArrayList<>();

        long[] validationSeeds = createSeeds(20);

        AIPlayer bestOverall = null;
        double bestOverallFitness = -Double.MAX_VALUE;

        if (storage.exists()) {

            System.out.println(
                    "Continuing previous AI training..."
            );

            AIPlayer savedPlayer = storage.load();

            evaluate(savedPlayer, validationSeeds);

            bestOverall = savedPlayer.copy();
            bestOverallFitness = savedPlayer.fitness;

            System.out.println("Previous AI performance:");

            printResults(savedPlayer, validationSeeds.length);

            population.add(savedPlayer);

            while (population.size() < populationSize - 50) {

                AIPlayer child = savedPlayer.copy();

                child.mutate(0.2);

                population.add(child);
            }

        } else {

            System.out.println(
                    "Creating a new AI population..."
            );
        }

        while (population.size() < populationSize) {
            population.add(new AIPlayer());
        }

        for (int generation = 0;
             generation < generations;
             generation++) {

            long startTime = System.currentTimeMillis();

            long[] trainingSeeds =
                    createSeeds(gamesPerPlayer);

            double totalFitness = 0;

            for (AIPlayer player : population) {

                evaluate(player, trainingSeeds);

                totalFitness += player.fitness;
            }

            population.sort(
                    Comparator.comparingDouble(
                            (AIPlayer player) -> player.fitness
                    ).reversed()
            );

            AIPlayer bestPlayer = population.getFirst();

            System.out.println(
                    "Generation " + (generation + 1)
                            + "/" + generations
            );

            System.out.printf(
                    "Best fitness: %.2f%n",
                    bestPlayer.fitness
            );

            System.out.printf(
                    "Average fitness: %.2f%n",
                    totalFitness / populationSize
            );

            printResults(bestPlayer, gamesPerPlayer);

            for (int i = 0; i < 5; i++) {

                AIPlayer candidate = population.get(i).copy();

                evaluate(candidate, validationSeeds);

                if (candidate.fitness > bestOverallFitness) {

                    bestOverallFitness = candidate.fitness;
                    bestOverall = candidate;
                }
            }

            storage.save(bestOverall);

            System.out.printf(
                    "Best validation fitness: %.2f%n",
                    bestOverallFitness
            );

            double elapsedSeconds =
                    (System.currentTimeMillis() - startTime)
                            / 1000.0;

            System.out.printf(
                    "Generation training time: %.2f seconds%n",
                    elapsedSeconds
            );

            System.out.println("------------------------------");

            if (generation == generations - 1) {
                break;
            }

            List<AIPlayer> nextGeneration =
                    new ArrayList<>();

            for (int i = 0; i < eliteCount; i++) {
                nextGeneration.add(population.get(i));
            }

            double mutationStrength =
                    0.6 - 0.5 * generation
                            / (generations - 1.0);

            while (nextGeneration.size()
                    < populationSize - 50) {

                AIPlayer parentOne =
                        selectParent(population);

                AIPlayer child;

                if (random.nextDouble() < 0.5) {

                    child = parentOne.copy();

                } else {

                    AIPlayer parentTwo =
                            selectParent(population);

                    child = parentOne.crossover(parentTwo);
                }

                child.mutate(mutationStrength);

                nextGeneration.add(child);
            }

            while (nextGeneration.size() < populationSize) {
                nextGeneration.add(new AIPlayer());
            }

            population = nextGeneration;
        }

        System.out.println("Final testing:");

        long[] testSeeds = createSeeds(100);

        evaluate(bestOverall, testSeeds);

        printResults(bestOverall, testSeeds.length);

        storage.save(bestOverall);

        return bestOverall;
    }

    public long[] createSeeds(int count) {

        long[] seeds = new long[count];

        for (int i = 0; i < count; i++) {
            seeds[i] = random.nextLong();
        }

        return seeds;
    }

    public AIPlayer selectParent(
            List<AIPlayer> population) {

        AIPlayer best = null;

        for (int i = 0; i < 5; i++) {

            AIPlayer candidate = population.get(
                    random.nextInt(population.size())
            );

            if (best == null ||
                    candidate.fitness > best.fitness) {

                best = candidate;
            }
        }

        return best;
    }

    public void evaluate(AIPlayer player, long[] seeds) {

        double totalFitness = 0;

        int totalBricks = 0;
        int totalStartingBricks = 0;

        double totalBrickCompletion = 0;

        int totalPaddleHits = 0;
        int totalEmptyHits = 0;

        int successfulTargets = 0;
        int failedTargets = 0;
        int targetAttempts = 0;

        double totalAimError = 0;

        long winningSteps = 0;

        int wins = 0;
        int misses = 0;
        int emptyHitLosses = 0;
        int timeouts = 0;

        for (long seed : seeds) {

            Game game = new Game(true, new Random(seed));

            while (!game.gameOver &&
                    !game.won &&
                    game.steps < maxSteps) {

                player.play(game);
                game.update();
            }

            if (!game.won && !game.gameOver) {

                if (game.targetBrick != null) {
                    game.failedTargets++;
                    game.targetBrick = null;
                }
            }

            totalFitness += game.getFitness();

            totalStartingBricks += game.bricks.size();
            totalBricks += game.bricksHit;
            totalBrickCompletion += game.getBrickCompletion();

            totalPaddleHits += game.paddleHits;
            totalEmptyHits += game.totalEmptyHits;

            successfulTargets += game.successfulTargets;
            failedTargets += game.failedTargets;
            targetAttempts += game.targetAttempts;
            totalAimError += game.totalAimError;

            if (game.won) {

                wins++;
                winningSteps += game.steps;

            } else if (game.missedBall) {

                misses++;

            } else if (game.hitLimitReached) {

                emptyHitLosses++;

            } else {

                timeouts++;
                totalFitness -= 5000;
            }
        }

        player.fitness =
                totalFitness / seeds.length;

        player.averageStartingBricks =
                (double) totalStartingBricks / seeds.length;

        player.averageBricks =
                (double) totalBricks / seeds.length;

        player.averageBrickCompletion =
                totalBrickCompletion / seeds.length;

        player.averagePaddleHits =
                (double) totalPaddleHits / seeds.length;

        player.averageEmptyHits =
                (double) totalEmptyHits / seeds.length;

        player.averageWinningSteps =
                wins == 0 ? 0 :
                        (double) winningSteps / wins;

        int completedTargets =
                successfulTargets + failedTargets;

        player.targetAccuracy =
                completedTargets == 0 ? 0 :
                        successfulTargets * 100.0
                                / completedTargets;

        player.averageAimError =
                targetAttempts == 0 ? 0 :
                        Math.toDegrees(
                                totalAimError / targetAttempts
                        );

        player.successfulTargets = successfulTargets;
        player.failedTargets = failedTargets;

        player.wins = wins;
        player.misses = misses;
        player.emptyHitLosses = emptyHitLosses;
        player.timeouts = timeouts;
    }

    public void printResults(AIPlayer player, int games) {

        System.out.printf(
                "Average starting bricks: %.2f%n",
                player.averageStartingBricks
        );

        System.out.printf(
                "Average bricks destroyed: %.2f%n",
                player.averageBricks
        );

        System.out.printf(
                "Average brick completion: %.2f%%%n",
                player.averageBrickCompletion
        );

        System.out.printf(
                "Average paddle hits: %.2f%n",
                player.averagePaddleHits
        );

        System.out.printf(
                "Average empty hits: %.2f%n",
                player.averageEmptyHits
        );

        System.out.printf(
                "Closest brick accuracy: %.2f%%%n",
                player.targetAccuracy
        );

        System.out.println(
                "Successful targets: "
                        + player.successfulTargets + "/"
                        + (player.successfulTargets
                        + player.failedTargets)
        );

        System.out.printf(
                "Average aiming error: %.2f degrees%n",
                player.averageAimError
        );

        System.out.println(
                "Missed balls: " + player.misses + "/" + games
        );

        System.out.println(
                "Empty hit losses: "
                        + player.emptyHitLosses + "/" + games
        );

        System.out.println(
                "Timeouts: " + player.timeouts + "/" + games
        );

        System.out.println(
                "Wins: " + player.wins + "/" + games
        );

        System.out.printf(
                "Win rate: %.2f%%%n",
                player.wins * 100.0 / games
        );

        if (player.wins > 0) {

            System.out.printf(
                    "Average winning steps: %.2f%n",
                    player.averageWinningSteps
            );

            System.out.printf(
                    "Average winning game time: %.2f seconds%n",
                    player.averageWinningSteps * 0.01
            );
        }
    }
}
