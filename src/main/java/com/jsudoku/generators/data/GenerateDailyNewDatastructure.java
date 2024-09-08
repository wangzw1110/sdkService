package com.jsudoku.generators.data;

import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.util.*;

public class GenerateDailyNewDatastructure {

    public static void main(String[] args) {
        GenerateDailyNewDatastructure g = new GenerateDailyNewDatastructure();

        //g.symmetries();
        g.generate();

    }

    //String[] diffs = {"简单", "普通", "困难", "大师"};
    String[] diffs = {"easy", "medium", "hard", "master"};


    SdkUtils utils = new SdkUtils();
    String year = "2023";


    public void generate() {


        //String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/puzzle.dat";

        String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/PuzzleDatas."+year;

        Map<String, ?> realresult = utils.readFromJsonFile(filepath + ".js");
        Map<String, Object> newresult = new HashMap<>();
        int couting = 1;
        for (Object k : realresult.keySet()) {
            String dateKey = String.valueOf(k);

            System.out.println("========== GO. " + dateKey + " " + couting++);

            ArrayList<String> problems = reformDataStructure((HashMap) realresult.get(dateKey));

            newresult.put(dateKey, problems);

            System.out.println("reform done. " + dateKey);
        }

        utils.output2JSONFile(newresult, filepath + ".output.json", year);
    }

    private ArrayList<String> reformDataStructure(Map dateMap) {


        ArrayList<String> problem = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            String levelKey = diffs[i];
            Map levelmap = (HashMap) dateMap.get(levelKey);

            problem.add(levelmap.get("grid").toString());
            problem.add(levelmap.get("answer").toString());
        }
        return problem;
    }


}
