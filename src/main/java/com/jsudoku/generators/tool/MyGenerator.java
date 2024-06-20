/*
 * Project: Sudoku Explainer
 * Copyright (C) 2006-2007 Nicolas Juillerat
 * Available under the terms of the Lesser General Public License (LGPL)
 */
package com.jsudoku.generators.tool;

import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Point;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;
import diuf.sudoku.solver.checks.BruteForceAnalysis;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class MyGenerator{

    private final BruteForceAnalysis analyser = new BruteForceAnalysis(true);

    private final MyEvaluator evaluator = new MyEvaluator();
    private boolean isInterrupted = false;

    private int interestingLevel =0;

    /**
     * Generate a Sudoku grid matching the given parameters.
     * <p>
     * Depending on the given parameters, the generation can take very
     * long. The implementation actually repeatedly generates random
     * grids with the given symmetries until the difficulty is between
     * the given bounds.
     *
     * @return the generated grid
     */
    public Grid generate(int interestingLevel) {
        this.interestingLevel = interestingLevel;

        Random random = new Random();
        while (true) {
            Grid grid = generate(random, Symmetry.None);

            if (isInterrupted)
                return null;

            // Analyse difficulty
            Grid copy = new Grid();
            grid.copyTo(copy);
            Solver solver = new Solver(copy);
            solver.rebuildPotentialValues();
            double difficulty = solver.analyseDifficulty(3, 7);
            if (difficulty > 5.1)
               continue;
            int interes = evaluator.evaluateByName(grid);

            if(interes >= interestingLevel)
                return grid;

            if (isInterrupted)
                return null;

        }
    }

    /**
     * Generate a random grid with the given symmetry
     * @param rnd the random gene
     * @param symmetry the symmetry type
     * @return the generated grid
     */
    public Grid generate(Random rnd, Symmetry symmetry) {

        // Build the solution
        Grid grid = new Grid();
        boolean result = analyser.solveRandom(grid, rnd);
        assert result;
        Grid solution = new Grid();
        grid.copyTo(solution);

        // Build running indexes
        int[] indexes = new int[81];
        for (int i = 0; i < indexes.length; i++)
            indexes[i] = i;
        // Shuffle
        for (int i = 0; i < 81; i++) {
            int p1 = rnd.nextInt(81);
            int p2 = rnd.nextInt(81);
            int temp = indexes[p1];
            indexes[p1] = indexes[p2];
            indexes[p2] = temp;
        }

        // Randomly remove clues
        boolean isSuccess = true;
        while (isSuccess) {
            // Choose a random cell to clear
            int index = rnd.nextInt(81);
            int countDown = 81; // Number of cells
            isSuccess = false;
            do {
                // Build symmetric points list
                int y = indexes[index] / 9;
                int x = indexes[index] % 9;
                Point[] points = symmetry.getPoints(x, y);

                // Remove cells
                boolean cellRemoved = false;
                for (Point p : points) {
                    Cell cell = grid.getCell(p.x, p.y);
                    if (cell.getValue() != 0) {
                        cell.setValue(0);
                        cellRemoved = true;
                    }
                }
                if (cellRemoved) {
                    // Test if the Sudoku still has an unique solution
                    int state = analyser.getCountSolutions(grid);
                    if (state == 1) {
                        // Cells successfully removed: still a unique solution
                        isSuccess = true;
                    } else if (state == 0) {
                        assert false : "Invalid grid";
                    } else {
                        // Failed. Put the cells back and try with next cell
                        for (Point p : points)
                            grid.setCellValue(p.x, p.y, solution.getCellValue(p.x, p.y));
                    }
                }
                index = (index + 1) % 81; // Next index (indexing scrambled array of indexes)
                countDown--;
            } while (!isSuccess && countDown > 0);
        }
        return grid;
    }

    public void interrupt() {
        this.isInterrupted = true;
    }

}
