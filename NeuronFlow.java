import java.util.Random;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class NeuronFlow {
    
    int numHiddenLayers;
    int hiddenLayerSize;
    int numIn;
    int numOut;

    NeatMatrix[] weightCollection;
    NeatMatrix[] biasCollection;

    public NeuronFlow(int numInputs, int numOutputs, int numHiddenLayers, int preferredLayerSize) {
        this.numHiddenLayers = numHiddenLayers;
        this.numIn = numInputs;
        this.numOut = numOutputs;
        
        if (preferredLayerSize == -1) {
            this.hiddenLayerSize = (int) (numInputs * (2.0/3.0)) + numOutputs;
        } else this.hiddenLayerSize = preferredLayerSize;

        weightCollection = new NeatMatrix[this.numHiddenLayers + 1];
        biasCollection = new NeatMatrix[this.numHiddenLayers];

        double[] biasRange = {-5.0, 5.0};
        double[] weightRange = {-5.0, 5.0};

        for (int i = 0; i < this.numHiddenLayers; i++) {
            biasCollection[i] = new NeatMatrix(this.hiddenLayerSize, 1, biasRange);
        }

        weightCollection[0] = new NeatMatrix(this.hiddenLayerSize, this.numIn, weightRange);
        
        for (int i = 1; i < this.numHiddenLayers; i++) {
            weightCollection[i] = new NeatMatrix(this.hiddenLayerSize, this.hiddenLayerSize, weightRange);
        }
        
        weightCollection[this.numHiddenLayers] = new NeatMatrix(this.numOut, this.hiddenLayerSize, weightRange);
    }

    public NeuronFlow(NeatMatrix[] weightCollection, NeatMatrix[] biasCollection) {
        this.weightCollection = weightCollection;
        this.biasCollection = biasCollection;

        // Derive info from given variables
        this.numHiddenLayers = biasCollection.length;
        this.hiddenLayerSize = biasCollection[0].numRows;
        this.numIn = weightCollection[0].numColumns;
        this.numOut = weightCollection[this.numHiddenLayers].numRows;
    }

    public NeuronFlow(String fileName) throws IOException {
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(fileName)) {
            NeuronFlow loaded = gson.fromJson(reader, NeuronFlow.class);
            if (loaded != null) {
                this.numHiddenLayers = loaded.numHiddenLayers;
                this.numIn = loaded.numIn;
                this.numOut = loaded.numOut;
                this.hiddenLayerSize = loaded.hiddenLayerSize;

                this.biasCollection = loaded.biasCollection;
                this.weightCollection = loaded.weightCollection;
            }
        }
    }
    
    public double sigmoidFunc(double x) {
        double denom = 1 + Math.pow(Math.E, -x);
        
        return 1/denom;
    }
    
    public NeatMatrix applySigmoidActivation(NeatMatrix matrix) {
        double[][] retArray = new double[matrix.numRows][matrix.numColumns]; 
        
        for (int i = 0; i < matrix.numRows; i++) {
            for (int j = 0; j < matrix.numColumns; j++) {
                retArray[i][j] = sigmoidFunc(matrix.getArray()[i][j]);
            }
        }
        
        return new NeatMatrix(retArray);
    }
    
    public double[] predict(double[] x) {
        double[][] inputArray = new double[x.length][1];
        
        for (int i = 0; i < x.length; i++) {
            inputArray[i][0] = x[i];
        }
        
        NeatMatrix inputMatrix = new NeatMatrix(inputArray);
        
        // Initialize a previous hidden layer matrix with a matrix representing the first hidden layer 
        NeatMatrix prevHLayer = applySigmoidActivation((this.weightCollection[0].multiply(inputMatrix)).add(biasCollection[0]));
        
        // Iterate through each hidden layer using the previous hidden layer to calculate the one in iteration
        for (int i = 1; i < this.numHiddenLayers; i++) {
            prevHLayer = applySigmoidActivation((this.weightCollection[i].multiply(prevHLayer)).add(biasCollection[i]));
        }
        
        NeatMatrix outputLayer = applySigmoidActivation(weightCollection[this.numHiddenLayers].multiply(prevHLayer));
        double[] predictions = new double[outputLayer.numRows];
        
        for (int i = 0; i < outputLayer.numRows; i++) {
            predictions[i] = outputLayer.getArray()[i][0];
        }
        
        return predictions;
    }

    public double getError(double[] predictions, double[] actualValues) {
        // General error formula

        double sum = 0;

        for (int i = 0; i < predictions.length; i++) {
            sum += Math.pow(predictions[i] - actualValues[i], 2);
        }

        return sum / predictions.length;
    }

    public void saveToJson(String fileName) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileWriter writer = new FileWriter(fileName)) {
            gson.toJson(this, writer);
        }
    }

    // Getters and setters
    
    public int getNumHiddenLayers() {
        return numHiddenLayers;
    }

    public int getNumIn() {
        return numIn;
    }

    public int getNumOut() {
        return numOut;
    }

    public int getHiddenLayerSize() {
        return hiddenLayerSize;
    }

    public NeatMatrix[] getBiasCollection() {
        return biasCollection;
    }

    public NeatMatrix[] getWeightCollection() {
        return weightCollection;
    }
    
    public void setBiasCollection(NeatMatrix[] biasCollection) {
        this.biasCollection = biasCollection;
    }

    public void setWeightCollection(NeatMatrix[] weightCollection) {
        this.weightCollection = weightCollection;
    }

    // Static functions

    public static NeuronFlow combineNeuralNetworks(NeuronFlow parent1, NeuronFlow parent2) {
        Random random = new Random();

        NeatMatrix[] weightCollectionGenes1 = parent1.getWeightCollection();
        NeatMatrix[] weightCollectionGenes2 = parent2.getWeightCollection();

        NeatMatrix[] childWeightCollection = new NeatMatrix[weightCollectionGenes1.length];

        // Iterates through every weight matrix for each parent, adds a random mutation matrix, then selects a row from each parent for the child randomly

        for (int i = 0; i < weightCollectionGenes1.length; i++) {
            
            NeatMatrix currWeights1 = weightCollectionGenes1[i];
            NeatMatrix currWeights2 = weightCollectionGenes2[i];
            double[][] currChildWeights = new double[currWeights1.numRows][currWeights1.numColumns]; 

            NeatMatrix genes1 = currWeights1.add(new NeatMatrix(currWeights1.numRows, currWeights1.numColumns, new double[] {-1, 1}));
            NeatMatrix genes2 = currWeights2.add(new NeatMatrix(currWeights2.numRows, currWeights2.numColumns, new double[] {-1, 1}));

            for (int j = 0; j < currWeights1.numRows; j++) {
                currChildWeights[j] = random.nextInt(2) == 1 ? genes1.getArray()[j] : genes2.getArray()[j];
            }

            childWeightCollection[i] = new NeatMatrix(currChildWeights);
        }

        NeatMatrix[] biasCollectionGenes1 = parent1.getBiasCollection();
        NeatMatrix[] biasCollectionGenes2 = parent2.getBiasCollection();

        NeatMatrix[] childBiasCollection = new NeatMatrix[biasCollectionGenes1.length];

        for (int i = 0; i < biasCollectionGenes1.length; i++) {
            NeatMatrix genes1 = biasCollectionGenes1[i].add(new NeatMatrix(biasCollectionGenes1[i].numRows, biasCollectionGenes1[i].numColumns, new double[] {-1, 1}));
            NeatMatrix genes2 = biasCollectionGenes2[i].add(new NeatMatrix(biasCollectionGenes2[i].numRows, biasCollectionGenes2[i].numColumns, new double[] {-1, 1}));

            childBiasCollection[i] = random.nextInt(2) == 1 ? genes1 : genes2;
        }

        return new NeuronFlow(childWeightCollection, childBiasCollection);
    } 
}
