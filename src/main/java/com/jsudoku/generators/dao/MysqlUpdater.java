package com.jsudoku.generators.dao;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.model.PuzzleData;
import com.jsudoku.generators.model.PuzzleInteresting;



public class MysqlUpdater {


    static String masterfile="/Users/williamw/Documents/Sudoku/WxDailySudoku/2022/master.2022.json";


    static int year = 2022;
    public static void main(String[] args) {


        ArrayList<PuzzleData> puzzles = new ArrayList();

        puzzles = readFromFile(masterfile);
        //puzzles[3] = readInterestingFile(interestfile);


        for(PuzzleData puzzle: puzzles) {
            int id = puzzle.getId();
            System.out.print(","+id);
        }
        System.out.println("\n total:"+puzzles.size());

    }
    public  static ArrayList<PuzzleData> readFromFile(String filepath){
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

        SdkUtils utils = new SdkUtils();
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
