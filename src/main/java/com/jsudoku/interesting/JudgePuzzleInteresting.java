package com.jsudoku.interesting;

import com.jsudoku.generators.HtmlFileOutputer;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.solver.DirectHint;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;

/**
 * 最简单路径下，每种hint用到了几次
 */
public class JudgePuzzleInteresting {

    static final String[] SPINNER = {"|", "/", "-", "\\"};
    static int spinerIter = 0;

    Logger logger = LoggerFactory.getLogger(this.getClass());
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
    static String testString2 = "000060800000002034900080607030709000045000000020605000200030509000004018000070400";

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
            logger.info("\n======= Judge Begin After Total Count "+totalCnt+"=======");
            logger.info(grid.toSingleString());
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
                logger.info("*** no hint ***");
                break;
            }

            Hint hint = hits.get(0);
            //logger.info("============= STEP "+index+" =============");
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
                logger.info(key + ": " + result.get(key));
            }

            logger.info(grid.toSingleString());
            logger.info("Direct: " + directCnt + ", Indirect:" + indirectCnt);
            logger.info("difficulty: " + difficulty);
        } else {
            printRunning();
            totalCnt++;
            if(totalCnt%100==0){
                logger.info("totalCnt: "+totalCnt);
            }
        }

        // output.output2File();
        if(hardcore > 0 )
            return indirectCnt - (directCnt / hardcore);
        else
            return indirectCnt;
    }

    protected synchronized static void printRunning(){
        spinerIter++;
        if(spinerIter>=SPINNER.length){
            spinerIter = spinerIter%SPINNER.length;
        }
        System.out.print("\b"+SPINNER[spinerIter]);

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
