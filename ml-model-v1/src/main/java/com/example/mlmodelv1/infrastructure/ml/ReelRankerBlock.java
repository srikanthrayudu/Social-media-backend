package com.example.mlmodelv1.infrastructure.ml;

import java.io.Serial;
import java.io.Serializable;
import java.util.Random;

/**
 * Neural network layer for reel ranking.
 * Simple feed-forward layer implementation in pure Java.
 */
public class ReelRankerBlock implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int inputSize;
    private final int outputSize;
    private double[][] weights;
    private double[] biases;

    public ReelRankerBlock(int inputSize, int outputSize) {
        this.inputSize = inputSize;
        this.outputSize = outputSize;
        this.weights = new double[inputSize][outputSize];
        this.biases = new double[outputSize];
    }

    /**
     * Initialize weights with random values (Xavier initialization).
     */
    public void initializeWeights(Random random) {
        double scale = Math.sqrt(2.0 / (inputSize + outputSize));
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < outputSize; j++) {
                weights[i][j] = random.nextGaussian() * scale;
            }
        }
        for (int j = 0; j < outputSize; j++) {
            biases[j] = 0.0;
        }
    }

    /**
     * Forward pass: output = ReLU(input * weights + biases)
     */
    public double[] forward(double[] input, boolean applyRelu) {
        double[] output = new double[outputSize];

        for (int j = 0; j < outputSize; j++) {
            output[j] = biases[j];
            for (int i = 0; i < inputSize; i++) {
                output[j] += input[i] * weights[i][j];
            }
            // Apply ReLU activation if specified
            if (applyRelu && output[j] < 0) {
                output[j] = 0;
            }
        }

        return output;
    }

    /**
     * Update weights using gradient descent.
     */
    public void updateWeights(double[][] weightGradients, double[] biasGradients, double learningRate) {
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < outputSize; j++) {
                weights[i][j] -= learningRate * weightGradients[i][j];
            }
        }
        for (int j = 0; j < outputSize; j++) {
            biases[j] -= learningRate * biasGradients[j];
        }
    }

    public int getInputSize() {
        return inputSize;
    }

    public int getOutputSize() {
        return outputSize;
    }

    public double[][] getWeights() {
        return weights;
    }

    public double[] getBiases() {
        return biases;
    }

    public void setWeights(double[][] weights) {
        this.weights = weights;
    }

    public void setBiases(double[] biases) {
        this.biases = biases;
    }
}

