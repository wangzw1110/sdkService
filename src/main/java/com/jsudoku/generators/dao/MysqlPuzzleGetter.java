package com.jsudoku.generators.dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsudoku.generators.model.PuzzleData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static com.jsudoku.generators.data.GenerateDaily2025.FILE_PATH;

public class MysqlPuzzleGetter {



    Logger logger = LoggerFactory.getLogger(getClass());

    public static String filename = "master";

    public static void main(String[] args) {
        String url = "jdbc:mysql://sh-cynosdbmysql-grp-osc929hw.sql.tencentcdb.com:29283/springboot_demo";
        String username = "williamw";
        String password = "J99001289f";

        List<PuzzleData> puzzleList = null;
        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;
        String SQL = "select * from Puzzles pls where `level`='master' ORDER BY id limit 365";

        try {
            puzzleList = new ArrayList<>();


            Class.forName("com.mysql.cj.jdbc.Driver");

            connection = DriverManager.getConnection(url, username, password);

            statement = connection.createStatement();

            resultSet = statement.executeQuery(SQL);
            System.out.println("Running sql done.");
            while (resultSet.next()) {
                String grid = resultSet.getString("grid");
                String answer = resultSet.getString("answer");
                Integer id = resultSet.getInt("id");
                Double diffi = resultSet.getDouble("diffi");

                PuzzleData pd = new PuzzleData();
                pd.setGridStr(grid);
                pd.setDiffi(diffi);
                pd.setAnswer(answer);
                pd.setId(id);

                puzzleList.add(pd);
            }
            System.out.println("Puzzle downloaded. total: "+puzzleList.size());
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

        System.out.println("Puzzle downloaded. total: "+puzzleList.size());
        output2JSONFile(puzzleList);

    }


    private static void output2JSONFile(List<PuzzleData> puzzles) {

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // 将 Map 或数组转换为 JSON 字符串
            String jsonString = objectMapper.writeValueAsString(puzzles);

            FileOutputStream outputStream = new FileOutputStream(FILE_PATH + filename + ".json");
            byte[] jsonBytes = jsonString.getBytes();
            outputStream.write(jsonBytes);

            System.out.println("问题已成功写入到" + FILE_PATH + "的" + filename + "JSON 文件。");
        } catch (FileNotFoundException e) {
            System.out.println("写入问题时出现错误：" + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}

