package com.jsudoku.generators.aritcle;

import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.data.GenerateDailyAccordingly;
import diuf.sudoku.Grid;
import diuf.sudoku.generator.Generator;

import java.time.LocalDate;
import java.util.Map;

public class WriteToHtml {

    SdkUtils utils = new SdkUtils();

    public static void main(String[] args) {
        WriteToHtml go = new WriteToHtml();

        String today = "20240900";
        String enddate = "20240903";
        go.writeto(today, enddate);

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

    public void writeto(String today, String enddate) {

        String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/PuzzleDatas.2024.output.json";

        Map realresult = utils.readFromJsonFile(filepath);

        int todaynum = Integer.parseInt(today);
        int enddatenum = Integer.parseInt(enddate);
        int counting = 0;

        for (Object k : realresult.keySet()) {
            int number = Integer.parseInt(k.toString());

            if (number < todaynum || number > enddatenum) {
                continue;
            }

            System.out.println("========== GO. " + counting++);

            Map dateMap = (Map) realresult.get(k);

            for (Object dk : dateMap.keySet()) {
                Map puz = (Map)dateMap.get(dk);
                this.buildhtml(puz);
            }
        }
    }

    private void buildhtml(Map puz) {

        StringBuilder problem = new StringBuilder();

        problem.append("<p class='title'>第 " +1 + "题\t难度："  + "</p>");
        problem.append(utils.toHtml(puz.get("grid").toString()));
        problem.append("<div class=\"page-break\"></div>");

        StringBuilder answer = new StringBuilder();

        answer.append("<p class='title'>第 " + 1 + "题\t难度："  + "</p>");
        answer.append(utils.toHtml(puz.get("answer").toString()));
        answer.append("<div class=\"page-break\"></div>");
    }

}
