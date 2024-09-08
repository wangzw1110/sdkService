package com.jsudoku.generators.output;

import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.BitSet;
import java.util.List;
import java.util.Map;

public class GridLayer2graph {


    protected String outputFilepath = "/Users/williamw/Documents/Sudoku/Painting/";
    SdkUtils utils = new SdkUtils();

    int highlightValue = 0;

    Hint currentHint;

    Grid currentGrid;
    Grid initGrid;

    Graphics2D g2d = null;
    static final char[] Rulers = "ABCDEFGHI".toCharArray();
    public static final Color ColorRed = Color.decode("#b51818");
    public static final Color ColorGreen = Color.decode("#2BA245");
    // public static final Color ColorBlue = Color.decode("#3196de");
    public static final Color ColorYellow = Color.decode("#debb31");
    public static final Color ColorHighlight = Color.decode("#2BA245");
    public static final Color ColorLightGray = Color.decode("#E0E0E0");
    public static final Color UnAvailableCell = Color.decode("#F76260");

    CellCoordinate coordinate ;

    int gridSize = 9;



//    private void paintRow(int rowNum) {
//        int x = padding;
//        int y = getCellY(rowNum);
//        g2d.setColor(ColorYellow);
//        g2d.setStroke(new BasicStroke(4));
//        g2d.drawRect(x, y, cellWidth * 9, cellHeight);
//    }
//
//    private void paintColumn(int columnNum) {
//        int x = getCellX(columnNum);
//        int y = 2 * padding - bottom;
//        g2d.setColor(ColorYellow);
//        g2d.setStroke(new BasicStroke(4));
//        g2d.drawRect(x, y, cellWidth, cellHeight * 9);
//    }
//
//    private void paintBlock(int vIndex, int hIndex) {
//        //System.out.println("===>"+vIndex+","+hIndex);
//        int x = hIndex * cellWidth * 3 + padding;
//        int y = vIndex * cellHeight * 3 + 2 * padding - bottom;
//        g2d.setColor(ColorYellow);
//        g2d.setStroke(new BasicStroke(4));
//        g2d.drawRect(x, y, cellWidth * 3, cellWidth * 3);
//    }



}
