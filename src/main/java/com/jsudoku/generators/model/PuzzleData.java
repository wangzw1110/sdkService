package com.jsudoku.generators.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PuzzleData{
    @JsonProperty("gridStr")
    private String gridStr;

    @JsonProperty("answer")
    private String answer;

    @JsonProperty(value = "diffi", required = false)
    double diffi;

    @JsonProperty("id")
    int id;

    public PuzzleData(){

    }
    public PuzzleData(String g, String a, double d){
        this.gridStr=g;
        this.answer=a;
        this.diffi =d;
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

    public double getDiffi() {
        return diffi;
    }

    public void setDiffi(double diffi) {
        this.diffi = diffi;
    }

    public String toString(){
        return "D:"+ diffi +"\nG:"+gridStr+"\nA:"+answer;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getId(){return id;}
}