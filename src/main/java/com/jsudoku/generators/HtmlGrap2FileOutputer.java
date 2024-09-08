package com.jsudoku.generators;

import com.jsudoku.generators.output.Grid2graph;
import diuf.sudoku.Grid;
import diuf.sudoku.solver.Hint;

public class HtmlGrap2FileOutputer extends HtmlFileOutputer {

    Grid2graph g2g ;
    int step = -1;
    public HtmlGrap2FileOutputer(String fp, String fn) {
        super(fp,fn);

        g2g = new Grid2graph();

        g2g.setCellSize(120);
        g2g.setOutputFilepath(super.filepath+"/img/");
    }

    public void print(String o) {
        text.append("<div>");
        text.append(o);
        text.append("</div>");
    }




    @Override
    public void print(Grid grid, Grid initGrid, Hint hint) {

        String filename =  geNextFilename();
        g2g.paintNextHint(grid, initGrid, hint, filename);

        StringBuilder htmlTable = new StringBuilder();
        //htmlTable.append("<image class='img-board' src = 'img/"+filename+".png' />\n");
        //htmlTable.append("<h3 style='color:red'>插入图片"+filename+"</h3> \n");

        text.append(htmlTable);
    }

    @Override
    public void print(Grid grid, Grid initGrid) {

        String filename =  geNextFilename();

        g2g.paintGameBoard(grid,initGrid,"",filename);

        StringBuilder htmlTable = new StringBuilder();
        //htmlTable.append("<image class='img-board' src = 'img/"+filename+".png' />\n");
       // htmlTable.append("<h3 style='color:blue'>插入图片"+filename+"</h3> \n");

        text.append(htmlTable);
    }

    protected String geNextFilename(){
        step++;
        return "gstep"+step;
    }

}
