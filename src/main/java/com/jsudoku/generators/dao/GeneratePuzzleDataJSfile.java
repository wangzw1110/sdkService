package com.jsudoku.generators.dao;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.SdkUtils;
import com.jsudoku.generators.model.PuzzleData;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GeneratePuzzleDataJSfile {

    static String filepath = "/Users/williamw/Documents/Sudoku/WxDailySudoku/";
    public static void main(String[] args){
        String year="2025";
        HashMap<String, String[]> list = getPuzzles(year);
        ObjectMapper mapper = new ObjectMapper();

        String head="var puzzleData"+year+" = ";
        String tail=";\nmodule.exports = puzzleData"+year+";";
        try {
            String json = mapper.writeValueAsString(list);
            System.out.println(json);
            SdkUtils.output2File(head+json+tail, filepath+year+"/PuzzleDatas."+year+".js");
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    public static HashMap<String, String[]> getPuzzles(String year) {
        HashMap<String, String[]> result = new HashMap<String, String[]>();
        String url = "jdbc:mysql://sh-cynosdbmysql-grp-osc929hw.sql.tencentcdb.com:29283/springboot_demo";
        String username = "williamw";
        String password = "J99001289f";

        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;
        String SQL = "select * from DailyPuzzle where `year`='"+year+"'";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            connection = DriverManager.getConnection(url, username, password);

            statement = connection.createStatement();

            resultSet = statement.executeQuery(SQL);
            System.out.println("Running sql done.");
            while (resultSet.next()) {
                String today = resultSet.getString("today");

                String[] current = result.get(today);
                if(current == null)
                    current = new String[8];
                int index = resultSet.getInt("level");
                index = index*2-2;

                String grid = resultSet.getString("grid");
                String answer = resultSet.getString("answer");

                current[index] = grid;
                current[index+1] = answer;

                result.put(today, current);
            }
            System.out.println("Puzzle downloaded. total: "+result.size());
        } catch (ClassNotFoundException e) {

            e.printStackTrace();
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

        return  result;
    }


}
