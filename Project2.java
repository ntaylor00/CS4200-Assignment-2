import java.util.ArrayList;

public class Project2 {
    public static int stepsTaken = 0; // Holds number of steps taken for one puzzle

    /*
    * Given an initial board size (8, 12, or 16), generates a random board
    *  with one queen ('Q') in a random row in each column.
    */
    public static char[][] generateBoard(int boardSize) {
        // Initialize an empty board of boardSize
        char[][] board = new char[boardSize][boardSize];

        for (int c = 0; c < boardSize; c++) {
            int r = (int)(Math.random() * boardSize); // Generate random row
            board[r][c] = 'Q'; // Place a queen in the randomly generated row
        }

        // For each index that is not 'Q', set to '*' for better board visualization
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                if (board[r][c] != 'Q') {
                    board[r][c] = '*';
                }
            }
        }
        return board;
    }

    /*
    * Given an initial board and board size, iterates through the board and
    *  counts the number of conflicts.
    *  Returns the number of conlficts for the given board.
    */
    public static int getNumConflicts(char[][] board, int boardSize) {
        int numConflicts = 0; // Holds number of conflicts

        for (int r = 0; r < boardSize; r++) {
            for (int c1 = 0; c1 < boardSize; c1++) {
                // If one space contains 'Q', check rest of row + diagonals, increasing numConflicts as needed
                if (board[r][c1] == 'Q') {
                    for (int c2 = (c1+1); c2 < boardSize; c2++) {
                        // Increase number of conflicts if queen in same row
                        if (board[r][c2] == 'Q') {
                            numConflicts++;
                        }
                    }
                    // Check diagonal spaces (if applicable)
                    for (int n = 1; n < boardSize; n++) {
                        // Increase number of conflicts if diagonal conflict (right + down)
                        if ((c1 + n) < boardSize && (r+n) < boardSize && board[r+n][c1+n] == 'Q') {
                            numConflicts++;
                        }
                        // Increase number of conflicts if diagonal conflict (left + down)
                        if ((c1 - n) > -1 && (r+n) < boardSize && board[r+n][c1-n] == 'Q') {
                            numConflicts++;
                        }
                    }
                }
            }
        }
        return numConflicts;
    }

    
    /*
    * Given a board and column, returns the row position of the queen
    */
    public static int getRow(char[][] board, int column) {
        for (int row = 0; row < board.length; row++) {
            if (board[row][column] == 'Q') {
                return row; // Return row position of queen
            }
        }
        return -1; // Return -1 if queen not found
    }

    /*
    * Given two boards, iterates through the rows and columns to check whether
    *  the two boards are the same.
    *  Returns true if the two boards are the same, and false otherwise.
    */
    public static boolean sameBoard(char[][] firstBoard, char[][] secondBoard) {
        for (int r = 0; r < firstBoard.length; r++) {
            for (int c = 0; c < firstBoard[0].length; c++) {
                if (firstBoard[r][c] != secondBoard[r][c]) {
                    // Return false if a given row and column is not the same for both boards.
                    return false;
                }
            }
        }
        // Return true if boards are the same
        return true;
    }

    /*
    * Given an ArrayList of 2D character arrays, randomly selects one 2D array
    *  to be a parent board for the next generation.
    *  Returns a 2D character array to be a parent board.
    */
    public static char[][] selectParent(ArrayList<char[][]> generation) {
        int bestFit = 0; // Holds the best fitness score
        int bestIndex = 0; // Holds the index that corresponds to the best fitness score
        int boardSize = (generation.get(0)).length; // Holds the board size of one board
        int numBoards = generation.size(); // Holds the number of boards in the generation
        int nonAttacking = 0; // Holds the number of non-attacking queens in a given board
        int maxAttacking = (boardSize * (boardSize - 1) / 2);
        int selection = ((int)(Math.random() * 3) + 3); // Holds number of potential parents (3-5 inclusive)
        int[] fitness = new int[selection]; // Holds the fitness value for each potential parent
        ArrayList<char[][]> geneticPool = new ArrayList<>(); // Holds the potential parents from generation
        ArrayList<Integer> chosenIndices = new ArrayList<>(); // Holds a list of chosen indices

        for (int i = 0; i < selection; i++) {
            // Select a random board position
            int randIndex = (int)(Math.random() * numBoards);
            // Make sure index has not been chosen already
            for (int j = 0; j < chosenIndices.size(); j++) {
                if (chosenIndices.get(j) == randIndex) {
                    randIndex = (int)(Math.random() * numBoards); // Generate new index if already used
                    j = -1; // Check full ArrayList if duplicate index was generated
                }
            }
            chosenIndices.add(randIndex); // Add generated index to ArrayList
            geneticPool.add(generation.get(randIndex)); // Add board at generated index to geneticPool
        }

        // -- SELECTION --
        // Get total number of non-attacking queens
        for (int i = 0; i < selection; i++) {
            nonAttacking += (maxAttacking - getNumConflicts(geneticPool.get(i), boardSize));
        }
        // Prevent division by 0
        for (int i = 0; i < selection; i++) {
            if (nonAttacking == 0) {
                nonAttacking = 1;
            }
            // Calculate the fitness score for each potential parent
            fitness[i] = (10000 * (maxAttacking - getNumConflicts(geneticPool.get(i), boardSize)) / nonAttacking);
        }

        // Find best parent among selected
        for (int i = 0; i < selection; i++) {
            if (fitness[i] > bestFit) {
                bestFit = fitness[i]; // Update bestFit if better score
                bestIndex = i; // Update bestIndex if better score
            }
        }
        return geneticPool.get(bestIndex); // Return board with best fitness score
    }

    /*
    * Given a board and board size, performs the Steepest Ascent Hill-Climbing algorithm
    *  Returns a board when it is solved or there are no better moves remaining.
    */
    public static char[][] steepestAscent(char[][] board, int boardSize) {
        stepsTaken++; // Increase steps taken after each recursive method call
        int row = 0; // Holds row index for iterating through tempBoard
        int col = 0; // Holds column index for iterating through tempBoard
        int bestRow = -1; // Holds the row of the move with the least number of conflicts
        int bestCol = -1; // Holds the column of the move with the least number of conflicts
        int currentConflicts = getNumConflicts(board, boardSize); // Holds the number of conflicts in board
        int leastConflicts = currentConflicts; // Holds the current least number of conflicts
        char[][] tempBoard = new char[boardSize][boardSize]; // Temporary board to hold potential moves
        
        // Copy provided board into tempBoard
        for (int i = 0; i < boardSize; i++) {
            System.arraycopy(board[i], 0, tempBoard[i], 0, boardSize);
        }
        
        // If no conflicts, return current state
        if (currentConflicts == 0) {
            return board;
        }

        // Test potential moves in each column
        while (col < boardSize) {
            // Swap Q and c position, check num conflicts
            int currRow = getRow(tempBoard, col);

            // Test each row in a given column
            while (row < boardSize) {
                // Check if Q is in current row
                if (row == currRow) {
                    row++; // Skip if Q is in current row

                    // Break loop if increasing row makes it out of bounds
                    if (!(row < boardSize)) {
                        break;
                    }
                }
                // Swap positions of * and Q
                tempBoard[currRow][col] = '*';
                tempBoard[row][col] = 'Q';

                // Check number of conflicts (less = save, else do nothing)
                int numConflicts = getNumConflicts(tempBoard, boardSize);
                if (numConflicts < leastConflicts) {
                    leastConflicts = numConflicts;
                    bestRow = row;
                    bestCol = col;
                }
                
                // Swap back position of Q and * after
                tempBoard[currRow][col] = 'Q';
                tempBoard[row][col] = '*';
                row++; // Increase row index
            }
            
            row = 0; // Reset row index
            col++; // Increase column index
        }

         // Skip if no better move
        if (bestCol == -1 || bestRow == -1) {
            return board;
        }

        // Make the best move (swap Q and * based on the optimal move)
        else {
            // Swap row position of Q and *
            board[getRow(board, bestCol)][bestCol] = '*';
            board[bestRow][bestCol] = 'Q';
            return steepestAscent(board, boardSize); // Call method again on new board
        }
    }
    
    /*
    * Given a board size, performs the Genetic Algorithm.
    *  Returns a board when it is solved, the max number of generations has
    *   been reached, or the max number of generations since an improvement 
    *   has been reached.
    */
    public static char[][] geneticAlgorithm(int boardSize) {
        char[][] bestMove; // Holds the next best move
        int numGenerations = 0; // Holds the total number of generations
        int genSinceBetter = 0; // Holds the number of generations since an improvement
        int numBoards = (boardSize * 5); // Holds the size of the generation
        int maxAttacking = (boardSize * (boardSize - 1) / 2); // Holds the max number of attacking queens
        ArrayList<char[][]> generation = new ArrayList<>(); // Holds all the boards in the generation
        int[] fitness = new int[numBoards]; // Holds the fitness score for each board

        // Creates numBoards boards and adds them to the ArrayList holding each board in the generation
        for (int n = 0; n < numBoards; n++) {
            generation.add(generateBoard(boardSize));
        }
        
        bestMove = generation.get(0); // Set some initial best move
        
        // Create new generations until max generations or max generations since improvement have been exceeded
        while (numGenerations < 500 && genSinceBetter < 100) {
            genSinceBetter++; // Increase number of generations for each iteration
            ArrayList<char[][]> nextGeneration = new ArrayList<>(); // Create new generation
            int nonAttacking = 0; // New int for number non-attacking queens
            
            // Get total number non-attacking queens
            for (int i = 0; i < numBoards; i++) {
                // Non-attacking = max attacking - num attacking
                nonAttacking += (maxAttacking - getNumConflicts(generation.get(i), boardSize));
            }

            for (int i = 0; i < numBoards; i++) {
                // Prevent division by 0
                if (nonAttacking == 0) {
                    nonAttacking = 1;
                }

                // Calculate fitness add to array
                fitness[i] = (100 * (maxAttacking - getNumConflicts(generation.get(i), boardSize)) / nonAttacking);

                // If any child board has 0 conflicts, return that board
                if (getNumConflicts(generation.get(i), boardSize) == 0) {
                    return generation.get(i);
                }
            }
            
            // Integer variables to hold fitness score and index of best two boards
            int bestBoard = fitness[0];
            int nextBestBoard = fitness[1];
            int bestIndex = 0;
            int nextBestIndex = 0;

            // Find best board in current generation
            for (int i = 0; i < numBoards; i++) {
                if (fitness[i] > bestBoard) {
                    bestBoard = fitness[i];
                    bestIndex = i;
                }
            }

            // Find second best board in current generation
            for (int i = 0; i < numBoards; i++) {
                if (fitness[i] > nextBestBoard && fitness[i] < bestBoard) {
                    nextBestBoard = fitness[i];
                    nextBestIndex = i;
                }
            }

            // Add two best boards from this generation to next generation
            nextGeneration.add(generation.get(bestIndex));
            nextGeneration.add(generation.get(nextBestIndex));

            // Generate children until next generation is full
            while(nextGeneration.size() < generation.size()) {
                // Select Parent 1
                char[][] parent1 = selectParent(generation);
                // Select Parent 2
                char[][] parent2 = selectParent(generation);

                // If both parents are the same board, select a new board
                while (sameBoard(parent1, parent2)) {
                    parent2 = selectParent(generation);
                }

                char[][] childBoard = new char[boardSize][boardSize]; // Holds new child board
            
                // -- CROSSOVER -- 
                int crossover = (int)(Math.random() * boardSize); // Generate random crossover position

                // Add first column(s) from first parent to child
                for (int r = 0; r < boardSize; r++) {
                    System.arraycopy(parent1[r], 0, childBoard[r], 0, crossover);
                }
                // Add last column(s) from second parent to child
                for (int r = 0; r < boardSize; r++) {
                    System.arraycopy(parent2[r], crossover, childBoard[r], crossover, boardSize - crossover);
                }

                // -- MUTATION --
                double mutation = Math.random(); // Generate random mutation chance

                // Perform swap mutation if within probability range
                if (mutation > 0.6) {
                    int col1 = (int)(Math.random() * boardSize); // Generate first random column
                    int col2 = (int)(Math.random() * boardSize); // Generate second random column

                    // Swap first and second column of child board
                    for (int i = 0; i < boardSize; i++) {
                        char temp = childBoard[i][col1];
                        childBoard[i][col1] = childBoard[i][col2];
                        childBoard[i][col2] = temp;
                    }
                }

                mutation = Math.random(); // Generate random mutation chance

                // Perform second mutation if within probability range
                if (mutation > 0.75) {
                    int col = (int)(Math.random() * boardSize); // Generate random column
                    int row = (int)(Math.random() * boardSize); // Generate random row
            
                    // Swap queen position with a random row within the same column
                    childBoard[getRow(childBoard, col)][col] = '*';
                    childBoard[row][col] = 'Q';
                }

                // Add new child to next generation
                nextGeneration.add(childBoard);

                // If new child is better than current best, update best and reset
                //  counter for generation since improvement.
                if (getNumConflicts(childBoard, boardSize) < getNumConflicts(bestMove, boardSize)) {
                    bestMove = childBoard;
                    genSinceBetter = 0;
                }
            
            }
            // Move to next generation
            generation = nextGeneration;
            // Increase total number of generations
            numGenerations++;
        }
        return bestMove;

    }
    public static void main(String[] args) {
        int boardSize; // Holds board size (should be 8, 12, or 16)

        System.out.println("- Hill Climbing Algorithm -");

        // Perform Hill Climbing Algorithm for n = 8, 12, and 16
        for (int n = 8; n < 17; n += 4) {
            int totalSteps = 0; // Holds total steps taken for all tests with a given n
            long totalTime = 0; // Holds total time taken to solve all tests for a given n
            int puzzleSolved = 0; // Holds number of puzzles solved
            boardSize = n;
            char[][] solved = new char[boardSize][boardSize]; // Holds solved board

            System.out.println("\nn = " + boardSize + ":");

            // Perform Hill Climbing algorithm on 150 boards
            for (int i = 0; i < 150; i++) {
                stepsTaken = 0; // Reset steps taken for current board to 0
                long startTime = System.nanoTime(); // Start timer

                // Hold final board after performing Hill Climbing algorithm
                char[][] test = steepestAscent(generateBoard(boardSize), boardSize);

                // Increment counter and save board if solved
                if (getNumConflicts(test, boardSize) == 0) {
                    puzzleSolved++;
                    solved = test;
                }

                long endTime = System.nanoTime(); // End timer after solving puzzle

                // Add time taken to solve given puzzle to total time for given n
                totalTime = totalTime + (endTime - startTime);
                totalSteps += stepsTaken; // Increment total steps taken for given n
            }

            System.out.println("\nFinal Solved State:");

            // Print final configuration for solved board
            for (int r = 0; r < boardSize; r++) {
                for (int c = 0; c < boardSize; c++) {
                    System.out.print(solved[r][c] + " ");
                }
                System.out.println();
            }

            System.out.println("\nNumber of Conflicts: " + getNumConflicts(solved, boardSize));
            System.out.printf("\nAverage Running Time: %.4f ms\n", ((totalTime / 1000000.0) / 150));
            System.out.println("Average Steps Taken: " + (totalSteps / 150));
            System.out.println("Percentage of puzzles solved: " + puzzleSolved + "/150 = " + (((float)(puzzleSolved) / 150) * 100) + "%");

        }
        
        System.out.println("\n\n- Genetic Algorithm -");

        // Perform Genetic Algorithm for n = 8, 12, and 16
        for (int n = 8; n < 17; n += 4) {
            boardSize = n;
            int geneticSolved = 0; // Holds number of puzzles solved
            int numTests = 10; // Perform 10 tests on each n
            char[][] solved = new char[boardSize][boardSize];  // Holds solved board

            System.out.println("\nn = " + boardSize + ":");
            
            // Perform Genetic Algorithm on 10 boards
            for (int i = 0; i < numTests; i++) {
                // Hold final board after performing Genetic Algorithm
                char[][] test = geneticAlgorithm(boardSize);

                // Increment counter and save board if solved
                if (getNumConflicts(test, boardSize) == 0) {
                    geneticSolved++;
                    solved = test;
                }
            }

            System.out.println("\nFinal Solved State:");

            // Print final configuration for solved board
            for (int r = 0; r < boardSize; r++) {
                for (int c = 0; c < boardSize; c++) {
                    System.out.print(solved[r][c] + " ");
                }
                System.out.println();
            }

            System.out.println("\nNumber of Conflicts: " + getNumConflicts(solved, boardSize));
            System.out.print("Percentage of puzzles solved: " + geneticSolved + "/" + numTests + " = " + (((float)(geneticSolved) / numTests) * 100) + "%\n");
        }
    }
}