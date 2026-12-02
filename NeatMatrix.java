import java.util.Random;

public class NeatMatrix {
    
    double[][] array = {};
    public int numRows = 0;
    public int numColumns = 0;

    public NeatMatrix(double[][] array) {
        this.array = array;
        this.numRows = array.length;
        this.numColumns = array[0].length;
    }

    public NeatMatrix(int numRows, int numCols, double[] randRange) {
        Random random = new Random();

        this.array = new double[numRows][numCols];
        this.numRows = numRows;
        this.numColumns = numCols;

        for (int i = 0; i < numRows; i++) {
            for (int j = 0; j < numCols; j++) {
                this.array[i][j] = random.nextDouble(randRange[0], randRange[1]);
            }
        }
    }

    public NeatMatrix add(NeatMatrix matrix) {
        if ((this.numRows == matrix.numRows) && (this.numColumns == matrix.numColumns)) {

            double[][] retArray = new double[this.numRows][this.numColumns]; 

            for (int i = 0; i < this.numRows; i++) {
                for (int j = 0; j < this.numColumns; j++) {
                    retArray[i][j] = this.array[i][j] + matrix.getArray()[i][j];
                }
            }

            return new NeatMatrix(retArray);
        }

        return null;
    }

    public NeatMatrix multiply(NeatMatrix matrix) {
        if (this.numColumns == matrix.numRows) {
            double[][] retArray = new double[this.numRows][matrix.numColumns];
            
            for (int m1r = 0; m1r < this.numRows; m1r++) {
                for (int m2c = 0; m2c < matrix.numColumns; m2c++) {
                    double currTotal = 0;
                    for (int m1c = 0; m1c < this.numColumns; m1c++) {
                        currTotal += this.array[m1r][m1c] * matrix.getArray()[m1c][m2c];
                    }

                    retArray[m1r][m2c] = currTotal;
                }
            }

            return new NeatMatrix(retArray);
        }

        return null;
    }

    public void displayArray() {
        for (int i = 0; i < this.numRows; i++) {
            for (int j = 0; j < this.numColumns; j++) {
                System.out.print(this.array[i][j] + " ");
            }

            System.out.println();
        }
    }

    public double[][] getArray() {
        return this.array;
    }

    public static void main(String[] args) {
        NeatMatrix t1 = new NeatMatrix(new double[][] {
            {1, 2, 3},
            {4, 5, 6}
        });

        NeatMatrix t2 = new NeatMatrix(new double[][] {
            {1, 1, 1},
            {1, 2, 1}
        });

        NeatMatrix t3 = new NeatMatrix(new double[][] {
            {1, 1, 1},
            {1, 1, 1},
            {1, 1, 1},
            {1, 1, 1}
        });

        NeatMatrix t4 = new NeatMatrix(new double[][] {
            {1, 1},
            {1, 1},
            {1, 1}
        });

        (t3.multiply(t4)).displayArray();
    }
}