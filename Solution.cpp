
#include <span>
#include <array>
#include <queue>
#include <vector>
using namespace std;

class Solution {

    struct Step {
        int row{};
        int column{};
        Step(int row, int column) :row{ row }, column{ column } {}
    };

    inline static const array<int, 2>  UP = { -1, 0 };
    inline static const array<int, 2> RIGHT = { 0, 1 };
    inline static const array<int, 2> DOWN = { 1, 0 };
    inline static const array<int, 2> LEFT = { 0, -1 };

    inline static const array< array<int, 2>, 4> MOVES = { UP, RIGHT, DOWN, LEFT };

    static const int UP_BIT_STAMP = 1;
    static const int RIGHT_BIT_STAMP = 2;
    static const int DOWN_BIT_STAMP = 4;
    static const int LEFT_BIT_STAMP = 8;

    inline static const array<int, 4> MOVES_BIT_STAMP = { UP_BIT_STAMP, RIGHT_BIT_STAMP, DOWN_BIT_STAMP, LEFT_BIT_STAMP };

    static const int NOT_POSSIBLE_TO_REACH_TARGET = -1;

    int rows{};
    int columns{};

public:
    int minStepsToTarget(vector<vector<int>>& matrix, vector<int>& target) {
        rows = matrix.size();
        columns = matrix[0].size();
        return findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target);
    }

private:
    int findMinStepsFromAvailableEntrancesInMatrixToTargetCell(span<vector<int>> matrix, span<const int> target) {
        vector<vector<bool>> visited(rows, vector<bool>(columns));
        queue<Step> queue = createQueue(matrix, visited);
        int stepsFromStart = 1;

        while (!queue.empty()) {

            int currentRoundSize = queue.size();
            while (currentRoundSize > 0) {
                Step current = queue.front();
                queue.pop();
                if (current.row == target[0] && current.column == target[1]) {
                    return stepsFromStart;
                }

                for (int i = 0; i < MOVES.size(); ++i) {
                    if ((matrix[current.row][current.column] & MOVES_BIT_STAMP[i]) != MOVES_BIT_STAMP[i]) {
                        continue;
                    }

                    int nextRow = current.row + MOVES[i][0];
                    int nextColumn = current.column + MOVES[i][1];
                    if (visited[nextRow][nextColumn]) {
                        continue;
                    }
                    queue.emplace(nextRow, nextColumn);
                    visited[nextRow][nextColumn] = true;
                }
                --currentRoundSize;
            }
                ++stepsFromStart;
        }

        return NOT_POSSIBLE_TO_REACH_TARGET;
    }

    queue<Step> createQueue(span<vector<int>> matrix, span<vector<bool>> visited) {
        queue<Step> queue;

        int firstRow = 0;
        int lastRow = rows - 1;
        for (int column = 0; column < columns; ++column) {
            if (isOpenSide(matrix[firstRow][column], UP_BIT_STAMP)) {
                queue.emplace(firstRow, column);
                visited[firstRow][column] = true;
                matrix[firstRow][column] = closeSideOpenTowardsOuside(matrix[firstRow][column], UP_BIT_STAMP);
            }
            if (isOpenSide(matrix[lastRow][column], DOWN_BIT_STAMP)) {
                queue.emplace(lastRow, column);
                visited[lastRow][column] = true;
                matrix[lastRow][column] = closeSideOpenTowardsOuside(matrix[lastRow][column], DOWN_BIT_STAMP);
            }
        }

        int firstColumn = 0;
        int lastColumn = columns - 1;
        for (int row = 0; row < rows; ++row) {
            if (isOpenSide(matrix[row][firstColumn], LEFT_BIT_STAMP)) {
                queue.emplace(row, firstColumn);
                visited[row][firstColumn] = true;
                matrix[row][firstColumn] = closeSideOpenTowardsOuside(matrix[row][firstColumn], LEFT_BIT_STAMP);
            }
            if (isOpenSide(matrix[row][lastColumn], RIGHT_BIT_STAMP)) {
                queue.emplace(row, lastColumn);
                visited[row][lastColumn] = true;
                matrix[row][lastColumn] = closeSideOpenTowardsOuside(matrix[row][lastColumn], RIGHT_BIT_STAMP);
            }
        }

        return queue;
    }

    bool isOpenSide(int openSidesBitStamp, int sideBitStamp) {
        return (openSidesBitStamp & sideBitStamp) == sideBitStamp;
    }

    /*
    Rationale for implementing method 'closeSideOpenTowardsOuside':
    To avoid checking whether the next step is in the boundary,
    the side that is open to the boundary is simply closed.
     */
    int closeSideOpenTowardsOuside(int openSidesBitStamp, int sideBitStamp) {
        return openSidesBitStamp ^ sideBitStamp;
    }
};
