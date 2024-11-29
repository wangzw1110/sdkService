package com.jsudoku.generators.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.RuleSettings;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Solver;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class GenerateDailyBothToHtmlAndWX {

    static String FILE_PATH ="/Users/williamw/Documents/Sudoku/WxDailySudoku/2024/";
    static  String HTML_HEAD="";

    static  LocalDate startDate = LocalDate.of(2024, 1, 1);

    public static void main(String[] args){
        RuleSettings.settings();

        int max=365;

        Generator gen =  new Generator();
        ArrayList<Symmetry> symmetries = new ArrayList<>();
        symmetries.add(Symmetry.None);

        StringBuilder problem = new StringBuilder();
        StringBuilder solution = new StringBuilder();
        String head = readHead(FILE_PATH+"head.html");
        String tail = "</body></html>";


        Map<String, Object> resultMap = new HashMap<>();
        for(int index=0; index<max; index++) {

            Map easy = extracted(gen, symmetries, index, problem, solution, 1.0, 1.9);
            Map medium = extracted(gen, symmetries, index, problem, solution,  2.1, 3.0);
            Map hard = extracted(gen, symmetries, index, problem, solution, 3.1, 5.0);

            Map<String, Map> pmap = new HashMap<String, Map>();

            pmap.put("easy",easy);
            pmap.put("medium",medium);
            pmap.put("hard", hard);

            resultMap.put(getDate8String(index), pmap);
        }
        output2File(problem.toString(),solution.toString(), head, tail);
        output2JSONFile(resultMap);
        System.out.println("done.");

    }

    private static Map extracted(Generator gen, ArrayList<Symmetry> symmetries, int index, StringBuilder problem, StringBuilder solution,Double minDiff,Double maxDiff) {
        Grid grid = gen.generate(symmetries, minDiff , maxDiff);

        String dateString = getDateString(index);

        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();
        double difficulty = solver.getDifficulty();
        problem.append("<p class='title'> " + dateString + "  " + chinese(difficulty) + "</p>" +
                "<div class='inCenter'>");
        problem.append(toHtml(grid));
        problem.append("</div><div class=\"page-break\"></div>");


        Map pmap = getPuzzleMap(index, grid, chinese(difficulty), solver);

        //solver.solve(null);

        solution.append("<p class='title'> " + dateString + "  " + chinese(difficulty) +  " 答案</p><div class='inCenter'>");
        solution.append(toHtml(grid));
        solution.append("</div><div class=\"page-break\"></div>");

        System.out.println("No."+index+" " + dateString +" "+ chinese(difficulty)+"-"+ difficulty+" done. ");

        return pmap;

    }

    private static String chinese(double d) {
        if(d<2){
            return "简单";
        }
        if(d<=3.1)
            return "普通";

        return "困难";
    }

    private static void output2JSONFile(Map<String, Object> resultMap) {

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // 将 Map 或数组转换为 JSON 字符串
            String jsonString = objectMapper.writeValueAsString(resultMap);

            FileOutputStream outputStream = new FileOutputStream(FILE_PATH + "PuzzleData"+startDate.getYear()+".js");


            byte[] jsonBytes = jsonString.getBytes();

            outputStream.write(("var puzzleData"+startDate.getYear()+" = ").getBytes());
            outputStream.write(jsonBytes);
            outputStream.write(";\n".getBytes());

            outputStream.write(("module.exports = puzzleData"+startDate.getYear()+";").getBytes());

            System.out.println("问题已成功写入到" + FILE_PATH + "JSON 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private static Map getPuzzleMap(int index, Grid grid, String difficulty, Solver solver) {
        Map problem = new HashMap();
        problem.put("date", getDateString(index));
        problem.put("grid", toNumberString(grid));
        problem.put("difficulty", difficulty);

        solver.solve(null);

        problem.put("answer", toNumberString(grid));

        System.out.println("JSON." + difficulty + " done. ");
        return problem;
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

                        int value = grid.getCellValue(i * 3 + k, j * 3 + l);//.append(i*3+k).append("-").append(j*3+l);
                        if (value != 0) {
                            htmlTable.append("<td  class='cell-td cell-num'>");
                            htmlTable.append(value);
                            htmlTable.append("</td>\n");
                        }
                        else{
                            htmlTable.append("<td  class='cell-td'>");
                            htmlTable.append("</td>\n");
                        }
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

            LocalDate currentDate = getCurrentDate(index);
            int year = currentDate.getYear();
            int month = currentDate.getMonthValue();
            int day = currentDate.getDayOfMonth();

            date.append(year+"年");
            date.append(month+"月");
            date.append(day+"日");

            return date.toString();
    }

    private static LocalDate getCurrentDate(int index) {
        return startDate.plusDays(index);
    }

    public static String getDate8String(int index) {

        StringBuilder date = new StringBuilder();

        LocalDate currentDate  = getCurrentDate(index);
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
