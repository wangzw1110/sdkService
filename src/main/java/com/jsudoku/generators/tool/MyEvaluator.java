package com.jsudoku.generators.tool;

import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyEvaluator {

    static int counting = 0;
    String[] names = new String[]{"Swordfish", "XWing", "XYWing", "Locking", "NakedSet", "NakedPair", "HiddenSet", "HiddenPair"};
    SdkUtils utils = new SdkUtils();

    String[] direct = new String[]{};

    public void MyEvaluator() {
        counting = 0;
    }

    public int evaluate2(Grid g) {

        Grid grid = new Grid();
        g.copyTo(grid);

        HashMap<String, Integer> result = (HashMap<String, Integer>) getHintPath(grid);

        int intersting = 0;
        for (String key : result.keySet()) {
            //System.out.println(key + ": " + result.get(key));
            if (!key.contains("Single")) {
                intersting += result.get(key);
            }
        }
        if (counting % 10 == 0) {
            System.out.println("======  Evaluating:" + counting);
            counting++;
        }
        return intersting;
        // output.output2File();
    }


    private HashMap<String, ?> getHintPath(Grid grid) {
        HashMap<String, Integer> result = new HashMap<>();
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();

        while (!solver.isSolved()) {
            List<Hint> hits = solver.getAllHints(null);

            if (hits.isEmpty()) {
                //System.err.println("*** no hint ***");
                //System.err.println(grid.toSingleString());
                break;
            }

            Hint hint = hits.get(0);
            //System.out.println("============= STEP "+index+" =============");
            for (Hint hit : hits) {
                hint = utils.theEasyOne(hint, hit);
            }

            // String[] hitnclass = hint.getClass().toString().split(".");
            String hintclass = hint.getClass().toString();
            ;//.getName();
            String hintname = hintclass.replaceAll("class diuf.sudoku.solver.rules.", "").replaceAll("Hint", "");
            if (result.get(hintname) == null) {
                result.put(hintname, 1);
            } else {
                int cnt = result.get(hintname);
                cnt++;
                result.put(hintname, cnt);
            }

            hint.apply();

        }// is Solved;

        return result;
    }

    private HashMap<String, ?> getHintnamePath(Grid grid) {
        HashMap<String, Integer> result = new HashMap<>();
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();

        while (!solver.isSolved()) {
            List<Hint> hits = solver.getAllHints(null);

            if (hits.isEmpty()) {
                //System.err.println("*** no hint ***");
                //System.err.println(grid.toSingleString());
                break;
            }

            Hint hint = hits.get(0);
            //System.out.println("============= STEP "+index+" =============");
            for (Hint hit : hits) {
                hint = utils.theEasyOne(hint, hit);
            }


            String hintname = hint.getName();
            if (result.get(hintname) == null) {
                result.put(hintname, 1);
            } else {
                int cnt = result.get(hintname);
                cnt++;
                result.put(hintname, cnt);
            }

            hint.apply();

        }// is Solved;

        return result;
    }

    public int evaluate(Grid g) {
        Grid grid = new Grid();
        g.copyTo(grid);

        HashMap<String, Integer> result = (HashMap<String, Integer>) getHintPath(grid);

        int intersting = 0;
        for (String key : result.keySet()) {
            System.out.println(key + ": " + result.get(key));
            for (String n : names) {
                if (n.equals(key)) {
                    intersting += result.get(key);
                }
            }
        }
        System.out.println("======  Evaluate Result:" + intersting);
        return intersting;
        // output.output2File();
    }

    public int evaluateByName(Grid g) {
        Grid grid = new Grid();
        g.copyTo(grid);
        HashMap<String, Integer> result = (HashMap<String, Integer>) getHintnamePath(grid);

        int intersting = 0;
        for (String key : result.keySet()) {
            //System.out.println(key + ": " + result.get(key));
            if (!key.contains("唯一")) {
                intersting += result.get(key);
            }
        }
        if (counting % 10 == 0) {
            System.out.println("======  Evaluating:" + counting);
            counting++;
        }
        return intersting;
    }

    /*
Swordfish
X-Wing
XY-Wing
Locking
NakedSet
NakedPair
HiddenSet
HiddenPair
    */
}
