package com.jsudoku.generators.aritcle;

import com.jsudoku.generators.HtmlFileOutputer;
import com.jsudoku.generators.TestData;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;
import com.jsudoku.generators.SdkUtils;

import java.util.List;

public class GenAndFindDifficult {

    private static final String FILE_PATH = "/Users/williamw/Documents/Sudoku/solutions/solutionText.html";
    static String testString = "009060005080000370003800000200090000100020080030005040000106008006000200900080500";

    private HtmlFileOutputer output = new HtmlFileOutputer(FILE_PATH);

    private SdkUtils utils = new SdkUtils();

    public static void main(String[] args){
        System.out.println("hello world");

        GenAndFindDifficult ga = new GenAndFindDifficult();

        for(String test: TestData.testStrings)
            ga.generate(test);
    }

    public void generate(String testString) {

        Grid grid = parseString(testString);
        Grid initGrid = parseString(testString);
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();

        int index = 1;

       // output.print(grid, initGrid);

        Hint theHardest = null;

        while (!solver.isSolved()) {
            List<Hint> hits = solver.getAllHints(null);

            if(hits.isEmpty()){
                System.out.println("*** no hint ***");
                break;
            }

            Hint hint = null;
            //System.out.println("============= STEP "+index+" =============");
            for(Hint hit : hits){
                hint = utils.theEasyOne(hint, hit);
            }
            if(hint == null){
                hint = hits.get(0);
            }
            //theHardest = utils.theHarderOne(hint, theHardest);
            if(theHardest == null)
                theHardest = hint;
            else{
                if(utils.isTheFirstHintHarder(hint, theHardest)){
                    theHardest = hint;
                    System.out.print(grid.toSingleString());
                    System.out.print("\t");
                    System.out.println(theHardest.getName());
                    output.print(grid.toSingleString()+"\t" + theHardest.getName());
                }
            }

            hint.apply();
            index++;
        }// is Solved;
        String dialog = theHardest.getName();
        System.out.println(dialog);
        //output.print("完成解答");
        //output.print(grid, initGrid);


        output.output2File();
    }

    private Grid parseString(String s) {
        Grid ret = new Grid();

        String[] chars = s.split("");
        for (int j = 0; j < 9; j++)
            for (int i = 0; i < 9; i++)
            {
                ret.setCellValue( j , i,Integer.parseInt(chars[i * 9 + j]));
            }

        //output.print(ret, ret);
        return ret;
    }
}
