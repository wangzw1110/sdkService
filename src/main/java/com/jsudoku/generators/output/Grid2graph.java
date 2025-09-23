package com.jsudoku.generators.output;

import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.Link;
import diuf.sudoku.solver.*;
import diuf.sudoku.solver.rules.chaining.ChainingHint;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.*;

public class Grid2graph {


    protected String outputFilepath = "/Users/williamw/Documents/Sudoku/Painting/";
    SdkUtils utils = new SdkUtils();

    int highlightValue = 0;

    Hint currentHint;
    Hint lastHint;

    Grid currentGrid;
    Grid initGrid;

    Graphics2D g2d = null;
    static final char[] Rulers = "ABCDEFGHI".toCharArray();
    public static final Color ColorRed = Color.decode("#b51818");
    public static final Color ColorGreen = Color.decode("#2BA245");
    // public static final Color ColorBlue = Color.decode("#3196de");
    public static final Color ColorLightGreen = Color.decode("#99e8aa");
    public static final Color ColorYellow = Color.decode("#debb31");
    public static final Color ColorHighlight = Color.decode("#2BA245");
    public static final Color ColorLightGray = Color.decode("#E0E0E0");
    public static final Color UnAvailableCell = Color.decode("#F76260");


    public void paintAllHint(String gridstring) {

        parseString2Grid(gridstring);

        Solver solver = new Solver(currentGrid);
        solver.rebuildPotentialValues();
        int step = 1;
        while (!solver.isSolved()) {

            List<Hint> hits = solver.getAllHints(null);

            if (hits.isEmpty()) {
                System.out.println("*** no hint ***");
                break;
            }

            currentHint = hits.get(0);

            String title = getHintNameByRule(currentHint);
            double diffi = getHintDifficulty(currentHint);

            if (diffi < 1.2 && getRegionEmptyCells(currentHint) <= 3) {
                currentHint.apply();
                step++;
                continue;
            }
            String filename = "step" + step + "." + title;
            System.out.println("Step" + step + ": " + title);
            paintHintBoard(filename, title, currentHint);

            lastHint = currentHint;
            currentHint.apply();
            step++;

            if (step > 100) {
                break;
            }
        }
    }

    public int getRegionEmptyCells(Hint hint) {
        return hint.getRegions()[0].getEmptyCellCount();
    }

    public void paintAHint(String gridstring) {

        parseString2Grid(gridstring);

        Solver solver = new Solver(currentGrid);
        solver.rebuildPotentialValues();

        List<Hint> hits = solver.getAllHints(null);

        if (hits.isEmpty()) {
            System.out.println("*** no hint ***");
            return;
        }
        currentHint = hits.get(0);
        String title = getHintNameByRule(currentHint);
        paintHintBoard(title, title, currentHint);
        currentHint.apply();

    }

    public void paintNextHint(Grid grid, Grid initGrid, Hint hint, String filename) {

        this.currentGrid = grid;
        this.initGrid = initGrid;
        this.currentHint = hint;

        String title = getHintNameByRule(currentHint);

        paintHintBoard(filename, title, currentHint);

    }

    public void paintHintBoard(String filename, String title, Hint hint) {

        BufferedImage image = createImage();
        paintGameBoard(title);
        paintHint(hint);
        paintHighlightRegions(hint);
        write2File(image, filename);
    }

