package com.jsudoku.generators.data;

import com.jsudoku.generators.SdkUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class NewDataStructureChangePuzString {

    public static void main(String[] args) {
        NewDataStructureChangePuzString g = new NewDataStructureChangePuzString();

        //g.symmetries();
        g.generate();

    }

    SdkUtils utils = new SdkUtils();
    String year = "2024";


    public void generate() {

        String filepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/PuzzleDatas."+year;
        String newDatafilepath = "/Users/williamw/IdeaProjects/sudokuService/src/test/newData.202411.txt";
        ArrayList<String> newList = utils.readFromTxtFile(newDatafilepath);
        Map<String, ?> realresult = utils.readFromJsonFile(filepath + ".js");
        Map<String, Object> newresult = new HashMap<>();
        int couting = 1;
        for (Object k : realresult.keySet()) {

            String dateKey = k.toString();

            int mind = Integer.parseInt(dateKey);
            ArrayList<String> problems = (ArrayList) realresult.get(dateKey);
            if (mind > 20241100) {
                problems = reformDataStructure(problems, newList.get(couting));
                couting++;
                System.out.println("Date:"+mind+", couting:"+couting);
            }

            newresult.put(dateKey, problems);


        }

        System.out.println("reform done. "+newresult.size());

        utils.output2JSONFile(newresult, filepath + ".output.json", year);
    }

    private ArrayList<String> reformDataStructure(ArrayList problem, String newString) {


        problem.set(6, newString);
        problem.set(7,utils.solve2answer(newString));

        return problem;
    }


}
