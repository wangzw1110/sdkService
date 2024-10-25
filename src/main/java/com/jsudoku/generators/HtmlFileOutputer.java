package com.jsudoku.generators;

import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.BitSet;

public class HtmlFileOutputer implements FileOutputer {

    Logger logger = LoggerFactory.getLogger(this.getClass());
    protected String filepath = "/Users/williamw/Documents/Sudoku/sudokuProblems/";

    protected String filename;

    protected String outputpath;
    private static String HEAD_FILEPATH ="/Users/williamw/Documents/Sudoku/solutions/head.html";
    protected StringBuilder text = new StringBuilder();

    public HtmlFileOutputer(String fp, String filename) {
        this.filepath = fp;
        this.filename = filename;
        this.outputpath = fp + filename;


    }

    public void print(String o) {
        text.append("<div>");
        text.append(o);
        text.append("</div>");
    }

    public void output2File() {
        try (FileOutputStream outputStream = new FileOutputStream(outputpath)) {
            byte[] textBytes = text.toString().getBytes();
            String head = readHead();
            outputStream.write(head.getBytes());
            outputStream.write(textBytes);
            logger.debug("已成功写入到" + filepath + " 文件。");
        } catch (FileNotFoundException e) {
            logger.error("写入时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    @Override
    public void print(Grid grid, Grid initGrid, Hint hint) {
        this.print(grid,initGrid);
    }

    public void print(Grid grid, Grid initGrid) {
        int lineLable = 0;
        StringBuilder htmlTable = new StringBuilder();
        htmlTable.append("<table class='border-table'>\n");
        //htmlTable.append("<tr><td class='label'></td><td class='label'>1</td><td class='label'>2</td><td class='label'>3</td><td class='label'>4</td><td class='label'>5</td><td class='label'>6</td><td class='label'>7</td><td class='label'>8</td><td class='label'>9</td></tr>");
        htmlTable.append("<tr><td class='label'></td><td class='label'>A</td><td class='label'>B</td><td class='label'>C</td><td class='label'>D</td><td class='label'>E</td><td class='label'>F</td><td class='label'>G</td><td class='label'>H</td><td class='label'>I</td></tr>");
        for (int i = 0; i < 9; i++) {
            htmlTable.append("<tr>\n");

            lineLable++;
            for (int j = 0; j < 9; j++) {

                // 生成内部嵌套表格

                if (j == 0) {
                    htmlTable.append("<td class='label'>" + lineLable + "</td>");
                }

                int value = grid.getCellValue(j, i );//.append(i*3+k).append("-").append(j*3+l);
                if (value != 0) {
                    int initValue = initGrid.getCellValue(j, i);
                    if(initValue!=0) {
                        htmlTable.append("<td class='cell-td cell-num'>");
                    }else{
                        htmlTable.append("<td class='cell-td'>");
                    }
                    htmlTable.append(value);
                    htmlTable.append("</td>\n");
                } else {
                    htmlTable.append("<td  class='cell-candi'>");

                    BitSet potentialValues = grid.getCell(j, i).getPotentialValues();
                    htmlTable =  arrangeCandidates(htmlTable,potentialValues);

                    htmlTable.append("</td>\n");
                }

            }
            htmlTable.append("</tr>\n");
        }

        htmlTable.append("</table>");

        text.append(htmlTable.toString());
    }

    private StringBuilder arrangeCandidates(StringBuilder htmlTable, BitSet potentialValues) {
        htmlTable.append("<div class='cell-table'>\n");

        for(int x=0; x<3; x++) {
            htmlTable.append("<span class='celltable-tr'>");
            for (int y = 0; y < 3; y++) {
                htmlTable.append("<span class='celltable-td'>");
                boolean pv = potentialValues.get(x * 3 + y+1);
                if(pv){
                    htmlTable.append(x*3+y+1);
                }
                htmlTable.append("</span>");
            }
            htmlTable.append("</span>");
        }
        htmlTable.append("</div>\n");
        return htmlTable;
    }

    public void printHTML(Grid grid) {
        int outerRows = 3;
        int outerColumns = 3;
        int innerRows = 3;
        int innerColumns = 3;

        int lineLable = 0;
        // 创建HTML表格字符串
        StringBuilder htmlTable = new StringBuilder();
        htmlTable.append("<table class='border-table'>\n");
        htmlTable.append("<tr><td></td><td class='label'>A</td><td class='label'>B</td><td class='label'>C</td><td class='label'>D</td><td class='label'>E</td><td class='label'>F</td><td class='label'>G</td><td class='label'>H</td><td class='label'>i</td></tr>");
        for (int i = 0; i < outerRows; i++) {
            htmlTable.append("<tr>\n");
            for (int j = 0; j < outerColumns; j++) {
                htmlTable.append("<td class='border-td'>\n");

                // 生成内部嵌套表格
                lineLable++;
                htmlTable.append("<table class='cell-table'>\n");
                for (int k = 0; k < innerRows; k++) {
                    htmlTable.append("<tr>\n");
                    if (j == 0) {
                        htmlTable.append("<td class='label'>" + (lineLable + k) + "</td>");
                    }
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

        text.append(htmlTable.toString());
    }

    public String readHead() {
        StringBuilder head = new StringBuilder();
        logger.info("start reading: " + HEAD_FILEPATH);
        try (BufferedReader reader = new BufferedReader(new FileReader(HEAD_FILEPATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                head.append(line);
            }
            logger.debug("成功读取Head.html");
        } catch (IOException e) {
            logger.error("没有读到Head文件：" + e.getMessage());
        }
        return head.toString();
    }
}
