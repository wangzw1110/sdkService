package com.jsudoku.generators.dao;

import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.model.PuzzleData;
import com.jsudoku.generators.model.PuzzleInteresting;
import com.jsudoku.generators.aritcle.JudgePuzzleInteresting;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class PuzzleJson2Mysql {

    static String inputfilepath = "/Users/williamw/WeChatProjects/dailySudoku/miniprogram/PuzzleDatas.2026.js";

    SdkUtils utils = new SdkUtils();

    public static void main(String[] args) {
        //mysql(  "20250101",   "2025",   "11",   "22",   "level",   "123456789123456789123456789123456789123456789123456789123456789123456789123456789",   "098765432098765432098765432098765432098765432098765432098765432098765432098765432",   4.2,   12);

        SdkUtils utils = new SdkUtils();
        Map realresult = utils.readFromJsonFile(inputfilepath);

        int couting = 1;
        for (Object k : realresult.keySet()) {
            String datek = k.toString();

            ArrayList level = (ArrayList) realresult.get(datek);

            String easygrid = level.get(0).toString();
            String easyanswer = level.get(1).toString();

            String mediumgrid = level.get(2).toString();
            String mediumanswer = level.get(3).toString();
            String hardgrid = level.get(4).toString();
            String hardanswer = level.get(5).toString();
            String mastergrid = level.get(6).toString();
            String masteranswer = level.get(7).toString();
            String dates = utils.getDateString(datek);

            savePuzzle(datek, "easy", easygrid,easyanswer);
            savePuzzle(datek, "medium", mediumgrid,mediumanswer);
            savePuzzle(datek, "hard", hardgrid,hardanswer);
            savePuzzle(datek, "master", mastergrid,masteranswer);

            System.out.println("No. "+couting);
            System.out.println("DATE:" + dates + " done: " + datek); 
            couting++;
        }


    }

    private static void savePuzzle(String today, String level, String grid, String answer) {
        String yy = today.substring(0,4);
        String mm = today.substring(4,6);
        String dd = today.substring(6,8);
        JudgePuzzleInteresting judger = new JudgePuzzleInteresting();
        PuzzleInteresting pzl =  judger.judgeInterestingAndDifficulty(grid);

        mysql(today,yy,mm,dd,level2int(level),level,grid,answer,pzl.getDiffi(),  pzl.getiLevel());

        System.out.println("DATE:" + today + " LEVEL: " + level+" iLevel: "+pzl.getiLevel());
    }

    private static int level2int(String level) {

      String[] levels = new String[]{"easy", "medium",  "hard",  "master"};

      for(int i=0;i<levels.length; i++){
          if(levels[i].equals(level))
              return i+1;
      }
      return -1;
    }


    public static void mysql(String today, String year, String mm, String dd, int level,String leveltext, String grid, String answer, double diffi, int inters) {
        String url = "jdbc:mysql://sh-cynosdbmysql-grp-osc929hw.sql.tencentcdb.com:29283/springboot_demo";
        String username = "williamw";
        String password = "J99001289f";

        List<PuzzleData> puzzleList = null;
        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;
        String SQL = "INSERT INTO `DailyPuzzle` (`today`, `year`, `month`, `day`, `level`,`leveltext`, `grid`, `answer`, `diffi`, `interesting`) VALUES " +
                "('" + today + "', '" +
                year + "', '" + mm + "', '" + dd + "', " + level + ", '" + leveltext + "', '" + grid + "', '" + answer + "', " + diffi + ", " + inters + ");";

        try {
            // 建立数据库连接
            connection = DriverManager.getConnection(url, username, password);
            // 创建 PreparedStatement 对象
            PreparedStatement preparedStatement = connection.prepareStatement(SQL);
            // 执行插入操作
            int rowsInserted = preparedStatement.executeUpdate();

            if (rowsInserted > 0) {
                //System.out.println("数据插入成功！插入了 " + rowsInserted + " 行数据。");
            } else {
                System.out.println("数据插入失败。");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {

            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

}
