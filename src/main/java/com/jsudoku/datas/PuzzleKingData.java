package com.jsudoku.datas;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class PuzzleKingData {


    public static void main(String[] args) {
        String filePath = "/Users/williamw/Downloads/hint.csv";
        Map<String, Integer> dataMap = new HashMap<>();
        int sum = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                for (String part : parts) {
                    String[] keyValue = part.split(":");
                    if (keyValue.length == 2) {
                        String key = keyValue[0];
                        int value = Integer.parseInt(keyValue[1]);

                        Integer keysum = dataMap.get(key);
                        if (keysum == null || keysum == 0)

                            dataMap.put(key, value);
                        else {
                            dataMap.put(key, keysum + value);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("读取文件时出错: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("解析整数时出错: " + e.getMessage());
        }


        for (Map.Entry<String, Integer> entry : dataMap.entrySet()) {
            System.out.println( entry.getKey() + " \t " + entry.getValue());
        }
    }
}
