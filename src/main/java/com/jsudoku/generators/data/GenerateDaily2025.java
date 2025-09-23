package com.jsudoku.generators.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.RuleSettings;
import com.jsudoku.generators.model.PuzzleData;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GenerateDaily2025 {

    public static String FILE_PATH ="/Users/williamw/Documents/Sudoku/WxDailySudoku/2026/";


    int max = 365;
    static  LocalDate startDate = LocalDate.of(2026, 1, 1);

    public static void main(String[] args) {
        RuleSettings.settings();

        GenerateDaily2025 theGener = new GenerateDaily2025();
        ArrayList<Symmetry> fullSymm = new ArrayList<>();
        fullSymm.add( Symmetry.Full);

        ArrayList<Symmetry> noneSymm = new ArrayList<>();

       // theGener.goGen(1.0, 2, "easy",fullSymm);

        noneSymm.add(Symmetry.Orthogonal);
       // theGener.goGen(1.3, 3, "medium",noneSymm);
        theGener.goGen(2.5, 5, "hard",noneSymm);
    }

    public void goGen(double minDiff, double maxDiff, String level,ArrayList<Symmetry> symm ){

        System.out.println("Begin to generate."+level+":"+minDiff+"-"+maxDiff+" maxCnt:"+max);
        Generator gen =  new Generator();


        ArrayList<PuzzleData> puzzles = new ArrayList<>();

        for(int index=1; index<=max; index++) {
            Grid grid = gen.generate(symm, minDiff , maxDiff);

            String gridStr = toNumberString(grid);

            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double difficulty = solver.getDifficulty();

            solver.solve(null);

            String answer = toNumberString(grid);
            PuzzleData pd = new PuzzleData(gridStr,answer,difficulty);
            puzzles.add(pd);
            //System.out.print("NO."+index+"\t");
            //System.out.println(pd);
            System.out.print('.');
            if(index%100 == 0)
                System.out.print("\n");
        }
        System.out.println("\ndone gen. "+level);
        output2JSONFile(puzzles, level);

    }



    private static void output2JSONFile(ArrayList<PuzzleData> puzzles, String filename) {

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // 将 Map 或数组转换为 JSON 字符串
            String jsonString = objectMapper.writeValueAsString(puzzles);

            FileOutputStream outputStream = new FileOutputStream(FILE_PATH + filename+"."+startDate.getYear()+".json");
            byte[] jsonBytes = jsonString.getBytes();

            //outputStream.write(("var puzzleData"+startDate.getYear()+" = ").getBytes());
            outputStream.write(jsonBytes);
            //outputStream.write(";\n".getBytes());

            //outputStream.write(("module.exports = puzzleData"+startDate.getYear()+";").getBytes());

            System.out.println("问题已成功写入到" + FILE_PATH + "的 "+filename+" JSON 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }



    private static LocalDate getCurrentDate(int index) {
        return startDate.plusDays(index);
    }


    public static String toNumberString(Grid grid) {

        StringBuilder htmlTable = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            StringBuilder tmp = new StringBuilder();
            for (int j = 0; j < 9; j++) {
                int value = grid.getCellValue(i, j);

                tmp.append(value);

            }
            //System.out.println(tmp.toString());
            htmlTable.append(tmp);
        }


        return htmlTable.toString();
    }


}
