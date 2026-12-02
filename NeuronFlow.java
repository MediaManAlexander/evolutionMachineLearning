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
    
    
}
