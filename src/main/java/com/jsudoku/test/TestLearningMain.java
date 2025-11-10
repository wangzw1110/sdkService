package com.jsudoku.test;

import com.jsudoku.generators.HtmlFileOutputer;
import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.aritcle.JudgePuzzleInteresting;
import com.jsudoku.generators.model.PuzzleInteresting;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.solver.DirectHint;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.BitSet;
import java.util.HashMap;
import java.util.List;


    /**
     * 最简单路径下，每种hint用到了几次
     */
    public class TestLearningMain {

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
        static String testString2 = "000304000002800030034002008570000000000010700908000001000060410060000300007009002";

        public static void main(String[] args) {
            com.jsudoku.generators.aritcle.JudgePuzzleInteresting judge = new com.jsudoku.generators.aritcle.JudgePuzzleInteresting();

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


        public PuzzleInteresting judgeInterestingAndDifficulty(String gridstr) {
            PuzzleInteresting pzl = new PuzzleInteresting();
            boolean log = false;

            grid = utils.parseString(gridstr);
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

            pzl.setiLevel(indirectCnt);
            pzl.setDiffi(difficulty);
            return pzl;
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

