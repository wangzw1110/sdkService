package com.jsudoku.generators.data;

import com.jsudoku.generators.Const;
import com.jsudoku.generators.SdkUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class GenerateDailyAccordingly {

    public static void main(String[] args){
        GenerateDailyAccordingly g = new GenerateDailyAccordingly();

        SdkUtils utils = new SdkUtils();
        String today = utils.getDate8String(0);

        LocalDate endDate = LocalDate.of(2024, 5, 1);
        String ttday = utils.getDateString(endDate);
        int max = utils.getIndex(today,ttday);

        g.generate(max);
         /*
        Map<String, String> map = new HashMap();

        map.put("key","hahaha");
        map.put("key","haaaaaahaha");
        map.put("key","hacccchaha");
        map.put("key","hccczzcvzxcvahaha");

        for(String k: map.keySet()){
            System.out.println(k+"\n"+ map.get(k));
        }*/
    }

    public void generate(int max) {

        SdkUtils utils = new SdkUtils();

        String filepath = "/Users/williamw/Documents/Sudoku/WxDailySudoku/regen/20240827/";

        Map  realresult = utils.readFromJsonFile(filepath+"PuzzleDatas.test.js");

        String today = utils.getDate8String(0);
        StringBuilder problem = new StringBuilder();
        StringBuilder solution = new StringBuilder();

        for (Object k : realresult.keySet()) {
            String key = k.toString();
            if(key.compareTo(today)<=0) {
                // realresult.put(key, r)
            }
        }

        for(int index=1; index<max; index++) {
            String dateString = utils.getDate8String(index);
            Map puzMap = new HashMap();

            Map puzMap0 = utils.generate(index, problem, solution, Const.level.supereaasy);
            Map puzMap1 = utils.generate(index, problem, solution, Const.level.easy);
            Map puzMap2 = utils.generate(index, problem, solution, Const.level.medium);
            Map puzMap3 = utils.generate(index, problem, solution, Const.level.hard);
            puzMap.put("easy", puzMap0);
            puzMap.put("medium", puzMap1);
            puzMap.put("hard", puzMap2);
            puzMap.put("master",puzMap3);

            realresult.put(dateString, puzMap);
        }

        utils.output2JSONFile(realresult,filepath+"result.json", ""+LocalDate.now().getYear());
    }




}
