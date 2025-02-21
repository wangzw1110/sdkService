package com.jsudoku.generators.output;

import com.jsudoku.generators.SdkUtils;
import diuf.sudoku.Cell;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Point;
import diuf.sudoku.generator.Symmetry;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Random;

public class Puzzle2graphSym {

    static String gridstring = "548672139192345786637891245819254367753169428264783951375416892921538674486927513";

    static String outputFilepath = "/Users/williamw/Documents/Sudoku/WxDailySudoku/sym/";

    SdkUtils utils = new SdkUtils();

    public static void main(String[] args) {
        Puzzle2graphSym j2g = new Puzzle2graphSym();

        SdkUtils utils = new SdkUtils();
        for (Symmetry sym : Symmetry.values()) {
            String filename = sym.toString();
            String grid = gridstring;
            BufferedImage images = j2g.paint2png(grid, sym);

            System.out.println("painted. "+filename);

        }
    }

    /**
     * 在Json文件数据结构变化之后需要修改
     *
     * @param level
     * @return
     */
    static String getTitle(Map level) {
        String dif = level.get("difficulty").toString();
        String date = level.get("date").toString();

        return date + " " + dif;
    }

    public BufferedImage paint2png(String gridstring, Symmetry sym) {
        Grid grid = utils.parseString(gridstring);

        Random rnd = new Random();
        int[] indexes = new int[81];
        for (int i = 0; i < indexes.length; i++)
            indexes[i] = i;
        // Shuffle
        for (int i = 0; i < 81; i++) {
            int p1 = rnd.nextInt(81);
            int p2 = rnd.nextInt(81);
            int temp = indexes[p1];
            indexes[p1] = indexes[p2];
            indexes[p2] = temp;
        }

        int index = rnd.nextInt(81);

        int countDown = 81; // Number of cells
        do {
            // Build symmetric points list
            int y = indexes[index] / 9;
            int x = indexes[index] % 9;
            diuf.sudoku.generator.Point[] points = sym.getPoints(x, y);

            // Remove cells
            for (Point p : points) {
                Cell cell = grid.getCell(p.x, p.y);
                if (cell.getValue() != 0) {
                    cell.setValue(0);
                    countDown--;
                }
            }
            index = (index + 1) % 81;
        } while (countDown > 24 );

        BufferedImage image = createNineGridImage(grid);
        try {
            ImageIO.write(image, "PNG", new File(outputFilepath + sym.toString() + ".PNG"));

        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }

    private BufferedImage createNineGridImage(Grid grid) {

        Color lightGray = new Color((int) (Long.parseLong("E0E0E0", 16) | 0xFF000000), true);

        int gridSize = 9;
        int cellWidth = 60; // 每个格子的宽度
        int cellHeight = 60; // 每个格子的高度
        int padding = 35;
        int bottom = 35;
        int imageWidth = gridSize * cellWidth + 2 * padding;
        int imageHeight = gridSize * cellHeight + 2 * padding;
        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();


//        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();

//        String[] defaultFont =  ge.getAvailableFontFamilyNames();
//
//        for(String str : defaultFont)
//          System.out.println("default Font: "+str);

        // 设置渲染质量
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, image.getWidth(), image.getHeight());

        // 绘制格子


        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int value = grid.getCellValue(j, i);
                int x = j * cellWidth + padding;
                int y = i * cellHeight + 2 * padding - bottom;
                g2d.setStroke(new BasicStroke(1));
                if (value == 0)
                    g2d.setColor(Color.WHITE);
                else
                    g2d.setColor(lightGray);
                g2d.fillRect(x, y, cellWidth, cellHeight);
                g2d.setColor(Color.DARK_GRAY);
                g2d.drawRect(x, y, cellWidth, cellHeight);
                //F0F0F0

                if (value == 0)
                    continue;
                // 绘制数字
                g2d.setColor(Color.BLACK);

                String number = String.valueOf(value);
                //Font font = new Font(defaultFont[0], Font.BOLD, 58);
                Font font = new Font(".AppleSystemUIFont", Font.TRUETYPE_FONT, 40);
                g2d.setFont(font);

                FontMetrics metrics = g2d.getFontMetrics();
                int textWidth = metrics.stringWidth(number);
                int textHeight = metrics.getHeight() - 15;
                g2d.drawString(number, x + (cellWidth - textWidth) / 2 + 1, y + (cellHeight + textHeight) / 2);
            }
        }
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (i % 3 == 0 && j % 3 == 0) {
                    int x = j * cellWidth + padding;
                    int y = i * cellHeight + 2 * padding - bottom;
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
        // int textWidth = metrics.stringWidth(datelevel);
        // g2d.drawString(datelevel, (imageWidth ) / 2, 40);

        g2d.dispose();
        return image;
    }


    public static void combineImages(BufferedImage[] images, String filename) {
        //,BufferedImage image2,BufferedImage image3,BufferedImage image4) {
        int width = images[0].getWidth();
        int height = images[0].getHeight();
        // 假设所有图片大小相同
        int combinedWidth = width * images.length;
        int combinedHeight = (int) Math.round(height * 1.35);
        int startheight = (int) Math.round(height * .35) / 2;
        // 创建一个新的BufferedImage对象，用于存储拼接后的图片
        BufferedImage combinedImage = new BufferedImage(combinedWidth, combinedHeight, BufferedImage.TYPE_INT_ARGB);


        // 将图片绘制到新创建的BufferedImage对象上
        Graphics2D g2d = combinedImage.createGraphics();

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, combinedImage.getWidth(), combinedImage.getHeight());

        for (int i = 0; i < images.length; i++) {
            g2d.drawImage(images[images.length - i - 1], i * width, startheight, null);
        }


        try {
            ImageIO.write(combinedImage, "PNG", new File(outputFilepath + filename + ".PNG"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        g2d.dispose();
    }

}
