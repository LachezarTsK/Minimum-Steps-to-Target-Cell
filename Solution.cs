
using System;
using System.Collections.Generic;

public class Solution
{
    private record Step(int row, int column) { }

    private static readonly int[] UP = { -1, 0 };
    private static readonly int[] RIGHT = { 0, 1 };
    private static readonly int[] DOWN = { 1, 0 };
    private static readonly int[] LEFT = { 0, -1 };

    private static readonly int[][] MOVES = { UP, RIGHT, DOWN, LEFT };

    private static readonly int UP_BIT_STAMP = 1;
    private static readonly int RIGHT_BIT_STAMP = 2;
    private static readonly int DOWN_BIT_STAMP = 4;
    private static readonly int LEFT_BIT_STAMP = 8;

    private static readonly int[] MOVES_BIT_STAMP = { UP_BIT_STAMP, RIGHT_BIT_STAMP, DOWN_BIT_STAMP, LEFT_BIT_STAMP };

    private static readonly int NOT_POSSIBLE_TO_REACH_TARGET = -1;

    private int rows;
    private int columns;

    public int MinStepsToTarget(int[][] matrix, int[] target)
    {
        rows = matrix.Length;
        columns = matrix[0].Length;
        return FindMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target);
    }

    private int FindMinStepsFromAvailableEntrancesInMatrixToTargetCell(int[][] matrix, int[] target)
    {
        bool[,] visited = new bool[rows, columns];
        Queue<Step> queue = CreateQueue(matrix, visited);
        int stepsFromStart = 1;

        while (queue.Count > 0)
        {

            int currentRoundSize = queue.Count;
            while (currentRoundSize > 0)
            {
                Step current = queue.Dequeue();
                if (current.row == target[0] && current.column == target[1])
                {
                    return stepsFromStart;
                }

                for (int i = 0; i < MOVES.Length; ++i)
                {
                    if ((matrix[current.row][current.column] & MOVES_BIT_STAMP[i]) != MOVES_BIT_STAMP[i])
                    {
                        continue;
                    }

                    int nextRow = current.row + MOVES[i][0];
                    int nextColumn = current.column + MOVES[i][1];
                    if (visited[nextRow, nextColumn])
                    {
                        continue;
                    }
                    queue.Enqueue(new Step(nextRow, nextColumn));
                    visited[nextRow, nextColumn] = true;
                }
                --currentRoundSize;
            }
            ++stepsFromStart;
        }

        return NOT_POSSIBLE_TO_REACH_TARGET;
    }

    private Queue<Step> CreateQueue(int[][] matrix, bool[,] visited)
    {
        Queue<Step> queue = new Queue<Step>();

        int firstRow = 0;
        int lastRow = rows - 1;
        for (int column = 0; column < columns; ++column)
        {
            if (IsOpenSide(matrix[firstRow][column], UP_BIT_STAMP))
            {
                queue.Enqueue(new Step(firstRow, column));
                visited[firstRow, column] = true;
                matrix[firstRow][column] = CloseSideOpenTowardsOuside(matrix[firstRow][column], UP_BIT_STAMP);
            }
            if (IsOpenSide(matrix[lastRow][column], DOWN_BIT_STAMP))
            {
                queue.Enqueue(new Step(lastRow, column));
                visited[lastRow, column] = true;
                matrix[lastRow][column] = CloseSideOpenTowardsOuside(matrix[lastRow][column], DOWN_BIT_STAMP);
            }
        }

        int firstColumn = 0;
        int lastColumn = columns - 1;
        for (int row = 0; row < rows; ++row)
        {
            if (IsOpenSide(matrix[row][firstColumn], LEFT_BIT_STAMP))
            {
                queue.Enqueue(new Step(row, firstColumn));
                visited[row, firstColumn] = true;
                matrix[row][firstColumn] = CloseSideOpenTowardsOuside(matrix[row][firstColumn], LEFT_BIT_STAMP);
            }
            if (IsOpenSide(matrix[row][lastColumn], RIGHT_BIT_STAMP))
            {
                queue.Enqueue(new Step(row, lastColumn));
                visited[row, lastColumn] = true;
                matrix[row][lastColumn] = CloseSideOpenTowardsOuside(matrix[row][lastColumn], RIGHT_BIT_STAMP);
            }
        }

        return queue;
    }

    private bool IsOpenSide(int openSidesBitStamp, int sideBitStamp)
    {
        return (openSidesBitStamp & sideBitStamp) == sideBitStamp;
    }

    /*
    Rationale for implementing method 'closeSideOpenTowardsOuside':
    To avoid checking whether the next step is in the boundary,
    the side that is open to the boundary is simply closed.
     */
    private int CloseSideOpenTowardsOuside(int openSidesBitStamp, int sideBitStamp)
    {
        return openSidesBitStamp ^ sideBitStamp;
    }
}
