package com.jsudoku.generators.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.tool.MyGenerator;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GenerateInteresting {

    SdkUtils utils = new SdkUtils();

    String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/insteresting.json";

    public static void main(String[] args) {

        int max = 1;
        int interestingLevel = 6;
        GenerateInteresting gi = new GenerateInteresting();
        gi.genInteresting(max, interestingLevel);
        ;
    }

    public void genInteresting(int max, int interestingLevel) {
        RuleSettings.settings();

        MyGenerator gen = new MyGenerator();

        Map<String, Object> resultMap = new HashMap<>();

        for (int index = 0; index < max; index++) {

            Grid grid = gen.generate(interestingLevel);
            System.out.println(grid.toSingleString());
            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double diff = solver.analyseDifficulty(0, 9);
            solver.solve(null);

            System.out.println(grid.toSingleString() + "\tDiff:" + diff);

        }

        utils.output2JSONFile(resultMap, filepath);
        System.out.println("done. ");


    }
}
