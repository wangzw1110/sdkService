package com.jsudoku.datas;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class MergeResult {

    public static void main(String[] args) {
        // 设置目录路径
        Path directoryPath = Paths.get("/Users/williamw/Documents/Sudoku/puzJSon/");

        // 初始化ObjectMapper
        ObjectMapper mapper = new ObjectMapper();

        // 初始化一个空的ArrayList来存储所有JSON数据
        List allData = new ArrayList<>();

        // 使用try-with-resources确保流正确关闭
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directoryPath, "*.json")) {
            for (Path file : stream) {
                try {
                    //JsonNode jsonNode = mapper.readTree(Files.newInputStream(file));
                    ArrayList jsonNode = mapper.readValue(Files.newInputStream(file), ArrayList.class);

                        // 将数组添加到列表中
                    allData.addAll(jsonNode);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (IOException | DirectoryIteratorException e) {
            e.printStackTrace();
        }

        // 将所有数据写入新的JSON文件
        try {
            // 将ArrayList转换为JsonNode数组
            JsonNode finalData = mapper.valueToTree(allData);
            // 写入文件
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File("jsonresult.json"), finalData);
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("所有JSON文件已合并到result.json");
    }
}