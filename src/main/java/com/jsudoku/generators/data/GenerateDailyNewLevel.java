package com.jsudoku.generators.data;

import com.jsudoku.generators.Const;
import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.time.LocalDate;
import java.util.*;

public class GenerateDailyNewLevel {

    public static void main(String[] args) {
        GenerateDailyNewLevel g = new GenerateDailyNewLevel();

        //g.symmetries();
        g.generate();

    }

    private List<Symmetry> symmetries = new ArrayList<>();

    SdkUtils utils = new SdkUtils();
    int milestone = 20240900;
    int miles2023 = 20240100;
    String year = "2024";

    private void symmetriesFull() {
        symmetries = new ArrayList<>();
        symmetries.add(Symmetry.Full);
//        symmetries.add(Symmetry.Horizontal);
//        symmetries.add(Symmetry.Vertical);
//        symmetries.add(Symmetry.Full);
        //RuleSettings.settings();
    }

    private void symmetriesNone() {
        symmetries.clear();
        symmetries.add(Symmetry.None);
        //RuleSettings.settings();
    }

    public void generate() {

        String diff = "";

        //String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/puzzle.dat";

        String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/PuzzleDatas."+year;

        Map realresult = utils.readFromJsonFile(filepath +".js");

        int couting = 1;
        for (Object k : realresult.keySet()) {
            System.out.println("========== GO. "+couting++);
            String dateKey = k.toString();

            Map dateMap = (Map) realresult.get(k);


            //Map puz = utils.generateMap(problem, solution, Const.level.supereaasy, dateKey);

            Generator gen = new Generator();

            int number = Integer.parseInt(dateKey);

            if (number > milestone || number<miles2023) {

                this.symmetriesFull();
                RuleSettings.settings(true);
                Grid grid = gen.generate(symmetries, 1.0, 1.5);
                Solver solver = new Solver(grid);
                solver.rebuildPotentialValues();
                String gridString = grid.toSingleString();
                solver.solve(null);
                String answer = grid.toSingleString();
                solver.solve(null);

                diff = "简单";
                Map problem = getMap(dateKey, gridString, answer, diff);

                Map newdatemap = new HashMap();

//                    HashMap e = ((HashMap)easy);
//                    for(Object kk : e.keySet()){
//                        System.out.println(kk+", "+ e.get(kk) );
//                    }
                newdatemap.put("medium",  getLinkedHashMap(dateMap,"easy","普通"));
                newdatemap.put("hard",  getLinkedHashMap(dateMap,"medium","困难"));
                newdatemap.put("master",  getLinkedHashMap(dateMap,"hard","大师"));
                newdatemap.put("easy", problem);

                realresult.put(dateKey, newdatemap);

                System.out.println("generate done. "+dateKey+"-"+ diff);

            } else {

                this.symmetriesNone();
                RuleSettings.settings(false);

                Grid grid = gen.generate(symmetries, 4.0, 8);
                Solver solver = new Solver(grid);
                solver.rebuildPotentialValues();
                String gridString = grid.toSingleString();
                solver.solve(null);
                String answer = grid.toSingleString();

                diff = "大师";
                Map problem = getMap(dateKey, gridString, answer, diff);
                solver.solve(null);

                Map newdatemap = new HashMap();
                newdatemap.putAll(dateMap);
                newdatemap.put("master", problem);

                realresult.put(dateKey, newdatemap);

                System.out.println("generate done. "+dateKey+"-"+ diff);
            }
        }

        utils.output2JSONFile(realresult, filepath + ".output.json", year);
    }

    private static LinkedHashMap getLinkedHashMap(Map dateMap,String oldlevel, String newlevel) {
        LinkedHashMap mmap = (LinkedHashMap) dateMap.get(oldlevel);
        mmap.put("difficulty",newlevel);
        return mmap;
    }

    private Map getMap(String dateKey, String gridString, String answer, String diff) {
        Map problem = new HashMap();
        problem.put("date", utils.getDateString(dateKey));
        problem.put("grid", gridString);
        problem.put("difficulty", diff);
        problem.put("answer", answer);
        return problem;
    }


}
