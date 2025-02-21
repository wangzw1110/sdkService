package com.jsudoku.interesting;

import java.util.HashMap;

public class GenInterestingRegister {

    HashMap<String, Object> status = new HashMap<>();

    public void regist(String str, Object value){
        status.put(str,value);
    }

    public String getAllStatus(){
        StringBuilder sb = new StringBuilder();
        for(String key:status.keySet()){
            sb.append(key);
            sb.append(":");
            sb.append(status.get(key));
            sb.append("\n");
        }

        return sb.toString();
    }
}
