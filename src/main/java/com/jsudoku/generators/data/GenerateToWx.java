package com.jsudoku.generators.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;

public class GenerateToWx {

    public static void main(String[] args) {

        int max = 2;

        Generator gen = new Generator();
        ArrayList<Symmetry> symmetries = new ArrayList<>();
        symmetries.add(Symmetry.Orthogonal);
        symmetries.add(Symmetry.BiDiagonal);
        symmetries.add(Symmetry.Rotational180);
        symmetries.add(Symmetry.Rotational90);
        symmetries.add(Symmetry.Full);

        StringBuilder problem = new StringBuilder();
        StringBuilder solution = new StringBuilder();


        for (int index = 0; index < max; index++) {

            Grid grid = gen.generate(symmetries, 1.0, 2.0);

            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double difficulty = solver.getDifficulty();
            problem.append("第 " + (index + 1) + "题\t难度：" + difficulty + " ");
            problem.append(toNumberString(grid));
            problem.append("\n ");

            solver.solve(null);

            solution.append("第" + (index + 1) + "题答案 ");
            solution.append(toNumberString(grid));
            solution.append("\n");

        }
        System.out.println(problem.toString());
        System.out.println(solution.toString());
        System.out.println("done.");

    }


    public static String toNumberString(Grid grid) {

        StringBuilder htmlTable = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            StringBuilder tmp = new StringBuilder();
            for (int j = 0; j < 9; j++) {
                int value = grid.getCellValue(i, j);

                tmp.append(value);

            }
            //System.out.println(tmp.toString());
            htmlTable.append(tmp);
        }

        return htmlTable.toString();
    }
}
