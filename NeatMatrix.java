public class NeatMatrix {
    
    public double[][] array = {};
    public int numRows = 0;
    public int numColumns = 0;

    public NeatMatrix(double[][] array) {
        this.array = array;
        this.numRows = array.length;
        this.numColumns = array[0].length;
    }

    public NeatMatrix add(NeatMatrix matrix) {
        if ((this.numRows == matrix.numRows) && (this.numColumns == matrix.numColumns)) {

            double[][] retArray = new double[this.numRows][this.numColumns]; 

            for (int i = 0; i < this.numRows; i++) {
                for (int j = 0; j < this.numColumns; j++) {
                    retArray[i][j] = this.array[i][j] + matrix.array[i][j];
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

        (t1.add(t2)).displayArray();
    }
}