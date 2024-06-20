package com.jsudoku.generators.aritcle;

import com.jsudoku.generators.HtmlFileOutputer;
import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Solver;

import java.util.HashMap;
import java.util.List;

/**
 * 最简单路径下，每种hint用到了几次
 */
public class JudgePuzzleInteresting {
    private static final String FILE_PATH = "/Users/williamw/Documents/Sudoku/solutions/solutionText.html";

    SdkUtils utils = new SdkUtils();
    HtmlFileOutputer output = new HtmlFileOutputer(FILE_PATH);
    static String testString = "783249156060701900910056700140000697398617040607490813809060471471900360036174089";

    public static void main(String[] args){
        JudgePuzzleInteresting judge = new JudgePuzzleInteresting();

        judge.judge(testString);
    }

    public void judge(String s) {
        Grid grid = utils.parseString(s);
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();
        HashMap<String, Integer> result = new HashMap<>();

        while (!solver.isSolved()) {
            List<Hint> hits = solver.getAllHints(null);

            if(hits.isEmpty()){
                System.out.println("*** no hint ***");
                break;
            }

            Hint hint = hits.get(0);
            //System.out.println("============= STEP "+index+" =============");
            for(Hint hit : hits){
                hint = utils.theEasyOne(hint, hit);
            }

            String hintname = hint.getName();
            //String hintclass =hint.getClass().toString(); ;//.getName();
            //String hintname=hintclass.replaceAll("class diuf.sudoku.solver.rules.","").replaceAll("Hint","");
            if(result.get(hintname) == null){
                result.put(hintname,1);
            }else{
                int cnt = result.get(hintname);
                cnt++;
                result.put(hintname, cnt);
;           }

            hint.apply();

        }// is Solved;

        for(String key : result.keySet()){
            System.out.println(key+": "+result.get(key));
        }
       // output.output2File();
    }


}
