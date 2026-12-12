
package main
import "container/list"

type Step struct {
    row    int
    column int
}

var UP = [2]int{-1, 0}
var RIGHT = [2]int{0, 1}
var DOWN = [2]int{1, 0}
var LEFT = [2]int{0, -1}

var MOVES = [4][2]int{UP, RIGHT, DOWN, LEFT}

var UP_BIT_STAMP = 1
var RIGHT_BIT_STAMP = 2
var DOWN_BIT_STAMP = 4
var LEFT_BIT_STAMP = 8

var MOVES_BIT_STAMP = [4]int{UP_BIT_STAMP, RIGHT_BIT_STAMP, DOWN_BIT_STAMP, LEFT_BIT_STAMP}

var NOT_POSSIBLE_TO_REACH_TARGET = -1

var rows int
var columns int

func minStepsToTarget(matrix [][]int, target []int) int {
    rows = len(matrix)
    columns = len(matrix[0])
    return findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target)
}

func findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix [][]int, target []int) int {
    visited := make([][]bool, rows)
    for row := range rows {
        visited[row] = make([]bool, columns)
    }

    var queue *list.List = createQueue(matrix, visited)
    var stepsFromStart = 1

    for queue.Len() > 0 {

        currentRoundSize := queue.Len()
        for currentRoundSize > 0 {
            current := queue.Front().Value.(Step) 
            queue.Remove(queue.Front())
            if current.row == target[0] && current.column == target[1] {
                return stepsFromStart
            }

            for i := range MOVES {
                if (matrix[current.row][current.column] & MOVES_BIT_STAMP[i]) != MOVES_BIT_STAMP[i] {
                    continue
                }

                nextRow := current.row + MOVES[i][0]
                nextColumn := current.column + MOVES[i][1]
                if visited[nextRow][nextColumn] {
                    continue
                }
                queue.PushBack(Step{nextRow, nextColumn})
                visited[nextRow][nextColumn] = true
            }
            currentRoundSize--
        }
        stepsFromStart++
    }

    return NOT_POSSIBLE_TO_REACH_TARGET
}

func createQueue(matrix [][]int, visited [][]bool) *list.List {
    queue := list.New()

    firstRow := 0
    lastRow := rows - 1
    for column := range columns {
        if isOpenSide(matrix[firstRow][column], UP_BIT_STAMP) {
            queue.PushBack(Step{firstRow, column})
            visited[firstRow][column] = true
            matrix[firstRow][column] = closeSideOpenTowardsOuside(matrix[firstRow][column], UP_BIT_STAMP)
        }
        if isOpenSide(matrix[lastRow][column], DOWN_BIT_STAMP) {
            queue.PushBack(Step{lastRow, column})
            visited[lastRow][column] = true
            matrix[lastRow][column] = closeSideOpenTowardsOuside(matrix[lastRow][column], DOWN_BIT_STAMP)
        }
    }

    firstColumn := 0
    lastColumn := columns - 1
    for row := range rows {
        if isOpenSide(matrix[row][firstColumn], LEFT_BIT_STAMP) {
            queue.PushBack(Step{row, firstColumn})
            visited[row][firstColumn] = true
            matrix[row][firstColumn] = closeSideOpenTowardsOuside(matrix[row][firstColumn], LEFT_BIT_STAMP)
        }
        if isOpenSide(matrix[row][lastColumn], RIGHT_BIT_STAMP) {
            queue.PushBack(Step{row, lastColumn})
            visited[row][lastColumn] = true
            matrix[row][lastColumn] = closeSideOpenTowardsOuside(matrix[row][lastColumn], RIGHT_BIT_STAMP)
        }
    }

    return queue
}

func isOpenSide(openSidesBitStamp int, sideBitStamp int) bool {
    return (openSidesBitStamp & sideBitStamp) == sideBitStamp
}

/*
Rationale for implementing method 'closeSideOpenTowardsOuside':
To avoid checking whether the next step is in the boundary,
the side that is open to the boundary is simply closed.
 */
func closeSideOpenTowardsOuside(openSidesBitStamp int, sideBitStamp int) int {
    return openSidesBitStamp ^ sideBitStamp
}
