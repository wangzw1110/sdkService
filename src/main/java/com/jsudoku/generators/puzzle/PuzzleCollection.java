package com.jsudoku.generators.puzzle;

import com.jsudoku.generators.SdkUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PuzzleCollection {

    ArrayList collcection = new ArrayList();

    SdkUtils utils = new SdkUtils();

    String filepath;

     int flushed = 0;

    PuzzleCollection(String filepath){
        this.filepath = filepath;
        this.flushed = 0;
    }
    public synchronized void addNewPuzzle(String gridString, int interestingLevel){
        collcection.add(getPuzzle(gridString,interestingLevel));

        System.out.println("\n####################### collection added. "+collcection.size());
        if(collcection.size()>2){
            flushed++;
            utils.output2JSONFile(collcection, filepath+"."+flushed+".json");
            System.out.println("\n##### collection flushed to. "+filepath);

            collcection.clear();
        }
    }

    private Map<String, Object> getPuzzle(String gridString, int interestingLevel) {
        HashMap<String, Object> map = new HashMap<>();

        map.put("grid",gridString);
        map.put("iLevel", interestingLevel);

        return map;
    }


}
