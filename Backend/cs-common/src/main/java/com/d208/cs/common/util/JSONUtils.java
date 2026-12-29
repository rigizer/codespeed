package com.d208.cs.common.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JSONUtils {
    public static JsonObject parse(String json) {
        try {
            return (JsonObject) JsonParser.parseString(json);
        } catch(Exception e) {
            throw new RuntimeException("JSON 파싱 오류발생", e);
        }
    }
}
