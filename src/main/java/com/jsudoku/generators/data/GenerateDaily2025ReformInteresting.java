package com.jsudoku.generators.data;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.model.PuzzleData;
import com.jsudoku.generators.model.PuzzleInteresting;



public class GenerateDaily2025ReformInteresting {

    SdkUtils utils = new SdkUtils();

    static String easyfile="/Users/williamw/Documents/Sudoku/WxDailySudoku/2022/easy.2022.json";
    static String mediumfile="/Users/williamw/Documents/Sudoku/WxDailySudoku/2022/normal.2022.json";
    static String hardfile="/Users/williamw/Documents/Sudoku/WxDailySudoku/2022/hard.2022.json";
    static String masterfile="/Users/williamw/Documents/Sudoku/WxDailySudoku/2022/master.2022.json";
    static String interestfile="/Users/williamw/Documents/Sudoku/InterestingProblems/jsonresult.slice.1.json";

    static String outputfilepath="/Users/williamw/Documents/Sudoku/WxDailySudoku/2022/";

    static int maxCnt = 365;

    static int year = 2022;
    public static void main(String[] args) {

        GenerateDaily2025ReformInteresting g = new GenerateDaily2025ReformInteresting();

        g.runGen();
    }
    public void runGen(){
        ArrayList<PuzzleData>[] puzzles = new ArrayList[4];
        puzzles[0] = readFromFile(easyfile);
        puzzles[1] = readFromFile(mediumfile);
        puzzles[2] = readFromFile(hardfile);
        puzzles[3] = readFromFile(masterfile);
        //puzzles[3] = readInterestingFile(interestfile);

        for(int i=0;i<puzzles.length; i++){
            System.out.println(puzzles[i].size());
        }

        HashMap<String,Object> result = new HashMap<>();

        int index=0;
        while(index<maxCnt) {
            String dateString = utils.getDateStringFrom(year, index);
            String[] probm = new String[8];
            for(int i=0; i<4; i++){
                probm[2*i] = puzzles[i].get(index).getGridStr();
                probm[2*i+1] = puzzles[i].get(index).getAnswer();
            }
            result.put(dateString, probm);
            index++;
        }

        utils.output2JSONFile(result, outputfilepath + "total.output.json", ""+year);

    }
    public ArrayList<PuzzleData> readFromFile(String filepath){
        ObjectMapper mapper = new ObjectMapper();
        try {
            File file = new File(filepath);
            ArrayList<PuzzleData> puzzleArray = mapper.readValue(file, new TypeReference<ArrayList<PuzzleData>>(){});
            return puzzleArray;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<PuzzleData> readInterestingFile(String filepath){
        ObjectMapper mapper = new ObjectMapper();
        ArrayList<PuzzleData> puzzleData = new ArrayList<PuzzleData>();
        try {
            File file = new File(filepath);
            ArrayList<PuzzleInteresting> puzzleArray = mapper.readValue(file, new TypeReference<ArrayList<PuzzleInteresting>>(){});
            for(PuzzleInteresting pi:puzzleArray){
                //System.out.println(pi.getGrid());
                String answer = utils.solve2answer(pi.getGrid());
                pi.setAnswer(answer);
                puzzleData.add(pi);
            }
            //System.out.println(puzzleArray.size());
            return puzzleData;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
