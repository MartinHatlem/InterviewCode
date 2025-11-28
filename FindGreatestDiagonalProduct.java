import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FindGreatestDiagonalProduct {
    private static final int SEQUENCE_LENGTH = 4;
    private int[][] grid = {{}};
    private long greatestProduct;
    private final int[] firstProductCoordinates = new int[2]; // x and y coordinates
    private int dx;
    private int dy;

    public FindGreatestDiagonalProduct() throws IOException {
        getGridFromFile();
        calculateGreatestProduct();
    }

    public long getGreatestProduct() {
        return greatestProduct;
    }

    // NB: 0-indexed
    public int[] getProductCoordinates(int productNumber) {
        if (productNumber < 0 || productNumber >= SEQUENCE_LENGTH) {
            return new int[] {0,0};
        }
        int x = firstProductCoordinates[0] + dx*productNumber;
        int y = firstProductCoordinates[1] + dy*productNumber;

        return new int[] {x,y};
    }

    public int getFactor(int x, int y) {
        return grid[x][y];
    }

    // Parsing grid into an int[][]
    private void getGridFromFile () throws IOException {
        List<String> gridStrings = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("grid3.txt"))) {
            String line = br.readLine();

            while (line != null) {
                gridStrings.add(line);
                line = br.readLine();
            }
        }
        int rows = gridStrings.size();
        if (rows == 0) {
            grid = new int[0][0];
            return;
        }
        int cols = gridStrings.get(0).trim().split("\\s+").length;
        grid = new int[rows][cols];
        for (int y = 0; y < rows; y++) {
            String[] numbers = gridStrings.get(y).trim().split("\\s+");
            for (int x = 0; x < cols && x < numbers.length; x++) {
            grid[y][x] = Integer.parseInt(numbers[x]);
            }
        }
    }

    // Helper function. Finds product of four numbers in a row, column or diagonal
    private long getRowProduct(int[][] grid, int x, int y, int dx, int dy, int iterationsLeft) {
        // Return 0 if reaching a wall in the grid
        if ( y < 0 || x < 0 || y+1 > grid.length || x+1 > grid[y].length) {
            return 0; // Must be four numbers, so ignore if sequence goes out of bounds
        }
        long factor = grid[y][x];
        if (iterationsLeft == 1) {
            return factor;
        } 
        // Calclulating sum iteratively
        return factor * getRowProduct(grid, x+dx, y+dy, dx, dy, iterationsLeft-1);
    }

    private void calculateGreatestProduct() {
        // Directions the consecutive numbers could be in: right, down, diagonal down right and diagonal down left
        // Avoid checking upwards (-1,0) and backwards (0,-1), so each sequence is only tested once
        int[][] directions = new int[][] {{0,1}, {1,0}, {1,1},{1,-1}};

        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) {
                for (int[] direction : directions) {
                    // Finding highest product of four consecutive numbers in any of the directions.
                    long product = getRowProduct(grid, x, y, direction[0], direction[1], SEQUENCE_LENGTH);
                    if (product > greatestProduct) {
                        greatestProduct = product;
                        firstProductCoordinates[0] = x;
                        firstProductCoordinates[1] = y;
                        dx = direction[0];
                        dy = direction[1];
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        FindGreatestDiagonalProduct fgdp = new FindGreatestDiagonalProduct();
        System.out.println("Greatest product:");
        System.out.println(fgdp.getGreatestProduct());
        
        // Printing factors
        System.out.println("Factors and coordinates:");
        for (int i = 0; i < SEQUENCE_LENGTH; i++) {
            int[] coordinates = fgdp.getProductCoordinates(i);
            int x = coordinates[0];
            int y = coordinates[1];
            int factor = fgdp.getFactor(x, y);

            // Adding 1 to change from 0-indexing to 1-indexing
            System.out.println(
                "Factor: " + factor +
                ", row: " + (y+1) +
                ", column: " + (x+1)
            );
        }
    }
}
