package com.jsudoku.generators.output;

public class CellCoordinate {

    protected int x;
    protected int y;

    public CellCoordinate(int cellSize){
        this.setCellSize(cellSize);
    }
    public int getCellX(int j) {
        return j * cellWidth + padding;
    }

    public int getCellY(int i) {
        return i * cellHeight + 2 * padding - bottom;
    }

    private int getCellX2(int j) {
        return cellWidth;
    }

    private int getCellY2(int i) {
        return cellHeight;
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


    private int getCandiNumberY(int candiY, int textHeight, int epsilon) {
        return candiY - candiFontsize / 4 + textHeight / 2 + epsilon;
    }

    private int getCandiNumberX(int candiX, int textWidth) {
        return candiX + candiFontsize / 10 + (candiWidth - textWidth) / 2 + 1;
    }

}
