package com.jsudoku.interesting;

import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.aritcle.JudgePuzzleInteresting;
import diuf.sudoku.Grid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class GenInterestingPuz implements Runnable {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    SdkUtils utils = new SdkUtils();
    static String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/insteresting";

    static PuzzleCollection puzs = new PuzzleCollection();

    String xname = "";
    int level = 0;

    int maxCnt = 2;

    int threadscnt = 4;

    int flushCnt = 10;

    public GenInterestingPuz() {

    }

    public void config() {
        SdkUtils utils = new SdkUtils();
        Map<String, ?> config = utils.readFromJsonFile("config.json");
        Object threadscnt = config.get("threadscnt");
        if (threadscnt != null) {
            this.threadscnt = Integer.parseInt(threadscnt.toString());
        }
        Object interestinglevel = config.get("interestinglevel");
        if (interestinglevel != null) {
            this.level = Integer.parseInt(interestinglevel.toString());
        }
        Object maxct = config.get("maxCnt");
        if (maxct != null) {
            this.maxCnt = Integer.parseInt(maxct.toString());
        }
        Object fpath = config.get("filepath");
        if (fpath != null) {
            this.filepath = fpath.toString();
        }
        Object flushCnt = config.get("flushCnt");
        if (flushCnt != null) {
            this.flushCnt = Integer.parseInt(flushCnt.toString());

            puzs.setFlushCnt(this.flushCnt);
        }
        printAll();
    }

    private void printAll() {
        logger.info("======= Running ===========");
        logger.info("Start total threads "+this.threadscnt );
        logger.info("Interesting Level "+this.level);
        logger.info("Max Count "+this.maxCnt);
        logger.info("flushCnt : "+ this.flushCnt);
        logger.info("File path : "+ this.filepath);
        logger.info("======== Start  ===========");
    }

    public static void main(String[] args) {
        RuleSettings.settings(false);
        GenInterestingPuz all = new GenInterestingPuz();
        all.config();
        all.go();
    }


    public void go() {
        for (int i = 0; i < threadscnt; i++) {
            GenInterestingPuz task = new GenInterestingPuz();
            task.config();
            puzs.setFilepath(this.filepath);
            Thread thread = new Thread(task, "线程" + i);
            thread.start();
        }
    }

    @Override
    public void run() {

        for (int x = 1; x <= this.maxCnt; x++) {
            logger.info(Thread.currentThread().getName() + " starts " + x + ">>>>>>>>>>>>> ");

            JudgePuzzleInteresting judger = new JudgePuzzleInteresting();
            judger.setHardcore(-1);
            Grid grid = judger.generateInteresting(level, true);
            String gridString = grid.toSingleString();
            int interestingLevel = judger.judge(grid, false);
            logger.info(Thread.currentThread().getName() + " round-" + x + " got interesting level " + interestingLevel);

            this.puzs.addNewPuzzle(gridString, interestingLevel);
        }
    }
}
