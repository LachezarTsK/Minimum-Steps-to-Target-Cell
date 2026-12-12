
// const {Queue} = require('@datastructures-js/queue');
/*
 Queue is internally included in the solution file on leetcode.
 When running the code on leetcode it should stay commented out. 
 It is mentioned here just for information about the external library 
 that is applied for this data structure.
 */

/**
 * @param {number[][]} matrix
 * @param {number[]} target
 * @return {number}
 */
var minStepsToTarget = function (matrix, target) {
    const util = new Util(matrix.length, matrix[0].length);
    util.rows = matrix.length;
    util.columns = matrix[0].length;
    return findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target, util);
};

/**
 * @param {number[][]} matrix
 * @param {number[]} target
 * @param {Util} util
 * @return {number}
 */
function findMinStepsFromAvailableEntrancesInMatrixToTargetCell(matrix, target, util) {
    const visited = Array.from(new Array(util.rows), () => new Array(util.columns).fill(false));
    const queue = createQueue(matrix, visited, util);
    let stepsFromStart = 1;


    while (!queue.isEmpty()) {

        let currentRoundSize = queue.size();
        while (currentRoundSize > 0) {
            const current = queue.dequeue();
            if (current.row === target[0] && current.column === target[1]) {
                return stepsFromStart;
            }

            for (let i = 0; i < Util.MOVES.length; ++i) {
                if ((matrix[current.row][current.column] & Util.MOVES_BIT_STAMP[i]) !== Util.MOVES_BIT_STAMP[i]) {
                    continue;
                }

                const nextRow = current.row + Util.MOVES[i][0];
                const nextColumn = current.column + Util.MOVES[i][1];
                if (visited[nextRow][nextColumn]) {
                    continue;
                }
                queue.enqueue(new Step(nextRow, nextColumn));
                visited[nextRow][nextColumn] = true;
            }
            --currentRoundSize;
        }
        ++stepsFromStart;
    }

    return Util.NOT_POSSIBLE_TO_REACH_TARGET;
}

/**
 * @param {number[][]} matrix
 * @param {boolean[]} visited
 * @param {Util} util 
 * @return {Queue<Step>}
 */
function createQueue(matrix, visited, util) {
    // Queue<Step> 
    const queue = new Queue();

    let firstRow = 0;
    let lastRow = util.rows - 1;
    for (let column = 0; column < util.columns; ++column) {
        if (isOpenSide(matrix[firstRow][column], Util.UP_BIT_STAMP)) {
            queue.enqueue(new Step(firstRow, column));
            visited[firstRow][column] = true;
            matrix[firstRow][column] = closeSideOpenTowardsOuside(matrix[firstRow][column], Util.UP_BIT_STAMP);
        }
        if (isOpenSide(matrix[lastRow][column], Util.DOWN_BIT_STAMP)) {
            queue.enqueue(new Step(lastRow, column));
            visited[lastRow][column] = true;
            matrix[lastRow][column] = closeSideOpenTowardsOuside(matrix[lastRow][column], Util.DOWN_BIT_STAMP);
        }
    }

    let firstColumn = 0;
    let lastColumn = util.columns - 1;
    for (let row = 0; row < util.rows; ++row) {
        if (isOpenSide(matrix[row][firstColumn], Util.LEFT_BIT_STAMP)) {
            queue.enqueue(new Step(row, firstColumn));
            visited[row][firstColumn] = true;
            matrix[row][firstColumn] = closeSideOpenTowardsOuside(matrix[row][firstColumn], Util.LEFT_BIT_STAMP);
        }
        if (isOpenSide(matrix[row][lastColumn], Util.RIGHT_BIT_STAMP)) {
            queue.enqueue(new Step(row, lastColumn));
            visited[row][lastColumn] = true;
            matrix[row][lastColumn] = closeSideOpenTowardsOuside(matrix[row][lastColumn], Util.RIGHT_BIT_STAMP);
        }
    }

    return queue;
}

/**
 * @param {number} openSidesBitStamp
 * @param {number} sideBitStamp
 * @return {boolean}
 */
function isOpenSide(openSidesBitStamp, sideBitStamp) {
    return (openSidesBitStamp & sideBitStamp) === sideBitStamp;
}

/*
 Rationale for implementing method 'closeSideOpenTowardsOuside':
 To avoid checking whether the next step is in the boundary,
 the side that is open to the boundary is simply closed.
 */
/**
 * @param {number} openSidesBitStamp
 * @param {number} sideBitStamp
 * @return {number}
 */
function closeSideOpenTowardsOuside(openSidesBitStamp, sideBitStamp) {
    return openSidesBitStamp ^ sideBitStamp;
}

class Util {

    static UP = [-1, 0];
    static RIGHT = [0, 1];
    static DOWN = [1, 0];
    static LEFT = [0, -1];

    static MOVES = [Util.UP, Util.RIGHT, Util.DOWN, Util.LEFT];

    static UP_BIT_STAMP = 1;
    static RIGHT_BIT_STAMP = 2;
    static DOWN_BIT_STAMP = 4;
    static LEFT_BIT_STAMP = 8;

    static MOVES_BIT_STAMP = [Util.UP_BIT_STAMP, Util.RIGHT_BIT_STAMP, Util.DOWN_BIT_STAMP, Util.LEFT_BIT_STAMP];

    static NOT_POSSIBLE_TO_REACH_TARGET = -1;

    /**
     * @param {number} rows
     * @param {number} columns
     */
    constructor(rows, columns) {
        this.rows = rows;
        this.columns = columns;
    }
}

class Step {

    /**
     * @param {number} row
     * @param {number} column
     */
    constructor(row, column) {
        this.row = row;
        this.column = column;
    }
}
