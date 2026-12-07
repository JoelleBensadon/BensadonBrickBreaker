package brickbreaker;

import java.io.*;
import java.nio.file.*;

public class AIStorage {

    Path file = Path.of("trained-ai.dat");

    public boolean exists() {
        return Files.exists(file);
    }

    public void save(AIPlayer player) {

        Path temporaryFile = Path.of("trained-ai.tmp");

        try {

            try (DataOutputStream output =
                         new DataOutputStream(
                                 Files.newOutputStream(temporaryFile))) {

                Double[] weights = player.network.getWeights();

                output.writeInt(weights.length);

                for (double weight : weights) {
                    output.writeDouble(weight);
                }
            }

            Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println("Best AI saved successfully.");

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Could not save AI.", e
            );
        }
    }

    public AIPlayer load() {

        AIPlayer player = new AIPlayer();

        try (DataInputStream input =
                     new DataInputStream(
                             Files.newInputStream(file))) {

            int length = input.readInt();

            if (length != player.network.getWeights().length) {

                throw new IOException(
                        "Saved AI has an incompatible architecture."
                );
            }

            double[] weights = new double[length];

            for (int i = 0; i < length; i++) {

                weights[i] = input.readDouble();
            }

            player.network.setWeights(weights);

            System.out.println("Saved AI loaded successfully.");

            return player;

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Could not load AI.", e
            );
        }
    }
}