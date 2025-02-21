package com.jsudoku.datas;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.util.*;

public class ReadCloud {


    static String filePath = "/Users/williamw/Documents/Sudoku/database_export-20241211.json"; // 替换为你的文件路径

    public static void main(String[] args) {
        ReadCloud rc = new ReadCloud();
        rc.try2();
    }

    public void try1() {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode maxSolvedKey = null;
        String openId = null;
        int maxSubNodes = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                JsonNode jsonNode = objectMapper.readTree(line);
                JsonNode openid = jsonNode.get("_openid");
                JsonNode solvedNode = jsonNode.get("solved");

                if (solvedNode != null && solvedNode.isObject()) {
                    int subNodeCount = solvedNode.size();
                    if (subNodeCount > maxSubNodes) {
                        maxSubNodes = subNodeCount;
                        maxSolvedKey = solvedNode; // 或者其他你想要的处理方式
                        openId = openid.toString();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (maxSolvedKey != null) {

            System.out.println("OpenId: " + openId + "," + maxSubNodes);

            Iterator<Map.Entry<String, JsonNode>> fields = maxSolvedKey.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> f = fields.next();

                String date = f.getKey();

                JsonNode puz = f.getValue();
                Iterator<Map.Entry<String, JsonNode>> puzf = puz.fields();
                while (puzf.hasNext()) {
                    Map.Entry<String, JsonNode> solvedpuz = puzf.next();
                    System.out.println(date + "," + solvedpuz.getKey() + "," + solvedpuz.getValue().get("date") + "," + solvedpuz.getValue().get("elapsedTime"));
                }
            }
            //System.out.println("子节点最多的 solved 字段: " + maxSolvedKey);
            System.out.println("子节点最多的 solved 字段: " + openId);
        } else {
            System.out.println("没有找到有效的 solved 字段。");
        }
    }

    public void try2() {
        int[] binninglable = {0, 5, 10, 20, 50, 100, 200, 500};
        int[] binning = new int[binninglable.length];
        int[][] binningLevel = new int[binninglable.length][4];
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode maxSolvedKey = null;
        String openId = null;
        int maxSubNodes = 0;
        ArrayList<UserRecode> list = new ArrayList();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                JsonNode jsonNode = objectMapper.readTree(line);
                JsonNode openid = jsonNode.get("_openid");
                JsonNode solvedNode = jsonNode.get("solved");

                int subNodeCount = solvedNode.size();
                UserRecode ur = new UserRecode(openid.toString(), solvedNode);
                list.add(ur);

                int i = 1;
                while (i < binninglable.length) {
                    if (ur.nodeCount < binninglable[i]) {
                        break;
                    } else {
                        i++;
                    }
                }
                binning[i - 1]++;

                binningLevel[i - 1][0] += ur.easyCnt;
                binningLevel[i - 1][1] += ur.mediumCnt;
                binningLevel[i - 1][2] += ur.hardCnt;
                binningLevel[i - 1][3] += ur.masterCnt;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        list.sort(new Comparator<UserRecode>() {
            @Override
            public int compare(UserRecode a, UserRecode b) {
                return Integer.compare(a.nodeCount, b.nodeCount);
            }
        });

        for (int i = 0; i < list.size(); i++) {
            UserRecode rc = list.get(i);
            System.out.println(rc.openid + ":" + rc.nodeCount);
        }

        System.out.println("total: " + list.size());

        int i = 0;
        while (i < binninglable.length) {
            String outer = null;
            if (i + 1 == binninglable.length) {
                outer = "";
            } else {
                outer = "" + binninglable[i + 1];
            }
            System.out.print(binninglable[i] + "-" + outer + "\t: " + binning[i]);

            for (int j = 0; j < 4; j++)
                System.out.print("\t" + binningLevel[i][j]);
            System.out.println("");
            i++;
        }
        //System.out.println(binninglable[i]+"-"+outer+" :"+binning[i]);
    }

    class UserRecode {
        String openid;
        int nodeCount;

        int easyCnt = 0, mediumCnt = 0, hardCnt = 0, masterCnt = 0;


        UserRecode(String id, JsonNode solvedNode) {
            this.openid = id;
            //this.nodeCount = solvedNode.size();
            if (solvedNode != null) {

                Iterator<Map.Entry<String, JsonNode>> fields = solvedNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> f = fields.next();

                    String date = f.getKey();

                    JsonNode puz = f.getValue();
                    Iterator<Map.Entry<String, JsonNode>> puzf = puz.fields();
                    while (puzf.hasNext()) {
                        Map.Entry<String, JsonNode> solvedpuz = puzf.next();
                        String level = solvedpuz.getKey();
                        //System.out.println(date+","+level+","+solvedpuz.getValue().get("date")+","+solvedpuz.getValue().get("elapsedTime"));
                        addLevel(this, level);
                    }
                }
            }
            this.nodeCount = easyCnt + mediumCnt + hardCnt + masterCnt;


            System.out.println("new UR: " + openid + ":" + nodeCount + " ->" + easyCnt + "," + mediumCnt + "," + hardCnt + "," + masterCnt);
        }

        private void addLevel(UserRecode ur, String level) {
            if ("hard".equals(level)) {
                ur.hardCnt++;
            } else if ("medium".equals(level)) {
                ur.mediumCnt++;
            } else if ("master".equals(level)) {
                ur.masterCnt++;
            } else if ("easy".equals(level)) {
                ur.easyCnt++;
            }
        }
    }
}
