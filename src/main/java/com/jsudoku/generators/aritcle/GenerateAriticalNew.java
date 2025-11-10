package com.jsudoku.generators.aritcle;

import com.jsudoku.generators.FileOutputer;
import com.jsudoku.generators.HtmlGrap2FileOutputer;
import com.jsudoku.generators.RuleSettings;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Rule;
import diuf.sudoku.solver.Solver;

import java.util.List;

public class GenerateAriticalNew {

    private static final String FILE_PATH = "/Users/williamw/Documents/Sudoku/solution-new/";


    private static final String FILE_NAME = "solution.html";
    static String testString = "200000016000509000800000000030400900600020000010000000000060080009000500040000000";

    private FileOutputer output = new HtmlGrap2FileOutputer(FILE_PATH, FILE_NAME);

    public static void main(String[] args) {

        RuleSettings.settings(true);

        GenerateAriticalNew ga = new GenerateAriticalNew();

        ga.generate();

    }

    public void generate() {

        Grid grid = parseString(testString);
        Grid initGrid = parseString(testString);
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();

        int index = 1;

        output.print(grid, initGrid);

        while (!solver.isSolved()) {
            List<Hint> hits = solver.getAllHints(null);


            if(hits.isEmpty()){
                System.out.println("*** no hint ***");
                break;
            }
            //Map<Rule, Integer> rules = solver.solve(null);
            Hint hint = null;
            double diffi = 10;
            Rule oldRule= null;
            System.out.println("============= STEP "+index+" =============");
            for(Hint hit : hits){
                assert hit instanceof Rule;
                Rule rule = (Rule) hit;
                if (hint == null)
                    oldRule = new Rule() {
                        @Override
                        public String getName() {
                            return "None";
                        }

                        @Override
                        public double getDifficulty() {
                            return 10;
                        }

                        @Override
                        public String getClueHtml(boolean isBig) {
                            return null;
                        }
                    };
                else
                    oldRule = (Rule) hint;

                double ruleDiff = rule.getDifficulty();


                if (ruleDiff < diffi) {

                    System.out.println(grid.toSingleString());
                    System.out.println("difficulty compared:"+rule.getName()+" OralDiff:"+diffi+", ruleDiff:"+ruleDiff);
                    System.out.println("\t Since "+rule.getName()+":"+ruleDiff+"is less than oral:"+oldRule.getName()+":"+diffi);
                    System.out.println("\t ---------> Choosing: "+rule.getName());
                    diffi = ruleDiff;
                    hint = hit;
                }
            }
            if(hint == null){
                hint = hits.get(0);
            }
            Rule rule = (Rule)hint;
            String dialog = hint.toHtml();
           // System.out.println("====step===="+index+"\n"+dialog);
            double diff = rule.getDifficulty();
            //output.print("<h2>step" + index + ": " +rule.getName()+" "+diff+"</h2>");
            output.print("<h2>第" + index + "步: "+rule.getName()+"</h2>");

            //if(diff>=2.0){
                output.print(grid, initGrid, hint);
            //}
            output.print(dialog);
            hint.apply();
            index++;
        }
        output.print("完成解答");
        System.out.println(grid.toSingleString());
        output.print(grid, initGrid);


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
