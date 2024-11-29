/*
 * Project: Sudoku Explainer
 * Copyright (C) 2006-2007 Nicolas Juillerat
 * Available under the terms of the Lesser General Public License (LGPL)
 */
package diuf.sudoku.solver.rules;

import diuf.sudoku.*;
import diuf.sudoku.Grid.*;
import diuf.sudoku.solver.*;
import diuf.sudoku.tools.*;

/**
 * Hidden Single hint
 */
public class HiddenSingleHint extends DirectHint implements Rule {

    private final boolean isAlone; // Last empty cell in a region


    public HiddenSingleHint(DirectHintProducer rule, Region region, Cell cell, int value,
            boolean isAlone) {
        super(rule, region, cell, value);
        this.isAlone = isAlone;
    }

    public double getDifficulty() {
        if (isAlone)
            return 1.0;
        else if (getRegion() instanceof Grid.Block)
            return 1.2;
        else
            return 1.4;
    }

    public String getName() {
        if (isAlone)
            return "唯一解";
        else if (getRegion() instanceof Grid.Block)
            return "隐式唯一";
        else
            return "隐式唯一";
    }

    public String getClueHtml(boolean isBig) {
        if (isBig) {
            return  " 在 <b1>" + getRegion().toFullString() + "</b1>中寻找<b>"+ getName() +"</b>的方法";
        } else {
            return "试试 " + getName();
        }
    }

    @Override
    public String toString() {
        return getName() + ": " + super.toString();
    }

    @Override
    public String toHtml() {
        String result;
        if (isAlone)
            result = HtmlLoader.loadHtml(this, "Single.html");
        else
            result = HtmlLoader.loadHtml(this, "HiddenSingleHint.html");
        return HtmlLoader.format(result, super.getCell().toString(),
                Integer.toString(super.getValue()), super.getRegions()[0].toString());
    }

}
