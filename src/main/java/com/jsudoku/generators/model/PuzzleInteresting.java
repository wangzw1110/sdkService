package com.jsudoku.generators.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PuzzleInteresting extends PuzzleData{
    @JsonProperty("grid")
    private String grid;

    @JsonProperty("iLevel")
    int iLevel;

    @JsonProperty("answer")
    String answer;

    public PuzzleInteresting(){

    }

    public String getGrid() {
        return grid;
    }

    public void setGrid(String grid) {
        this.grid = grid;
    }

    @Override
    public String getGridStr(){
        return grid;
    }

    public int getiLevel() {
        return iLevel;
    }

    public void setiLevel(int iLevel) {
        this.iLevel = iLevel;
    }


}