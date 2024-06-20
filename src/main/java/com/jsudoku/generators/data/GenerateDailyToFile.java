package com.jsudoku.generators.data;

import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class GenerateDailyToFile {

    final static String FILE_PATH ="/Users/williamw/Documents/Sudoku/sudokuProblems/";
    static  String HTML_HEAD="";

    public static void main(String[] args){

        int max=14;

        Generator gen =  new Generator();
        ArrayList<Symmetry> symmetries = new ArrayList<>();
        //symmetries.add(Symmetry.Orthogonal);
        //symmetries.add(Symmetry.BiDiagonal);
        //symmetries.add(Symmetry.Rotational180);
        //symmetries.add(Symmetry.Rotational90);
        symmetries.add(Symmetry.None);

        StringBuilder problem = new StringBuilder();
        StringBuilder solution = new StringBuilder();
        String head = readHead(FILE_PATH+"head.html");
        String tail = "</body></html>";


        for(int index=0; index<max; index++) {

            Grid grid = gen.generate(symmetries, (3+index/5), (6.0+index/5));

            Solver solver = new Solver(grid);
            solver.rebuildPotentialValues();
            double difficulty = solver.getDifficulty();
            problem.append("<p class='title'> " + getDateString(index) + " 难度：" + difficulty + "</p>" +
                    "<div class='inCenter'>");
            problem.append(toHtml(grid));
            problem.append("</div><div class=\"page-break\"></div>");

            solver.solve(null);

            solution.append("<p class='title'> " + getDateString(index) +  " 答案</p><div class='inCenter'>");
            solution.append(toHtml(grid));
            solution.append("</div><div class=\"page-break\"></div>");

            System.out.println("No."+index+" done. ");

        }
        output2File(problem.toString(),solution.toString(), head, tail);
        System.out.println("done.");

    }

    public static void output2File(String problem, String solution, String head, String tail){
        try (FileOutputStream problemOutputStream = new FileOutputStream(FILE_PATH +"DailyProblem.html")) {
            byte[] problemBytes = problem.getBytes();
            problemOutputStream.write(head.getBytes());
            problemOutputStream.write(problemBytes);
            problemOutputStream.write(tail.getBytes());
            System.out.println("问题已成功写入到" + FILE_PATH + "DailyProblem 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try (FileOutputStream solutionOutputStream = new FileOutputStream(FILE_PATH +"DailySolution.html")) {
            byte[] solutionBytes = solution.getBytes();
            solutionOutputStream.write(head.getBytes());
            solutionOutputStream.write(solutionBytes);
            solutionOutputStream.write(tail.getBytes());
            System.out.println("答案已成功写入到 "+ FILE_PATH + "DailySolution 文件。");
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

    public static String readHead(String filepath){
        StringBuilder head = new StringBuilder();
        System.out.println("start reading: "+filepath);
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                head.append(line);
            }
            System.out.println("成功读取文件内容，并将其存储到 head 字符串中。");
        } catch (IOException e) {
            System.out.println("读取文件时出现错误：" + e.getMessage());
        }
        return head.toString();
    }

    public static String getDateString(int index){

        StringBuilder date = new StringBuilder();

            LocalDate currentDate = LocalDate.now().plusDays(index);
            int year = currentDate.getYear();
            int month = currentDate.getMonthValue();
            int day = currentDate.getDayOfMonth();

            date.append(year+"年");
            date.append(month+"月");
            date.append(day+"日");

            return date.toString();
    }
}
