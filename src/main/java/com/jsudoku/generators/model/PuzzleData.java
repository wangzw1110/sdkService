package com.jsudoku.generators.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class PuzzleData{
    @JsonProperty("gridStr")
    private String gridStr;

    @JsonProperty("answer")
    private String answer;
    double diff;

    public PuzzleData(){

    }
    public PuzzleData(String g, String a, double d){
        this.gridStr=g;
        this.answer=a;
        this.diff=d;
    }

    public String getGridStr() {
        return gridStr;
    }

    public void setGridStr(String gridStr) {
        this.gridStr = gridStr;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public double getDiff() {
        return diff;
    }

    public void setDiff(double diff) {
        this.diff = diff;
    }

    public String toString(){
        return "D:"+diff+"\nG:"+gridStr+"\nA:"+answer;
    }
}