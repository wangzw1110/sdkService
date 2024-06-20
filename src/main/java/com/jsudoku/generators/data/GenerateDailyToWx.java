package com.jsudoku.generators.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GenerateDailyToWx {


    public static void main(String[] args) {

        int max = 5;

        Generator gen = new Generator();
        ArrayList<Symmetry> symmetries = new ArrayList<>();
        //symmetries.add(Symmetry.Orthogonal);
        //symmetries.add(Symmetry.BiDiagonal);
        //symmetries.add(Symmetry.Rotational180);
        //symmetries.add(Symmetry.Rotational90);
        symmetries.add(Symmetry.None);


        Map<String, Object> resultMap = new HashMap<>();

        for (int index = 0; index < max; index++) {

            Grid grid = gen.generate(symmetries, 3.5, 8);

            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double difficulty = solver.getDifficulty();

            Map problem = getPuzzleMap(index, grid, difficulty, solver);


            resultMap.put(getDate8String(index), problem);
        }
        System.out.println("done.");


        // 创建 ObjectMapper 对象
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // 将 Map 或数组转换为 JSON 字符串
            String jsonString = objectMapper.writeValueAsString(resultMap);
            System.out.println(jsonString);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    private static Map getPuzzleMap(int index, Grid grid, double difficulty, Solver solver) {
        Map problem = new HashMap();
        problem.put("date", getDateString(index));
        problem.put("grid", toNumberString(grid));
        problem.put("difficulty", difficulty);

        solver.solve(null);

        problem.put("answer", toNumberString(grid));

        System.out.println("No." + index + " done. ");
        return problem;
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

    public static String getDateString(int index) {

        StringBuilder date = new StringBuilder();

        LocalDate currentDate = LocalDate.now().plusDays(index);
        int year = currentDate.getYear();
        int month = currentDate.getMonthValue();
        int day = currentDate.getDayOfMonth();

        date.append(year + "年");
        date.append(month + "月");
        date.append(day + "日");

        return date.toString();
    }

    public static String getDate8String(int index) {

        StringBuilder date = new StringBuilder();

        LocalDate currentDate = LocalDate.now().plusDays(index);
        int year = currentDate.getYear();
        int month = currentDate.getMonthValue();
        int day = currentDate.getDayOfMonth();

        date.append(year);
        if (month < 10)
            date.append('0');
        date.append(month);
        if (day < 10)
            date.append('0');
        date.append(day);

        return date.toString();
    }
}
