package com.jsudoku.generators.puzzle;

import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;

public class GenInterestingPuz implements Runnable{


    SdkUtils utils = new SdkUtils();
    static String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/insteresting";

    static PuzzleCollection puzs = new PuzzleCollection(filepath);

    String xname = "";
    int level = 0;

    int maxCnt = 2;
    public GenInterestingPuz(String name, int level){
        this.xname = name;
        this.level = level;
    }
    public static void main(String[] args) {

        RuleSettings.settings(true);

        int addtion = 6;

        for (int i = addtion; i < 6+addtion; i++) {

            GenInterestingPuz task = new GenInterestingPuz("Gener"+i, i);
            Thread thread = new Thread(task, "线程" + i);
            thread.start();
        }

    }

    @Override
    public void run() {

        for(int x=0; x<this.maxCnt; x++) {
            System.out.println(Thread.currentThread().getName() + " starts "+x+">>>>>>>>>>>>> ");

            JudgePuzzleInteresting judger = new JudgePuzzleInteresting();
            judger.setHardcore(-1);
            Grid grid = judger.generateInteresting(level, true);
            String gridString = grid.toSingleString();
            int interestingLevel = judger.judge(grid, false);
            System.out.println("\n"+Thread.currentThread().getName() + "-"+x+" got interesting level "+interestingLevel);

            this.puzs.addNewPuzzle(gridString, interestingLevel);
        }
    }
}
