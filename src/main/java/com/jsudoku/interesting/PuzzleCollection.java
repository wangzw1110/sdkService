package com.jsudoku.interesting;

import com.jsudoku.generators.SdkUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PuzzleCollection {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    ArrayList collcection = new ArrayList();

    SdkUtils utils = new SdkUtils();

    public String getFilepath() {
        return filepath;
    }

    public void setFilepath(String filepath) {
        this.filepath = filepath;
    }

    String filepath;

     int flushed = 0;


    public void setFlushCnt(int flushCnt) {
        this.flushCnt = flushCnt;
    }

    int flushCnt = 3;

    PuzzleCollection(){
        this.flushed = 0;
    }
    public synchronized void addNewPuzzle(String gridString, int interestingLevel){
        collcection.add(getPuzzle(gridString,interestingLevel));

        logger.info("##### collection added. "+collcection.size());
        if(collcection.size()>= flushCnt){
            flushed++;
            utils.output2JSONFile(collcection, filepath+"."+flushed+".json");

            Path fpath = Paths.get(filepath);
            logger.info("##### collection flushed to. "+fpath.toAbsolutePath());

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
