package com.ecommerce.agent.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

/**
 * JSON工具类
 */
@UtilityClass
public class JsonUtils {

    public String toJson(Object obj) {
        return JSON.toJSONString(obj);
    }

    public <T> T parseObject(String json, Class<T> clazz) {
        return JSON.parseObject(json, clazz);
    }

    public <T> T parseObject(String json, TypeReference<T> type) {
        return JSON.parseObject(json, type);
    }

    public <T> List<T> parseArray(String json, Class<T> clazz) {
        return JSON.parseArray(json, clazz);
    }

    public Map<String, Object> parseMap(String json) {
        return JSON.parseObject(json, new TypeReference<Map<String, Object>>() {});
    }

    public JSONObject createObject() {
        return new JSONObject();
    }
}
