package com.jsudoku.generators.output;

import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.IndirectHint;
import diuf.sudoku.solver.Solver;

import java.awt.*;
import java.util.BitSet;
import java.util.List;
import java.util.Map;

public class Grid2graphTester {

    static String gridstring = "407010306306000908090000040000123000103604802000000000600000004000805000030209070";
    static String gridstringeasy = "200103009040702050008000200350060027000405000490010065009000300030608010500204008";
    SdkUtils utils = new SdkUtils();
    static String singleBoard = "/Users/williamw/Documents/Sudoku/Painting/SingleBoard/";
    static String allHints = "/Users/williamw/Documents/Sudoku/Painting/allHints/";
    public static void main(String[] args) {
        Grid2graph j2g = new Grid2graph();

        j2g.setCellSize(90);

        j2g.setOutputFilepath(singleBoard);
        j2g.paintAHint(gridstring);


        j2g.setOutputFilepath(allHints);
        j2g.paintAllHint(gridstringeasy);

        //System.out.println("No." + couting++ + " done: " + datek);
        //j2g.showFonts();
        String datek = "date";

        //j2g.test();
        //BufferedImage image =
        //j2g.paint2png(gridstring, datek, "");
    }


    protected void showFonts() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();

        String[] defaultFont = ge.getAvailableFontFamilyNames();

        for (String str : defaultFont)
            System.out.println("default Font: " + str);
    }

    void test() {
        Grid grid = utils.parseString(gridstring);
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();

        List<Hint> hits = solver.getAllHints(null);

        Hint hint = hits.get(0);

        printHint(hint);
    }

    /**
     * 在Json文件数据结构变化之后需要修改
     */
    static String getTitle(Map level) {
        String dif = level.get("difficulty").toString();
        String date = level.get("date").toString();

        return date + " " + dif;
    }

    private void printHint(Hint hint) {
        System.out.println(hint.getName());

        if (hint instanceof IndirectHint) {
            IndirectHint hit = (IndirectHint) hint;
            Map<Cell, BitSet> red = hit.getRedPotentials(0);
            Map<Cell, BitSet> green = hit.getGreenPotentials(0);

            for (Cell redc : red.keySet()) {
                System.out.println("Red Cell:" + redc.getX() + "," + redc.getY());

            }

            for (Cell gc : green.keySet()) {
                System.out.println("Green Cell:" + gc.getX() + "," + gc.getY());
            }

            for (Grid.Region region : hit.getRegions()) {
                System.out.println("regions: " + region.getClass());
                if (region instanceof Grid.Block) {
                    Grid.Block b = (Grid.Block) region;
                    System.out.println("Block: " + b.getVIndex() + "," + b.getHIndex());
                } else if (region instanceof Grid.Column) {
                    Grid.Column c = (Grid.Column) region;
                    System.out.println("Column: " + c.getColumnNum());
                } else if (region instanceof Grid.Row) {
                    Grid.Row r = (Grid.Row) region;
                    System.out.println("Column: " + r.getRowNum());
                }
            }
        }
    }
}
