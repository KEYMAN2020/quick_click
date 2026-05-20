package com.quickclick.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JSON 工具 —— 统一 JSON 序列化/反序列化。
 */
public class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static String toJson(Object obj) {
        try { return MAPPER.writeValueAsString(obj); }
        catch (JsonProcessingException e) { throw new RuntimeException(e); }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        try { return MAPPER.readValue(json, clazz); }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    public static <T> T fromJson(Path file, Class<T> clazz) throws IOException {
        return MAPPER.readValue(file.toFile(), clazz);
    }

    public static void toFile(Object obj, Path file) throws IOException {
        MAPPER.writeValue(file.toFile(), obj);
    }

    public static ObjectMapper getMapper() { return MAPPER; }
}