    private void write2File(BufferedImage image, String filename) {
        try {
            BufferedImage fileImage = new BufferedImage(450, 450, image.getType());
            Graphics2D gg2d = fileImage.createGraphics();

            gg2d.drawImage(image.getScaledInstance(450, 450, Image.SCALE_SMOOTH), 0, 0, null);
            //ImageIO.write(image, "PNG", new File(outputFilepath + filename + ".PNG"));
            ImageIO.write(fileImage, "PNG", new File(outputFilepath + filename + ".png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void parseString2Grid(String gridstring) {
        currentGrid = utils.parseString(gridstring);
        initGrid = new Grid();
        currentGrid.copyTo(initGrid);

        Solver solver = new Solver(currentGrid);
        solver.rebuildPotentialValues();
    }

    public String getHintNameByRule(Hint hint) {
        if (hint == null)
            return "";
        Rule rule = (Rule) hint;
        return rule.getName();
    }

    public double getHintDifficulty(Hint hint) {
        Rule rule = (Rule) hint;
        return rule.getDifficulty();
    }

    public BufferedImage createImage() {

        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        g2d = image.createGraphics();

        // 设置渲染质量
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, image.getWidth(), image.getHeight());

        return image;
    }


    public void paintGameBoard(String gridString, String title) {
        parseString2Grid(gridString);

        BufferedImage image = createImage();
        paintGameBoard(title);
        paintCandiOn();
        write2File(image, title);

    }

    public void paintGameBoard(Grid grid, Grid initGrid, String title, String filename) {
        this.currentGrid = grid;
        this.initGrid = initGrid;

        Solver solver = new Solver(currentGrid);
        solver.rebuildPotentialValues();

        BufferedImage image = createImage();
        paintGameBoard(title);
        paintCandiOn();
        write2File(image, filename);

    }

    public void paintGameBoard(String title) {

        if (g2d == null)
            createImage();

        paintRulerCellY();
        // 绘制格子
        for (int i = 0; i < gridSize; i++) {
            int y = getCellY(i);
            //paintRulerCellX(i);
            for (int j = 0; j < gridSize; j++) {
                int value = currentGrid.getCellValue(j, i);
                int initValue = initGrid.getCellValue(j, i);
                int x = getCellX(j);
                g2d.setStroke(new BasicStroke(1));
                if (value == 0 || initValue == 0)
                    g2d.setColor(Color.WHITE);
                else
                    g2d.setColor(ColorLightGray);

                g2d.fillRect(x, y, cellWidth, cellHeight);
                g2d.setColor(Color.DARK_GRAY);
                g2d.drawRect(x, y, cellWidth, cellHeight);

                paintValueInCell(value, x, y);
            }
        }
        //粗宫格线
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (i % 3 == 0 && j % 3 == 0) {
                    int x = getCellX(j);
                    int y = getCellY(i);
                    g2d.setStroke(new BasicStroke(3));
                    g2d.setColor(Color.BLACK);
                    g2d.drawRect(x, y, cellWidth * 3, cellHeight * 3);
                    //System.out.println("drawing red " + x + "," + y);
                }
            }
        }


        Font font = new Font(".AppleSystemUIFont", Font.PLAIN, 24);
        g2d.setFont(font);
        //String title = "2024年9月2日 简单";
        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = metrics.stringWidth(title);
        g2d.drawString(title, (imageWidth - textWidth) / 2, 40);

    }


