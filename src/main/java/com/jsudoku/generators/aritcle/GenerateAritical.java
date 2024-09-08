package com.jsudoku.generators.aritcle;

import com.jsudoku.generators.FileOutputer;
import com.jsudoku.generators.HtmlFileOutputer;
import com.jsudoku.generators.RuleSettings;
import diuf.sudoku.Grid;
import diuf.sudoku.Settings;
import diuf.sudoku.solver.*;
import diuf.sudoku.tools.Asker;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GenerateAritical {

    private static final String FILE_PATH = "/Users/williamw/Documents/Sudoku/solution-new/";


    private static final String FILE_NAME = "solution.html";
    static String testString = "407010306306000908090000040000123000103604802000000000600000004000805000030209070";

    private FileOutputer output = new HtmlFileOutputer(FILE_PATH, FILE_NAME);

    public static void main(String[] args) {

       // RuleSettings.settings();
        System.out.println("hello world");

        GenerateAritical ga = new GenerateAritical();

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
            double diff = rule.getDifficulty();
            //output.print("<h2>step" + index + ": " +rule.getName()+" "+diff+"</h2>");
            output.print("<h2>第" + index + "步");

            if(diff>=2.0){
                output.print(grid, initGrid, hint);
            }
            output.print(dialog);
            hint.apply();
            index++;
        }
        output.print("完成解答");
        System.out.println(grid.toSingleString());
        output.print(grid, initGrid , null);


        output.output2File();

    }

/*
    public Map<Rule,Integer> solve(Solver solver, Asker asker) {
        // rebuildPotentialValues();
        Map<Rule,Integer> usedRules = new TreeMap<Rule,Integer>(new Solver.RuleComparer());
        boolean isUsingAdvanced = false;
        while (!solver.isSolved()) {
            SingleHintAccumulator accu = new SingleHintAccumulator();
            try {
                for (HintProducer producer : solver.directHintProducers)
                    producer.getHints(grid, accu);
                for (IndirectHintProducer producer : indirectHintProducers)
                    producer.getHints(grid, accu);
                for (IndirectHintProducer producer : chainingHintProducers)
                    producer.getHints(grid, accu);
                for (IndirectHintProducer producer : chainingHintProducers2)
                    producer.getHints(grid, accu);
                if (!(advancedHintProducers.isEmpty() && experimentalHintProducers.isEmpty()) &&
                        (asker == null || isUsingAdvanced || asker.ask(ADVANCED_WARNING1))) {
                    isUsingAdvanced = true;
                    for (IndirectHintProducer producer : advancedHintProducers)
                        producer.getHints(grid, accu);
                    for (IndirectHintProducer producer : experimentalHintProducers) {
                        if (Settings.getInstance().isUsingAllTechniques())
                            producer.getHints(grid, accu);
                    }
                }
            } catch (InterruptedException willHappen) {}
            Hint hint = accu.getHint();
            if (hint == null)
                throw new UnsupportedOperationException("Failed to solve this Sudoku");
            assert hint instanceof Rule;
            Rule rule = (Rule)hint;
            if (usedRules.containsKey(rule))
                usedRules.put(rule, usedRules.get(rule) + 1);
            else
                usedRules.put(rule, 1);
            hint.apply();
        }
        return usedRules;
    }*/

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
