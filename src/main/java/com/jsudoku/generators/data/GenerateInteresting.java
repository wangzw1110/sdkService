package com.jsudoku.generators.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.tool.MyGenerator;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GenerateInteresting {


    public static void main(String[] args) {

        int max = 1;
        int interestingLevel = 6;
        GenerateInteresting gi = new GenerateInteresting();
        gi.genInteresting(max, interestingLevel);;
    }
    public void genInteresting(int max, int interestingLevel){
       // RuleSettings.settings();

        MyGenerator gen = new MyGenerator();

        Map<String, Object> resultMap = new HashMap<>();

        for (int index = 0; index < max; index++) {

            Grid grid = gen.generate(interestingLevel);
            System.out.println(grid.toSingleString());
            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double diff = solver.analyseDifficulty(0,9);
            solver.solve(null);

            System.out.println(grid.toSingleString() +"\tDiff:"+diff);

        }
        System.out.println("done.");


        // 创建 ObjectMapper 对象
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // 将 Map 或数组转换为 JSON 字符串
            String jsonString = objectMapper.writeValueAsString(resultMap);
            System.out.println(jsonString);
        } catch (
                JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}
