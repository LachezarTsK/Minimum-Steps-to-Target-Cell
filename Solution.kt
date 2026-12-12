
class Solution {

    private data class Step(val row: Int, val column: Int) {}

    private companion object {
        val UP = intArrayOf(-1, 0)
        val RIGHT = intArrayOf(0, 1)
        val DOWN = intArrayOf(1, 0)
        val LEFT = intArrayOf(0, -1)

        val MOVES = arrayOf(UP, RIGHT, DOWN, LEFT)

        val UP_BIT_STAMP = 1
        val RIGHT_BIT_STAMP = 2
        val DOWN_BIT_STAMP = 4
        val LEFT_BIT_STAMP = 8

        val MOVES_BIT_STAMP = intArrayOf(UP_BIT_STAMP, RIGHT_BIT_STAMP, DOWN_BIT_STAMP, LEFT_BIT_STAMP)

        val NOT_POSSIBLE_TO_REACH_TARGET = -1
    }

    private var rows = 0
    private var columns = 0

    fun minStepsToTarget(matrix: Array<IntArray>, target: IntArray): Int {
        rows = matrix.size
        columns = matrix[0].size
        return findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target)
    }

    private fun findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix: Array<IntArray>, target: IntArray): Int {
        val visited = Array<BooleanArray>(rows) { BooleanArray(columns) }
        val queue = createQueue(matrix, visited)
        var stepsFromStart = 1

        while (!queue.isEmpty()) {

            var currentRoundSize = queue.size
            while (currentRoundSize > 0) {
                val current = queue.removeFirst()
                if (current.row == target[0] && current.column == target[1]) {
                    return stepsFromStart
                }

                for (i in MOVES.indices) {
                    if ((matrix[current.row][current.column] and MOVES_BIT_STAMP[i]) != MOVES_BIT_STAMP[i]) {
                        continue
                    }

                    val nextRow = current.row + MOVES[i][0]
                    val nextColumn = current.column + MOVES[i][1]
                    if (visited[nextRow][nextColumn]) {
                        continue
                    }
                    queue.add(Step(nextRow, nextColumn))
                    visited[nextRow][nextColumn] = true
                }
                --currentRoundSize
            }
            ++stepsFromStart
        }

        return NOT_POSSIBLE_TO_REACH_TARGET
    }

    private fun createQueue(matrix: Array<IntArray>, visited: Array<BooleanArray>): MutableList<Step> {
        val queue = mutableListOf<Step>()

        var firstRow = 0
        var lastRow = rows - 1
        for (column in 0..<columns) {
            if (isOpenSide(matrix[firstRow][column], UP_BIT_STAMP)) {
                queue.add(Step(firstRow, column))
                visited[firstRow][column] = true
                matrix[firstRow][column] = closeSideOpenTowardsOuside(matrix[firstRow][column], UP_BIT_STAMP)
            }
            if (isOpenSide(matrix[lastRow][column], DOWN_BIT_STAMP)) {
                queue.add(Step(lastRow, column))
                visited[lastRow][column] = true
                matrix[lastRow][column] = closeSideOpenTowardsOuside(matrix[lastRow][column], DOWN_BIT_STAMP)
            }
        }

        var firstColumn = 0
        var lastColumn = columns - 1
        for (row in 0..<rows) {
            if (isOpenSide(matrix[row][firstColumn], LEFT_BIT_STAMP)) {
                queue.add(Step(row, firstColumn))
                visited[row][firstColumn] = true
                matrix[row][firstColumn] = closeSideOpenTowardsOuside(matrix[row][firstColumn], LEFT_BIT_STAMP)
            }
            if (isOpenSide(matrix[row][lastColumn], RIGHT_BIT_STAMP)) {
                queue.add(Step(row, lastColumn))
                visited[row][lastColumn] = true
                matrix[row][lastColumn] = closeSideOpenTowardsOuside(matrix[row][lastColumn], RIGHT_BIT_STAMP)
            }
        }

        return queue
    }

    private fun isOpenSide(openSidesBitStamp: Int, sideBitStamp: Int): Boolean {
        return (openSidesBitStamp and sideBitStamp) == sideBitStamp
    }

    /*
    Rationale for implementing method 'closeSideOpenTowardsOuside':
    To avoid checking whether the next step is in the boundary,
    the side that is open to the boundary is simply closed.
     */
    private fun closeSideOpenTowardsOuside(openSidesBitStamp: Int, sideBitStamp: Int): Int {
        return openSidesBitStamp xor sideBitStamp
    }
}
