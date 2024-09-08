package com.jsudoku.generators.puzzle;

import com.jsudoku.generators.HtmlFileOutputer;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.solver.DirectHint;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;

import java.util.HashMap;
import java.util.List;

/**
 * 最简单路径下，每种hint用到了几次
 */
public class JudgePuzzleInteresting {
    private static final String FILE_PATH = "/Users/williamw/Documents/Sudoku/solutions/";
    private static final String FILE_NAME = "solutionText.html";

    static int totalCnt = 0;
    SdkUtils utils = new SdkUtils();


    Grid grid = new Grid();

    int hardcore = 6;

    public double getMinDiff() {
        return minDiff;
    }

    public void setMinDiff(double minDiff) {
        this.minDiff = minDiff;
    }

    double minDiff = 2;

    public double getMaxDiff() {
        return maxDiff;
    }

    public void setMaxDiff(double maxDiff) {
        this.maxDiff = maxDiff;
    }

    double maxDiff = 6;
    HtmlFileOutputer output = new HtmlFileOutputer(FILE_PATH, FILE_NAME);
    static String testString = "056000800000001000700540000003009508000030720008004906100490000000006000084000300";
    static String testString1 = "503000401000000000008000200400819002010504060080070050020040010000050000900703006";
    static String testString2 = "780030000405000002610000000800000007000020900000009610000180000007400060200097000";

    public static void main(String[] args) {
        JudgePuzzleInteresting judge = new JudgePuzzleInteresting();

        int interestingLevel = judge.judge(testString2, true);
        System.out.println("interesting level " + interestingLevel);
    }

    public Grid generateInteresting(int level, boolean log) {

        Generator gen = new Generator();

        int interesting = level - 1;
        while (interesting <= level) {
            Grid grid = gen.generate(utils.getSymmetries(), minDiff, maxDiff);
            this.grid = new Grid();
            grid.copyTo(this.grid);
            interesting = judge(grid, false);

        }

        return grid;
    }

    public int judge(String s, boolean log) {
        return judge(utils.parseString(s), log);
    }

    public int judge(Grid grid, boolean log) {
        if (log) {
            System.out.println("\n======= Judge Begin After Total Count "+totalCnt+"=======");
            System.out.println(grid.toSingleString());
        }
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();
        HashMap<String, Integer> result = new HashMap<>();
        int directCnt = 0, indirectCnt = 0;
        double difficulty = 0;
        while (!solver.isSolved()) {
            List<Hint> hits = solver.getAllHints(null);
            if (difficulty < solver.getDifficulty()) {
                difficulty = solver.getDifficulty();
            }
            if (hits.isEmpty()) {
                System.out.println("*** no hint ***");
                break;
            }

            Hint hint = hits.get(0);
            //System.out.println("============= STEP "+index+" =============");
            for (Hint hit : hits) {
                hint = utils.theEasyOne(hint, hit);
            }

            String hintname = hint.getName();
            //String hintclass =hint.getClass().toString(); ;//.getName();
            //String hintname=hintclass.replaceAll("class diuf.sudoku.solver.rules.","").replaceAll("Hint","");
            if (result.get(hintname) == null) {
                result.put(hintname, 1);
            } else {
                int cnt = result.get(hintname);
                cnt++;
                result.put(hintname, cnt);
                ;
            }

            if (hint instanceof DirectHint) {
                directCnt++;
            } else {
                indirectCnt++;
            }
            hint.apply();

        }// is Solved;

        if (log) {
            for (String key : result.keySet()) {
                System.out.println(key + ": " + result.get(key));
            }

            System.out.println(grid.toSingleString());
            System.out.println("Direct: " + directCnt + ", Indirect:" + indirectCnt);
            System.out.println("difficulty: " + difficulty);
        } else {
            System.out.print(".");
            totalCnt++;
            if(totalCnt%100==0){
                System.out.println("\n");
            }
        }

        // output.output2File();
        if(hardcore > 0 )
            return indirectCnt - (directCnt / hardcore);
        else
            return indirectCnt;
    }


    public int getHardcore() {
        return hardcore;
    }

    public void setHardcore(int hardcore) {
        this.hardcore = hardcore;
    }

    public Grid getGrid() {
        return grid;
    }

    public void setGrid(Grid grid) {
        this.grid = grid;
    }
}