    public void paintAllValues() {
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int value = currentGrid.getCellValue(j, i);
                int x = getCellX(j);
                int y = getCellY(i);
                paintValueInCell(value, x, y);
            }
        }
    }

    public void painHighlightalues() {
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int value = currentGrid.getCellValue(j, i);
                if (value != highlightValue)
                    continue;
                ;
                int x = getCellX(j);
                int y = getCellY(i);
                paintValueInCell(value, x, y);
            }
        }
    }

    private void paintValueInCell(int value, int x, int y) {
        if (value == 0) {
            //空格，绘制候选数字
            return;
        }
        // 绘制数字
        String number = String.valueOf(value);

        if (value != this.getHighLightValue()) {
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font(".AppleSystemUIFont", Font.TRUETYPE_FONT, numberFontsize));
        } else {
            g2d.setColor(ColorHighlight);
            //Font font = new Font(defaultFont[0], Font.BOLD, 58);
            g2d.setFont(new Font(".AppleSystemUIFont", Font.BOLD, numberFontsize));
        }

        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = metrics.stringWidth(number);
        int textHeight = metrics.getHeight() - numberFontsize / 5;
        int numberX = x + (cellWidth - textWidth) / 2 + 1;
        int numberY = y + (cellHeight + textHeight) / 2 - 5;
        g2d.drawString(number, numberX, numberY);
    }

    private int getCellX(int j) {
        return j * cellWidth + padding;
    }

    private int getCellY(int i) {
        return i * cellHeight + 2 * padding - bottom;
    }

    private int getHighLightValue() {
        if (currentHint instanceof DirectHint) {
            return currentHint.getValue();
        }

        return 0;
    }

    private void paintRulerCellY() {
        g2d.setColor(ColorGreen);
        Font font = new Font(".AppleSystemUIFont", Font.PLAIN, numberFontsize * 7 / 10);
        g2d.setFont(font);
        FontMetrics metrics = g2d.getFontMetrics();

        int yy = 2 * padding - bottom;
        for (int i = 0; i < gridSize; i++) {
            String text = String.valueOf(Rulers[i]);
            int textWidth = metrics.stringWidth(text);
            int xx = getCellX(i);
            int textHeight = metrics.getHeight();
            int numberX = xx + (cellWidth - textWidth) / 2 + 1;
            int numberY = yy - (cellHeight - textHeight) / 4;

            g2d.drawString(text, numberX, numberY);

            paintRulerCellX(i);
        }


    }

    private void paintRulerCellX(int j) {

        g2d.setColor(ColorGreen);
        Font font = new Font(".AppleSystemUIFont", Font.PLAIN, numberFontsize * 7 / 10);
        g2d.setFont(font);
        FontMetrics metrics = g2d.getFontMetrics();

        String text = String.valueOf(j + 1);
        int textWidth = getTextWidth(metrics, j + 1); //
        int textHeight = metrics.getHeight();
        int numberX = padding - textWidth - 2;
        int numberY = 2 * padding - bottom + j * cellHeight + textHeight + (cellHeight - textHeight) / 4;

        g2d.drawString(text, numberX, numberY);
    }

    /**
     * 取1-9最宽的数字宽度，然后居中对齐
     */
    private int getTextWidth(FontMetrics metrics, int num) {

        int width = 0;
        int w = 0;
        for (int j = 1; j < 10; j++) {
            w = metrics.stringWidth(String.valueOf(j));
            if (w > width)
                width = w;
        }
        w = metrics.stringWidth(String.valueOf(num));
        return width - (width - w) / 2;
    }


    private void paintCandiOn() {

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int value = currentGrid.getCellValue(j, i);
                int x = getCellX(j);
                int y = getCellY(i);

                if (value == 0) {
                    BitSet potentialValues = currentGrid.getCell(j, i).getPotentialValues();
                    for (int xx = 0; xx < 3; xx++) {
                        for (int yy = 0; yy < 3; yy++) {
                            int v = yy * 3 + xx + 1;
                            boolean pv = potentialValues.get(v);
                            //pv = true;
                            if (pv) {
                                String number = String.valueOf(v);
                                Font font = new Font("Courier New", Font.BOLD, candiFontsize);
                                g2d.setFont(font);

                                FontMetrics metrics = g2d.getFontMetrics();
                                int textWidth = metrics.stringWidth(number) + 2;
                                int textHeight = metrics.getHeight();
                                int candiX = x + cellPadding + xx * (candiWidth + candiMargin);
                                int candiY = y + cellPadding + yy * (candiHeight + candiMargin);
                                int candiNumberX = getCandiNumberX(candiX, textWidth);
                                int candiNumberY = getCandiNumberY(candiY, textHeight, textHeight / 2);

                                //g2d.setColor(Color.blue);
                                //g2d.fillRect(candiX, candiY, candiWidth, candiHeight);
                                //System.out.println("draw candi: (" + x + "," + y + ")-> " + number + " xx:" + candiX + ", yy:" + candiY);

                                g2d.setColor(Color.BLACK);
                                g2d.drawString(number, candiNumberX, candiNumberY);
                            }
                        }
                    }
                }
            }// for j
        }// for i
    }

    protected void paintHint(Hint hint) {
        if (hint instanceof IndirectHint) {

            this.highlightValue = 0;
            paintCandiOn();
            paintIndirectHint((IndirectHint) hint);
        } else {
            this.highlightValue = hint.getValue();
            //hint.getRegions();
            paintSingleHintBoard(hint);
        }
    }

    private void paintIndirectHint(IndirectHint hit) {
        //IndirectHint hit = hint;
        Map<Cell, BitSet> red = hit.getRedPotentials(0);
        Map<Cell, BitSet> green = hit.getGreenPotentials(0);

        for (Cell redc : red.keySet()) {
            //System.out.println("Red Cell:" + redc.getX() + "," + redc.getY());
            paintCandiCell(redc, red.get(redc), ColorRed);
        }

        for (Cell gc : green.keySet()) {
            //System.out.println("Green Cell:" + gc.getX() + "," + gc.getY());
            paintCandiCell(gc, green.get(gc), ColorGreen);
        }

        if (hit instanceof ChainingHint) {
            System.out.println("Painting chaning hit graph");
            ChainingHint chint = (ChainingHint) hit;
            Collection<Link> links = chint.getLinks(0);
            paintCandiLinks(links, ColorRed);
        }
    }

    private void paintCandiLinks(Collection<Link> links, Color color) {
        for (Link link : links) {

            Cell dst = link.getDstCell();
            int dstValue = link.getDstValue();

            Cell src = link.getSrcCell();
            int srcValue = link.getSrcValue();

            if(dst.getX() == src.getX() && dst.getY() == src.getY())
                continue;



            int candiX = getCandiX(src, srcValue);
            int candiY = getCandiY(src, srcValue);
            int candjX = getCandiX(dst, dstValue);
            int candjY = getCandiY(dst, dstValue);

            g2d.setColor(color);

            int[] coordinates = getStartAndEndPoints(candiX,candiY,candjX,candjY);
            this.drawArrow(coordinates[0],coordinates[1],coordinates[2],coordinates[3], color);
        }
    }

    int[] getStartAndEndPoints(int startX, int startY, int endX, int endY) {

        int width = candiWidth;
        int height = candiHeight;
        if (startX == endX) {
            startX += width / 2;
            endX += width / 2;
        } else if (startX > endX) {
            endX += width + width / 5;
        } else {
            startX += width + width / 5;
        }

        if (startY == endY) {
            startY += height / 2;
            endY += height / 2;
        } else if (startY > endY) {
            endY += height + height / 5;
        } else {
            startY += height + height / 5;
        }

        return new int[]{
                startX,
                startY,
                endX,
                endY
        };
    }

    ;
    private int getCandiX(Cell cell, int value) {

        int x = getCellX( cell.getX());
        int y = getCellY( cell.getY());

        int yy = value / 3;
        int xx = (value-1) % 3 ;

        return  x + cellPadding + xx * (candiWidth + candiMargin);
    }

    private int getCandiY(Cell cell, int value) {

        int x = getCellX( cell.getX());
        int y = getCellY( cell.getY());

        int yy = (value - 1) / 3;
        int xx = value % 3;

        return y + cellPadding + yy * (candiHeight + candiMargin);
    }


    private void paintDirectHint(DirectHint hit) {

        int value = hit.getValue();
        BitSet potentials = new BitSet();
        potentials.set(value);
        paintCandiCell(hit.getCell(), potentials, ColorGreen);

    }

    protected void paintHighlightRegions(Hint hint) {
        if (hint.getRegions() != null)
            for (Grid.Region region : hint.getRegions()) {
                paintHighlightRegion(region);
            }
    }

    protected void paintHighlightRegion(Grid.Region region) {
        //System.out.print("painting regions: ");
        int x = 0, y = 0, x2 = 0, y2 = 0;
        if (region instanceof Grid.Block) {
            Grid.Block b = (Grid.Block) region;
            //paintBlock(b.getVIndex(), b.getHIndex());
            //System.out.println("Block: " + b.getVIndex() + "," + b.getHIndex());
            x = b.getHIndex() * cellWidth * 3 + padding;
            y = b.getVIndex() * cellHeight * 3 + 2 * padding - bottom;
            x2 = cellWidth * 3;
            y2 = cellHeight * 3;
        } else if (region instanceof Grid.Column) {
            Grid.Column c = (Grid.Column) region;
            //System.out.println("Column: " + c.getColumnNum());
            //paintColumn(c.getColumnNum());
            x = getCellX(c.getColumnNum());
            y = 2 * padding - bottom;
            x2 = cellWidth;
            y2 = cellHeight * 9;
        } else if (region instanceof Grid.Row) {
            Grid.Row r = (Grid.Row) region;
            //System.out.println("Row: " + r.getRowNum());
            //paintRow(r.getRowNum());
            x = padding;
            y = getCellY(r.getRowNum());
            x2 = cellWidth * 9;
            y2 = cellHeight;
        }
        g2d.setColor(ColorYellow);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRect(x, y, x2, y2);
    }


    private void paintCandiCell(Cell cell, BitSet potentialValues, Color color) {
        int i = cell.getY();
        int j = cell.getX();
        int x = getCellX(j);
        int y = getCellY(i);

        for (int xx = 0; xx < 3; xx++) {
            for (int yy = 0; yy < 3; yy++) {
                int v = yy * 3 + xx + 1;
                boolean pv = potentialValues.get(v);
                //pv = true;
                if (pv) {
                    String number = String.valueOf(v);
                    Font font = new Font("Courier New", Font.BOLD, candiFontsize);
                    g2d.setFont(font);

                    FontMetrics metrics = g2d.getFontMetrics();
                    int textWidth = metrics.stringWidth(number) + 2;
                    int textHeight = metrics.getHeight() + 14;
                    int candiX = x + cellPadding + xx * (candiWidth + candiMargin);
                    int candiY = y + cellPadding + yy * (candiHeight + candiMargin);
                    int candiNumberX = getCandiNumberX(candiX, textWidth);
                    int candiNumberY = getCandiNumberY(candiY, textHeight, 2);

                    g2d.setColor(color);
                    g2d.fillRect(candiX, candiY, candiWidth, candiHeight);
                    //System.out.println("draw " + color.toString() + " candi: (" + x + "," + y + ")-> " + number + " xx:" + candiX + ", yy:" + candiY);

                    g2d.setColor(Color.white);
                    g2d.drawString(number, candiNumberX, candiNumberY);
                }
            }
        }
    }


    private void paintSingleCell(Cell cell, int value, Color color) {
        int i = cell.getY();
        int j = cell.getX();
        int x = getCellX(j);
        int y = getCellY(i);

        for (int xx = 0; xx < 3; xx++) {
            for (int yy = 0; yy < 3; yy++) {
                int v = yy * 3 + xx + 1;
                if (v == value) {
                    String number = String.valueOf(v);
                    Font font = new Font("Courier New", Font.BOLD, candiFontsize);
                    g2d.setFont(font);

                    FontMetrics metrics = g2d.getFontMetrics();
                    int textWidth = metrics.stringWidth(number) + 2;
                    int textHeight = metrics.getHeight() + 14;
                    int candiX = x + cellPadding + xx * (candiWidth + candiMargin);
                    int candiY = y + cellPadding + yy * (candiHeight + candiMargin);
                    int candiNumberX = getCandiNumberX(candiX, textWidth);
                    int candiNumberY = getCandiNumberY(candiY, textHeight, textHeight / 2);

                    g2d.setColor(color);
                    g2d.fillRect(candiX, candiY, candiWidth, candiHeight);
                    //System.out.println("draw " + color.toString() + " candi: (" + x + "," + y + ")-> " + number + " xx:" + candiX + ", yy:" + candiY);

                    g2d.setColor(Color.white);
                    g2d.drawString(number, candiNumberX, candiNumberY);
                }
            }
        }
    }


    private void paintSingleHintBoard(Hint hint) {

        Cell theCell = hint.getCell();
        Grid.Region r = hint.getRegions()[0];

        Map<Cell, Cell> counterMap = getConterValue(hint);
        if (counterMap == null) {
            paintCandiOn();
            //TODO

            paintDirectHint((DirectHint) hint);
        } else {
            paintCellsInRegion(theCell, r, counterMap);
            painHighlightalues();
        }
        paintHighlightRegion(r);
    }


    private Map<Cell, Cell> getConterValue(Hint hint) {

        Map<Cell, Cell> map = new HashMap<>();
        Grid.Region r = hint.getRegions()[0];
        int value = hint.getValue();

        if (r == null)
            return null;


        for (Cell c : r.getCellSet()) {
            if (c.getX() == hint.getCell().getX() && c.getY() == hint.getCell().getY())
                continue;
            if (c.getValue() == 0) {
                boolean putted = false;
                for (Class<? extends Grid.Region> regionType : currentGrid.getRegionTypes()) {
                    Grid.Region region = currentGrid.getRegionAt(regionType, c.getX(), c.getY());
                    for (int i = 0; i < 9; i++) {
                        Cell other = region.getCell(i);

                        if (other.getValue() == value) {
                            map.put(c, other);
                            putted = true;
                            break;
                        }
                    }
                    if (putted)
                        break;
                }
                if (!putted) {
                    //some cell do not have a direct counterpart
                    return null;
                }
            }
        }
        return map;

    }


    private void paintCellsInRegion(Cell theCell, Grid.Region r, Map<Cell, Cell> counterMap) {

        for (Cell c : r.getCellSet()) {
            int value = c.getValue();

            int x = getCellX(c.getX());
            int y = getCellY(c.getY());
            if (c.getY() == theCell.getY() && c.getX() == theCell.getX()) {
                // the single cell
                g2d.setColor(ColorGreen);
                //g2d.fillRect(x, y, cellWidth, cellHeight);

                g2d.setStroke(new BasicStroke(5));
                g2d.drawOval(x + cellPadding * 3 / 2, y + cellPadding * 3 / 2, (cellWidth - 3 * cellPadding), (cellWidth - 3 * cellPadding));
            } else if (currentGrid.getCell(c.getX(), c.getY()).getValue() == 0) {
                // draw X
                paintCrossInCell(g2d, x, y);
                //
                paintCounterLine(g2d, c, counterMap.get(c));
            }

            g2d.setColor(Color.darkGray);
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRect(x, y, cellWidth, cellHeight);
            paintValueInCell(value, x, y);
        }

        //painted
        //highlight region
    }

    private void paintCounterLine(Graphics2D g2d, Cell theCell, Cell counter) {
        int x = getCellX(theCell.getX()) + cellWidth / 2;
        int y = getCellY(theCell.getY()) + cellHeight / 2;
        int x2 = getCellX(counter.getX()) + cellWidth / 2;
        int y2 = getCellY(counter.getY()) + cellHeight / 2;
        g2d.drawLine(x, y, x2, y2);
    }


    private void paintCrossInCell(Graphics2D g2d, int x, int y) {
        g2d.setColor(UnAvailableCell);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawLine(x + 2 * cellPadding, y + 2 * cellPadding, x + cellWidth - 2 * cellPadding, y + cellHeight - 2 * cellPadding);
        g2d.drawLine(x + cellWidth - 2 * cellPadding, y + 2 * cellPadding, x + 2 * cellPadding, y + cellHeight - 2 * cellPadding);
    }

    private int getCandiNumberY(int candiY, int textHeight, int epsilon) {
        return candiY - candiFontsize / 4 + textHeight / 2 + epsilon;
    }

    private int getCandiNumberX(int candiX, int textWidth) {
        return candiX + candiFontsize / 10 + (candiWidth - textWidth) / 2 + 1;
    }


    int gridSize = 9;
    int cellWidth = 60; // 每个格子的宽度
    int cellHeight = 60; // 每个格子的高度

    int cellPadding = cellWidth * 3 / 20; //9
    int candiMargin = cellPadding / 3; //3;
    int candiWidth = (cellWidth - 2 * cellPadding - 2 * candiMargin) / 3;//-cellPadding;
    int candiHeight = (cellHeight - 2 * cellPadding - 2 * candiMargin) / 3; // -cellPadding;
    int padding = cellWidth * 4 / 5; // / 2; //35;
    int bottom = cellWidth / 5;// / 12; //5;
    int imageWidth = gridSize * cellWidth + 2 * padding;
    int imageHeight = gridSize * cellHeight + 2 * padding;

    int candiFontsize = cellWidth / 4;
    int numberFontsize = cellWidth * 2 / 3;


    public String getOutputFilepath() {
        return outputFilepath;
    }

    public void setOutputFilepath(String outputFilepath) {
        this.outputFilepath = outputFilepath;
    }

    private void drawArrow(int x1, int y1, int x2, int y2, Color color) {
        int arrowSize = 12;
        // 绘制主线
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x1, y1, x2, y2);
        // 计算箭头的角度
        double angle = Math.atan2(y2 - y1, x2 - x1);

        // 计算箭头的两个部分
        int x3 = x2 - (int) (arrowSize * Math.cos(angle - Math.PI / 6));
        int y3 = y2 - (int) (arrowSize * Math.sin(angle - Math.PI / 6));
        int x4 = x2 - (int) (arrowSize * Math.cos(angle + Math.PI / 6));
        int y4 = y2 - (int) (arrowSize * Math.sin(angle + Math.PI / 6));

        // 绘制箭头
        g2d.drawLine(x2, y2, x3, y3);
        g2d.drawLine(x2, y2, x4, y4);
    }

    public void setSize(int cellSize, int bottom, int padding) {

        this.cellWidth = 60; // 每个格子的宽度
        this.cellHeight = 60; // 每个格子的高度
        this.cellPadding = cellWidth * 3 / 20; //9
        this.candiMargin = cellPadding / 3; //3;
        this.candiWidth = (cellWidth - 2 * cellPadding - 2 * candiMargin) / 3;//-cellPadding;
        this.candiHeight = (cellHeight - 2 * cellPadding - 2 * candiMargin) / 3; // -cellPadding;
        this.padding = padding;
        this.bottom = bottom;
        this.imageWidth = gridSize * cellWidth + 2 * padding;
        this.imageHeight = gridSize * cellHeight + 2 * padding;

        this.candiFontsize = cellWidth / 5;
        this.numberFontsize = cellWidth * 2 / 3;
    }

    public void setCellSize(int cellSize) {

        this.cellWidth = cellSize; // 每个格子的宽度
        this.cellHeight = cellSize; // 每个格子的高度
        this.cellPadding = cellWidth * 3 / 20; //9
        this.candiMargin = cellPadding / 3; //3;
        this.candiWidth = (cellWidth - 2 * cellPadding - 2 * candiMargin) / 3;//-cellPadding;
        this.candiHeight = (cellHeight - 2 * cellPadding - 2 * candiMargin) / 3; // -cellPadding;
        this.padding = cellSize * 2 / 3;
        this.bottom = cellSize / 5;
        this.imageWidth = gridSize * cellWidth + 2 * padding;
        this.imageHeight = gridSize * cellHeight + 2 * padding;

        this.candiFontsize = cellWidth / 5;
        this.numberFontsize = cellWidth * 2 / 3;
    }


}
