package com.jsudoku.generators.conqchain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.IndirectHint;
import diuf.sudoku.solver.Solver;

import java.util.BitSet;
import java.util.List;
import java.util.Map;

public class DoStorageCertainStatus {


    SdkUtils utils = new SdkUtils();

    public static String targetHintName = "Jellyfish";

    public Grid judge2find() {
        Grid grid = generate();
        return showHintLogic(grid, targetHintName);
    }

    public Grid showHintLogic(Grid grid, String targethintname) {

        Solver solver = new Solver(grid);

        String initString = grid.toSingleString();
        solver.rebuildPotentialValues();
        double difficulty = 0;
        while (!solver.isSolved()) {

            List<Hint> hits = solver.getAllHints(null);
            if (difficulty < solver.getDifficulty()) {
                difficulty = solver.getDifficulty();
            }
            if (hits.isEmpty()) {
                break;
            }

            Hint hint = hits.get(0);
            for (Hint hit : hits) {
                hint = utils.theEasyOne(hint, hit);
            }
            String hintname = hint.getName();

            if (hintname.startsWith(targethintname)) {
                // travelHints(hits);
                System.out.println("HINT\n" + hint.toString());

                /**
                 for (Cell cell : removablePotentials.keySet()) {
                 BitSet cellRemovablePotentials = removablePotentials.get(cell);
                 cell.removePotentialValues(cellRemovablePotentials);
                 }
                 if (getCell() != null)
                 getCell().setValueAndCancel(getValue());
                 */
                System.out.println(hint.toHtml());

                beforeApply(hint);
                System.out.println("LONGSTRING:\n" + new GridEncoder().fullyEncodeGrid(grid));

                System.out.println("INIT_STRING:\n" + initString);
                return grid;
            }

            hint.apply();
        }// is Solved;

        return null;
    }

    private void travelHints(List<Hint> hits) {
        for (int i = 0; i < hits.size(); i++) {
            System.out.println("NO." + i + " " + hits.get(i));
        }
    }

    private void beforeApply(Hint hit) {
        System.out.println("Begin travel removables");
        Map<Cell, BitSet> removables;
        if (hit instanceof IndirectHint) {
            removables = ((IndirectHint) hit).getRemovablePotentials();
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonString = null;
            try {
                for (Cell cell : removables.keySet()) {
                    BitSet bitSet = removables.get(cell);
                    System.out.println("Cell: " + cell + ", BitSet: " + bitSet);
                }
                jsonString = objectMapper.writeValueAsString(removables);

                System.out.println("JSON String: "+jsonString);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public Grid generate() {

        Generator gen = new Generator();
        return gen.generate(utils.getSymmetries(), 3, 9);
    }

    public Grid goJudgeing() {

        int i = 1;
        Grid grid;
        do {
            grid = judge2find();
            System.out.println(i++);
        } while (grid == null);
        GridEncoder encoder = new GridEncoder();
        System.out.println("LONGSTRING:\n" + encoder.fullyEncodeGrid(grid));
        return grid;
    }


    public static void main(String[] args) {
        DoStorageCertainStatus dscs = new DoStorageCertainStatus();
        SdkUtils sdk = new SdkUtils();
        //Grid g = dscs.goJudgeing();

        Grid g = sdk.parseString("000409000900010008010306040780000051001000600450000072020804010500090007000605000");
        //Grid g = sdk.parseGridFromLongStr("100004000070000500009000080000200003000060000000400004090000200000008200082000187000080000002606000000260700000001830000900000001850000000809000050000800007000000018300000006620000002607000030000600000003800038002589000040000000800026010000300000002090000500000032070000001601000000336900000035600100004640027230000001680004000336100000035200096004642000090000900000026000324400003000070000003205000010000");
        dscs.showHintLogic(g, targetHintName);

        System.out.println("ANSWER:\n" + sdk.solve2answer(g.toSingleString()));
    }
}
