package com.jsudoku.generators.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class JsonFileMerge {
    public static void main(String[] args) {
        // 设置要合并的文件夹路径
        String directoryPath = "/Users/williamw/Documents/Sudoku/InterestingProblems/mergeAt1125";
        String outputFilePath = directoryPath+"/merged.json";

        ObjectMapper objectMapper = new ObjectMapper();
        ArrayNode mergedArray = objectMapper.createArrayNode();

        try {
            // 遍历目录中的所有JSON文件
            Files.list(Paths.get(directoryPath))
                    .filter(path -> path.toString().endsWith(".json"))
                    .forEach(path -> {
                        try {
                            // 读取JSON文件
                            JsonNode jsonArray = objectMapper.readTree(path.toFile());
                            if (jsonArray.isArray()) {
                                // 合并数据
                                for (JsonNode jsonNode : jsonArray) {
                                    mergedArray.add(jsonNode);
                                }
                            }
                        } catch (IOException e) {
                            System.err.println("Error reading file: " + path + " - " + e.getMessage());
                        }
                    });

            // 将合并后的数据写入新的JSON文件
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputFilePath), mergedArray);

            System.out.println("Merged " + mergedArray.size() + " entries into " + outputFilePath);
        } catch (IOException e) {
            System.err.println("Error processing directory: " + e.getMessage());
        }
    }
}