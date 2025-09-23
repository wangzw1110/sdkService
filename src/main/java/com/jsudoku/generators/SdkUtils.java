package com.jsudoku.generators;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.conqchain.GridEncoder;
import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;
import diuf.sudoku.generator.Symmetry;
import diuf.sudoku.solver.Hint;
import diuf.sudoku.solver.Rule;
import diuf.sudoku.solver.Solver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class SdkUtils {

    Logger logger = LoggerFactory.getLogger(this.getClass());
    ObjectMapper objectMapper = new ObjectMapper();
    Generator gen = new Generator();

    LocalDate startDate = LocalDate.now();

    public List<Symmetry> getSymmetries() {
        return symmetries;
    }

    private List<Symmetry> symmetries = new ArrayList<>();


    public SdkUtils() {
        //symmetries.add(Symmetry.None);
        symmetries.add(Symmetry.Horizontal);
        symmetries.add(Symmetry.Vertical);
        symmetries.add(Symmetry.Full);
        RuleSettings.settings();
    }

    public String toHtml(String gstring) {
        Grid grid = parseString(gstring);
        return toHtml(grid);
    }

    public String toHtml(Grid grid) {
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
                        } else {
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

    public String readHead(String filepath) {
        StringBuilder head = new StringBuilder();
        System.out.println("start reading: " + filepath);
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

    public String getDateString(int index) {

        StringBuilder date = new StringBuilder();

        LocalDate currentDate = getCurrentDate(index);
        int year = currentDate.getYear();
        int month = currentDate.getMonthValue();
        int day = currentDate.getDayOfMonth();

        date.append(year).append("年");
        date.append(month).append("月");
        date.append(day).append("日");

        return date.toString();
    }

    public String getDateStringFrom(int startyear, int index) {

        StringBuilder date = new StringBuilder();

        LocalDate startOfYear = LocalDate.of(startyear, 1, 1);
        // 计算并返回自1月1日起的第index天
        LocalDate currentDate = startOfYear.plusDays(index );
        int year = currentDate.getYear();
        int month = currentDate.getMonthValue();
        int day = currentDate.getDayOfMonth();

        StringBuilder dateString = new StringBuilder();

        dateString.append(year);
        if (month < 10)
            dateString.append('0');
        dateString.append(month);
        if (day < 10)
            dateString.append('0');
        dateString.append(day);

        return dateString.toString();
    }

    public String getDateString(String dateString) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

            LocalDate currentDate = LocalDate.parse(dateString, formatter);
            int year = currentDate.getYear();
            int month = currentDate.getMonthValue();
            int day = currentDate.getDayOfMonth();

            StringBuilder date = new StringBuilder();
            date.append(year).append("年");
            date.append(month).append("月");
            date.append(day).append("日");

            return date.toString();
        } catch (DateTimeParseException e) {
            System.out.println("The provided string does not match the expected format.");
        }
        return null;
    }

    public String getDateString(LocalDate date) {

        StringBuilder dateString = new StringBuilder();

        int year = date.getYear();
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();

        dateString.append(year);
        if (month < 10)
            dateString.append('0');
        dateString.append(month);
        if (day < 10)
            dateString.append('0');
        dateString.append(day);

        return dateString.toString();

    }

    public LocalDate getCurrentDate(int index) {
        return startDate.plusDays(index);
    }

    public String getDate8String(int index) {

        StringBuilder date = new StringBuilder();

        LocalDate currentDate = getCurrentDate(index);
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

    public String toNumberString(Grid grid) {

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

    public void output2JSONFile(Map<String, Object> resultMap, String filepath, String year) {
        try {
            String jsonString = objectMapper.writeValueAsString(resultMap);
            FileOutputStream outputStream = new FileOutputStream(filepath);
            byte[] jsonBytes = jsonString.getBytes();

            outputStream.write(("var puzzleData" + year + " = ").getBytes());
            outputStream.write(jsonBytes);
            outputStream.write(";\n".getBytes());
            outputStream.write(("module.exports = puzzleData" + year + ";").getBytes());

            System.out.println("问题已成功写入到" + filepath + "的JSON 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void output2JSONFile(Collection resultMap, String filepath) {
        try {
            String jsonString = objectMapper.writeValueAsString(resultMap);
            FileOutputStream outputStream = new FileOutputStream(filepath);
            byte[] jsonBytes = jsonString.getBytes();

            outputStream.write(jsonBytes);
            outputStream.write(";\n".getBytes());

            System.out.println("问题已成功写入到 " + filepath + " 的文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void output2JSONFile(Map<String, Object> resultMap, String filepath) {
        try {
            String jsonString = objectMapper.writeValueAsString(resultMap);
            FileOutputStream outputStream = new FileOutputStream(filepath);
            byte[] jsonBytes = jsonString.getBytes();

            outputStream.write(jsonBytes);
            outputStream.write(";\n".getBytes());

            System.out.println("问题已成功写入到 " + filepath + " 的文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String, ?> readFromJsonFile(String filepath) {
        try {
            // 从JSON文件中读取对象
            Path fpath = Paths.get(filepath);
            byte[] fileBytes = Files.readAllBytes(fpath);
            String fileContent = new String(fileBytes); //.split("=");

            if (fileContent.indexOf("=") > 5) {
                String[] fileContents = fileContent.split("=");
                fileContent = fileContents[1];
            }

            HashMap<String, ?> jsonMap = objectMapper.readValue(fileContent, HashMap.class);

            System.out.println(jsonMap);
            return jsonMap;
            // 处理读取到的对象
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    public ArrayList<String> readFromTxtFile(String filepath) {
        try {
            // 从JSON文件中读取对象
            Path fpath = Paths.get(filepath);
            byte[] fileBytes = Files.readAllBytes(fpath);
            String[] fileContent = new String(fileBytes).split("\n");


            ArrayList list = new ArrayList<>();
            String txt = null;
            for(int i=0;i <fileContent.length; i++){
                txt = fileContent[i].split(",")[1];
                list.add(txt);
            }

            return list;

            // 处理读取到的对象
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Map<String, ?> generate(int index, StringBuilder problem, StringBuilder solution, Const.level level) {


        String dateString = getDateString(index);

        Map pmap = generateMap(problem, solution, level, dateString);

        return pmap;
    }

    public Map generateMap(StringBuilder problem, StringBuilder solution, Const.level level, String dateString) {
        Generator gen = new Generator();
        Grid grid = gen.generate(symmetries, level.getMinDiff(), level.getMaxDiff());

        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();
        double difficulty = solver.getDifficulty();
        problem.append("<p class='title'> " + dateString + "  " + getDiffChines(difficulty) + "</p>" +
                "<div class='inCenter'>");
        problem.append(this.toHtml(grid));
        problem.append("</div><div class=\"page-break\"></div>");


        Map pmap = getPuzzleMap(dateString, grid, getDiffChines(difficulty), solver);

        //solver.solve(null);

        solution.append("<p class='title'> " + dateString + "  " + getDiffChines(difficulty) + " 答案</p><div class='inCenter'>");
        solution.append(toHtml(grid));
        solution.append("</div><div class=\"page-break\"></div>");

        System.out.println("No." + dateString + " " + level.getMinDiff() + "-" + level.getMaxDiff() + " done. ");
        return pmap;
    }

    public Map getPuzzleMap(String dateString, Grid grid, String difficulty, Solver solver) {
        Map problem = new HashMap();
        problem.put("date", dateString);
        problem.put("grid", toNumberString(grid));
        problem.put("difficulty", difficulty);

        solver.solve(null);

        problem.put("answer", toNumberString(grid));

        System.out.println("JSON." + difficulty + " done. ");
        return problem;
    }


    public String getDiffChines(double d) {
        if (d <= 1.2) {
            return "简单";
        }
        if (d <= 2)
            return "普通";
        if (d <= 4)
            return "困难";

        return "大师";
    }

    public int getIndex(String today, String anotherday) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate localDate1 = LocalDate.parse(today, dtf);
        LocalDate localDate2 = LocalDate.parse(anotherday, dtf);

        // 计算日期差
        long difference = localDate1.until(localDate2, ChronoUnit.DAYS);

        return (int) (difference);
    }

    /**
     * 没有考虑hint1或者hint2为空的情况
     *
     * @param hint1
     * @param hint2
     * @return
     */
    public boolean isTheFirstHintHarder(Hint hint1, Hint hint2) {
        Rule rule1 = toHardRule(hint1);
        Rule rule2 = toHardRule(hint2);

        if (rule1.getDifficulty() > rule2.getDifficulty()) {
            return true;
        } else {
            return false;
        }
    }

    public Hint theHarderOne(Hint hint1, Hint hint2) {
        Rule rule1 = toHardRule(hint1);
        Rule rule2 = toHardRule(hint2);

        if (rule1.getDifficulty() > rule2.getDifficulty()) {
            return hint1;
        } else {
            return hint2;
        }
    }

    public Hint theEasyOne(Hint hint1, Hint hint2) {
        Rule rule1 = toEasyRule(hint1);
        Rule rule2 = toEasyRule(hint2);

        if (rule1.getDifficulty() > rule2.getDifficulty()) {
            return hint2;
        } else {
            return hint1;
        }
    }

    public Rule toEasyRule(Hint hint) {
        Rule rule;
        if (hint == null)
            rule = new Rule() {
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
            rule = (Rule) hint;
        return rule;
    }

    public Rule toHardRule(Hint hint) {
        Rule rule;
        if (hint == null)
            rule = new Rule() {
                @Override
                public String getName() {
                    return "None";
                }

                @Override
                public double getDifficulty() {
                    return 0;
                }

                @Override
                public String getClueHtml(boolean isBig) {
                    return null;
                }
            };
        else
            rule = (Rule) hint;
        return rule;
    }

    public Grid parseString(String s) {
        Grid ret = new Grid();

        String[] chars = s.split("");
        for (int j = 0; j < 9; j++)
            for (int i = 0; i < 9; i++) {
                ret.setCellValue(j, i, Integer.parseInt(chars[i * 9 + j]));
            }

        return ret;
    }

    public String solve2answer(String problem) {
        Grid grid = parseString(problem);
        Solver solver = new Solver(grid);
        solver.rebuildPotentialValues();
        solver.solve(null);
        return  grid.toSingleString();

    }

    public Grid parseGridFromLongStr(String inputString) {
        Grid g = new Grid();
        for (int i = 0; i < inputString.length(); i += 5) {
            String segment = inputString.substring(i, Math.min(i + 5, inputString.length()));
            if (segment.length() == 5) {
                char firstDigit = segment.charAt(0);
                String remainingDigits = segment.substring(1);

                GridEncoder encoder = new GridEncoder();
                BitSet parsedBits = encoder.parseCandidates((short) Integer.parseInt(remainingDigits));

                int value = Character.getNumericValue(firstDigit);
                int x = (int) Math.floor(i / 45);
                int y = (i / 5) % 9;
                Cell c = g.getCell(y,x);
                c.setValue(value);
                c.setPotentialValues(parsedBits);
            }
        }
        //System.out.println(g);
        return g;
    }

    public static void output2File(String text, String filepath){
        try (FileOutputStream problemOutputStream = new FileOutputStream(filepath)) {
            problemOutputStream.write(text.getBytes());
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
