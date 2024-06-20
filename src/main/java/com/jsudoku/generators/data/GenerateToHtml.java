package com.jsudoku.generators.data;

import diuf.sudoku.Grid;
import diuf.sudoku.generator.*;
import diuf.sudoku.solver.Solver;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

public class GenerateToHtml {

    public static void main(String[] args){

        int max=2;

        Generator gen =  new Generator();
        ArrayList<Symmetry> symmetries = new ArrayList<>();
        symmetries.add(Symmetry.Orthogonal);
        symmetries.add(Symmetry.BiDiagonal);
        symmetries.add(Symmetry.Rotational180);
        symmetries.add(Symmetry.Rotational90);
        symmetries.add(Symmetry.Full);

        StringBuilder problem = new StringBuilder();
        StringBuilder solution = new StringBuilder();


        for(int index=0; index<max; index++) {

            Grid grid = gen.generate(symmetries, 1.0, 4.0);

            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double difficulty = solver.getDifficulty();
            problem.append("<p class='title'>第 " + (index+1) + "题\t难度：" + difficulty + "</p>");
            problem.append(toHtml(grid));
            problem.append("<div class=\"page-break\"></div>");

            solver.solve(null);

            solution.append("<p class='title'>第" + (index+1) + "题</p>");
            solution.append(toHtml(grid));
            solution.append("<div class=\"page-break\"></div>");

        }
        output2File(problem.toString(),solution.toString());
        System.out.println("done.");

    }

    public static void output2File(String problem, String solution){
        try (FileOutputStream problemOutputStream = new FileOutputStream("problem.html")) {
            byte[] problemBytes = problem.getBytes();
            problemOutputStream.write(problemBytes);
            System.out.println("问题已成功写入到 problem 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try (FileOutputStream solutionOutputStream = new FileOutputStream("solution.html")) {
            byte[] solutionBytes = solution.getBytes();
            solutionOutputStream.write(solutionBytes);
            System.out.println("答案已成功写入到 solution 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String toHtml(Grid grid){
        int outerRows = 3;
        int outerColumns = 3;
        int innerRows = 3;
        int innerColumns = 3;

        // 创建HTML表格字符串
        StringBuilder htmlTable = new StringBuilder();
        htmlTable.append("<table class='border-table'>\n");
        for (int i = 0; i < outerRows; i++) {
            htmlTable.append("<tr>\n");
            for (int j = 0; j < outerColumns; j++) {
                htmlTable.append("<td class='border-td'>\n");

                // 生成内部嵌套表格
                htmlTable.append("<table class='cell-table'>\n");
                for (int k = 0; k < innerRows; k++) {
                    htmlTable.append("<tr>\n");
                    for (int l = 0; l < innerColumns; l++) {
                        htmlTable.append("<td  class='cell-td'>");
                        //.append(i*3+k).append("-").append(j*3+l);
                        int value = grid.getCellValue(i*3+k,j*3+l);
                        if (value != 0)
                            htmlTable.append(value);
                        htmlTable.append("</td>\n");
                    }
                    htmlTable.append("</tr>\n");
                }
                htmlTable.append("</table>\n");

                htmlTable.append("</td>\n");
            }
            htmlTable.append("</tr>\n");
        }

        htmlTable.append("</table>");

        return htmlTable.toString();
    }
}
