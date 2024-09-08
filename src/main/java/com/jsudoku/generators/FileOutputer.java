package com.jsudoku.generators;

import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;

public interface FileOutputer {
    void print(Grid grid, Grid initGrid, Hint hint);

    void print(Grid grid, Grid initGrid);

    void print(String str);

    void output2File();
}
