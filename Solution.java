
import java.util.LinkedList;
import java.util.Queue;

public class Solution {

    private record Step(int row, int column){}

    private static final int[] UP = {-1, 0};
    private static final int[] RIGHT = {0, 1};
    private static final int[] DOWN = {1, 0};
    private static final int[] LEFT = {0, -1};

    private static final int[][] MOVES = {UP, RIGHT, DOWN, LEFT};

    private static final int UP_BIT_STAMP = 1;
    private static final int RIGHT_BIT_STAMP = 2;
    private static final int DOWN_BIT_STAMP = 4;
    private static final int LEFT_BIT_STAMP = 8;

    private static final int[] MOVES_BIT_STAMP = {UP_BIT_STAMP, RIGHT_BIT_STAMP, DOWN_BIT_STAMP, LEFT_BIT_STAMP};

    private static final int NOT_POSSIBLE_TO_REACH_TARGET = -1;

    private int rows;
    private int columns;

    public int minStepsToTarget(int[][] matrix, int[] target) {
        rows = matrix.length;
        columns = matrix[0].length;
        return findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target);
    }

    private int findMinStepsFromAvailableEntrancesInMatrixToTargetCell(int[][] matrix, int[] target) {
        boolean[][] visited = new boolean[rows][columns];
        Queue<Step> queue = createQueue(matrix, visited);
        int stepsFromStart = 1;

        while (!queue.isEmpty()) {

            int currentRoundSize = queue.size();
            while (currentRoundSize > 0) {
                Step current = queue.poll();
                if (current.row == target[0] && current.column == target[1]) {
                    return stepsFromStart;
                }

                for (int i = 0; i < MOVES.length; ++i) {
                    if ((matrix[current.row][current.column] & MOVES_BIT_STAMP[i]) != MOVES_BIT_STAMP[i]) {
                        continue;
                    }

                    int nextRow = current.row + MOVES[i][0];
                    int nextColumn = current.column + MOVES[i][1];
                    if (visited[nextRow][nextColumn]) {
                        continue;
                    }
                    queue.add(new Step(nextRow, nextColumn));
                    visited[nextRow][nextColumn] = true;
                }
                --currentRoundSize;
            }
            ++stepsFromStart;
        }

        return NOT_POSSIBLE_TO_REACH_TARGET;
    }

    private Queue<Step> createQueue(int[][] matrix, boolean[][] visited) {
        Queue<Step> queue = new LinkedList<>();

        int firstRow = 0;
        int lastRow = rows - 1;
        for (int column = 0; column < columns; ++column) {
            if (isOpenSide(matrix[firstRow][column], UP_BIT_STAMP)) {
                queue.add(new Step(firstRow, column));
                visited[firstRow][column] = true;
                matrix[firstRow][column] = closeSideOpenTowardsOuside(matrix[firstRow][column], UP_BIT_STAMP);
            }
            if (isOpenSide(matrix[lastRow][column], DOWN_BIT_STAMP)) {
                queue.add(new Step(lastRow, column));
                visited[lastRow][column] = true;
                matrix[lastRow][column] = closeSideOpenTowardsOuside(matrix[lastRow][column], DOWN_BIT_STAMP);
            }
        }

        int firstColumn = 0;
        int lastColumn = columns - 1;
        for (int row = 0; row < rows; ++row) {
            if (isOpenSide(matrix[row][firstColumn], LEFT_BIT_STAMP)) {
                queue.add(new Step(row, firstColumn));
                visited[row][firstColumn] = true;
                matrix[row][firstColumn] = closeSideOpenTowardsOuside(matrix[row][firstColumn], LEFT_BIT_STAMP);
            }
            if (isOpenSide(matrix[row][lastColumn], RIGHT_BIT_STAMP)) {
                queue.add(new Step(row, lastColumn));
                visited[row][lastColumn] = true;
                matrix[row][lastColumn] = closeSideOpenTowardsOuside(matrix[row][lastColumn], RIGHT_BIT_STAMP);
            }
        }

        return queue;
    }

    private boolean isOpenSide(int openSidesBitStamp, int sideBitStamp) {
        return (openSidesBitStamp & sideBitStamp) == sideBitStamp;
    }

    /*
    Rationale for implementing method 'closeSideOpenTowardsOuside':
    To avoid checking whether the next step is in the boundary,
    the side that is open to the boundary is simply closed.
     */
    private int closeSideOpenTowardsOuside(int openSidesBitStamp, int sideBitStamp) {
        return openSidesBitStamp ^ sideBitStamp;
    }
}
