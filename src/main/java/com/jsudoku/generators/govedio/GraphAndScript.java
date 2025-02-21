package com.jsudoku.generators.govedio;

import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.output.Grid2graph;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;

import java.util.List;

public class GraphAndScript {
    Grid2graph j2g = new Grid2graph();

    SdkUtils utils = new SdkUtils();


    static String gridstring = "407010306306000908090000040000123000103604802000000000600000004000805000030209070";

    public static void main(String[] args){
        GraphAndScript gs = new GraphAndScript();

        gs.paintAllHint(gridstring);
    }

    public void paintAllHint(String gridstring) {

        j2g.parseString2Grid(gridstring);
        Hint currentHint, lastHint;
        Grid currentGrid = utils.parseString(gridstring);
        Solver solver = new Solver(currentGrid);
        solver.rebuildPotentialValues();
        int step = 1;
        while (!solver.isSolved()) {

            List<Hint> hits = solver.getAllHints(null);

            if (hits.isEmpty()) {
                System.out.println("*** no hint ***");
                break;
            }

             currentHint = hits.get(0);

            String title = j2g.getHintNameByRule(currentHint);
            double diffi = j2g.getHintDifficulty(currentHint);

            if (diffi < 1.2 && j2g.getRegionEmptyCells(currentHint) <= 3) {
                currentHint.apply();
                step++;
                continue;
            }
            String filename = "step" + step + "." + title;
            System.out.println("Step" + step + ": " + title);
            j2g.paintHintBoard(filename, title, currentHint);

            System.out.println(currentHint.toHtml());

            lastHint = currentHint;
            currentHint.apply();
            step++;

            if (step > 100) {
                break;
            }
        }
    }

}
