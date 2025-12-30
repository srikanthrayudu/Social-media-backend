package com.example.mlmodelv1.infrastructure.ml;

import org.springframework.stereotype.Component;

import java.io.*;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Manager class for the ReelRanker neural network model.
 * Handles model creation, training, inference, and persistence.
 *
 * This is a pure Java implementation of a 3-layer neural network:
 * - Layer 1: 4 inputs -> 8 hidden units (ReLU)
 * - Layer 2: 8 hidden -> 4 hidden units (ReLU)
 * - Layer 3: 4 hidden -> 1 output (linear)
 */
@Component
public class ReelRankerModel implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger log = System.getLogger(ReelRankerModel.class.getName());

    private ReelRankerBlock layer1;
    private ReelRankerBlock layer2;
    private ReelRankerBlock layer3;
    private boolean trained = false;
    private final Random random;

    public ReelRankerModel() {
        // Initialize network architecture: 4 -> 8 -> 4 -> 1
        this.layer1 = new ReelRankerBlock(4, 8);
        this.layer2 = new ReelRankerBlock(8, 4);
        this.layer3 = new ReelRankerBlock(4, 1);
        this.random = new Random(1337);
    }

    /**
     * Initialize the model with random weights.
     */
    public void initialize(int inputSize) {
        log.log(Level.INFO, "Initializing neural network with {0} input features", inputSize);
        layer1.initializeWeights(random);
        layer2.initializeWeights(random);
        layer3.initializeWeights(random);
    }

    /**
     * Forward pass through the network.
     */
    private double[] forward(double[] input) {
        double[] h1 = layer1.forward(input, true);  // ReLU
        double[] h2 = layer2.forward(h1, true);     // ReLU
        double[] output = layer3.forward(h2, false); // Linear output
        return output;
    }

    /**
     * Train the model with provided data using simple gradient descent.
     */
    public void train(double[][] features, double[] labels, int epochs, double learningRate) {
        log.log(Level.INFO, "Starting model training with {0} samples for {1} epochs", features.length, epochs);

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalLoss = 0.0;

            for (int i = 0; i < features.length; i++) {
                // Forward pass
                double[] h1 = layer1.forward(features[i], true);
                double[] h2 = layer2.forward(h1, true);
                double[] output = layer3.forward(h2, false);

                // Compute loss (MSE)
                double error = output[0] - labels[i];
                totalLoss += error * error;

                // Backward pass (simplified gradient descent)
                // For simplicity, we use numerical gradient approximation
                updateWeightsNumerical(features[i], labels[i], learningRate);
            }

            double avgLoss = totalLoss / features.length;
            if ((epoch + 1) % 20 == 0) {
                log.log(Level.INFO, "Epoch [{0}/{1}], Loss: {2}", epoch + 1, epochs, String.format("%.4f", avgLoss));
            }
        }

        trained = true;
        log.log(Level.INFO, "Model training completed successfully");
    }

    /**
     * Simple weight update using finite differences for gradient approximation.
     */
    private void updateWeightsNumerical(double[] input, double label, double learningRate) {
        double epsilon = 1e-5;

        // Update layer3 weights
        updateLayerWeights(layer3, input, label, learningRate, epsilon);

        // Update layer2 weights
        updateLayerWeights(layer2, input, label, learningRate, epsilon);

        // Update layer1 weights
        updateLayerWeights(layer1, input, label, learningRate, epsilon);
    }

    private void updateLayerWeights(ReelRankerBlock layer, double[] input, double label,
                                     double learningRate, double epsilon) {
        double[][] weights = layer.getWeights();
        double[] biases = layer.getBiases();

        // Compute gradients numerically for weights
        for (int i = 0; i < weights.length; i++) {
            for (int j = 0; j < weights[i].length; j++) {
                double originalWeight = weights[i][j];

                // Compute loss with weight + epsilon
                weights[i][j] = originalWeight + epsilon;
                double lossPlus = computeLoss(input, label);

                // Compute loss with weight - epsilon
                weights[i][j] = originalWeight - epsilon;
                double lossMinus = computeLoss(input, label);

                // Restore original weight
                weights[i][j] = originalWeight;

                // Compute gradient and update
                double gradient = (lossPlus - lossMinus) / (2 * epsilon);
                weights[i][j] -= learningRate * gradient;
            }
        }

        // Compute gradients for biases
        for (int j = 0; j < biases.length; j++) {
            double originalBias = biases[j];

            biases[j] = originalBias + epsilon;
            double lossPlus = computeLoss(input, label);

            biases[j] = originalBias - epsilon;
            double lossMinus = computeLoss(input, label);

            biases[j] = originalBias;

            double gradient = (lossPlus - lossMinus) / (2 * epsilon);
            biases[j] -= learningRate * gradient;
        }
    }

    private double computeLoss(double[] input, double label) {
        double[] output = forward(input);
        double error = output[0] - label;
        return error * error; // MSE
    }

    /**
     * Perform inference on input features.
     */
    public double[] predict(double[][] features) {
        double[] predictions = new double[features.length];
        for (int i = 0; i < features.length; i++) {
            double[] output = forward(features[i]);
            predictions[i] = output[0];
        }
        return predictions;
    }

    /**
     * Save model to file.
     */
    public void saveModel(String path) throws IOException {
        Path dirPath = Paths.get(path).getParent();
        if (dirPath != null && !Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(this);
        }
        log.log(Level.INFO, "Model saved to: {0}", path);
    }

    /**
     * Load model from file.
     */
    public void loadModel(String path) throws IOException, ClassNotFoundException {
        Path modelPath = Paths.get(path);
        if (Files.exists(modelPath)) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
                ReelRankerModel loaded = (ReelRankerModel) ois.readObject();
                this.layer1 = loaded.layer1;
                this.layer2 = loaded.layer2;
                this.layer3 = loaded.layer3;
                this.trained = loaded.trained;
            }
            log.log(Level.INFO, "Model loaded from: {0}", path);
        } else {
            log.log(Level.WARNING, "Model file not found at: {0}. Using untrained model.", path);
        }
    }

    public boolean isTrained() {
        return trained;
    }

    public void setTrained(boolean trained) {
        this.trained = trained;
    }
}
