package com.cathealth.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * JSON数据服务 - 核心数据访问层
 * 负责JSON文件的读写操作
 */
@Service
public class JsonDataService {

    private final ObjectMapper objectMapper;
    
    @Value("${data.path:src/main/resources/data/}")
    private String dataPath;
    
    // 内存缓存，提高读取性能
    private final Map<String, Object> dataCache = new ConcurrentHashMap<>();

    public JsonDataService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        System.out.println("JsonDataService initialized. Data path: " + dataPath);
    }

    /**
     * 读取JSON文件并转换为指定类型
     */
    public <T> T readJsonFile(String filename, TypeReference<T> typeRef) {
        try {
            String filePath = dataPath + filename;
            File file = new File(filePath);
            
            if (!file.exists()) {
                throw new RuntimeException("数据文件不存在: " + filePath);
            }
            
            // 从缓存读取
            if (dataCache.containsKey(filename)) {
                return (T) dataCache.get(filename);
            }
            
            T data = objectMapper.readValue(file, typeRef);
            dataCache.put(filename, data);
            return data;
        } catch (IOException e) {
            throw new RuntimeException("读取JSON文件失败: " + filename, e);
        }
    }

    /**
     * 写入JSON文件
     */
    public void writeJsonFile(String filename, Object data) {
        try {
            String filePath = dataPath + filename;
            objectMapper.writerWithDefaultPrettyPrinter()
                       .writeValue(new File(filePath), data);
            
            // 更新缓存
            dataCache.put(filename, data);
        } catch (IOException e) {
            throw new RuntimeException("写入JSON文件失败: " + filename, e);
        }
    }

    /**
     * 查询数据 - 支持过滤条件
     */
    public <T> List<T> queryData(String filename, TypeReference<Map<String, List<T>>> typeRef, 
                                  String key, Predicate<T> filter) {
        Map<String, List<T>> dataMap = readJsonFile(filename, typeRef);
        List<T> dataList = dataMap.get(key);
        
        if (dataList == null) {
            return new ArrayList<>();
        }
        
        if (filter == null) {
            return dataList;
        }
        
        return dataList.stream()
                      .filter(filter)
                      .collect(Collectors.toList());
    }

    /**
     * 根据ID查询单条数据
     */
    public <T> T findById(String filename, TypeReference<Map<String, List<T>>> typeRef, 
                          String key, Long id, Function<T, Long> idGetter) {
        List<T> dataList = queryData(filename, typeRef, key, null);
        return dataList.stream()
                      .filter(item -> idGetter.apply(item).equals(id))
                      .findFirst()
                      .orElse(null);
    }

    /**
     * 添加数据
     */
    public <T> T addData(String filename, TypeReference<Map<String, List<T>>> typeRef, 
                         String key, T newData) {
        Map<String, List<T>> dataMap = readJsonFile(filename, typeRef);
        List<T> dataList = dataMap.get(key);
        
        if (dataList == null) {
            dataList = new ArrayList<>();
            dataMap.put(key, dataList);
        }
        
        dataList.add(newData);
        writeJsonFile(filename, dataMap);
        return newData;
    }

    /**
     * 更新数据
     */
    public <T> T updateData(String filename, TypeReference<Map<String, List<T>>> typeRef, 
                           String key, Long id, T updatedData, 
                           Function<T, Long> idGetter) {
        Map<String, List<T>> dataMap = readJsonFile(filename, typeRef);
        List<T> dataList = dataMap.get(key);
        
        if (dataList == null) {
            return null;
        }
        
        for (int i = 0; i < dataList.size(); i++) {
            if (idGetter.apply(dataList.get(i)).equals(id)) {
                dataList.set(i, updatedData);
                writeJsonFile(filename, dataMap);
                return updatedData;
            }
        }
        
        return null;
    }

    /**
     * 删除数据
     */
    public <T> boolean deleteData(String filename, TypeReference<Map<String, List<T>>> typeRef, 
                                  String key, Long id, Function<T, Long> idGetter) {
        Map<String, List<T>> dataMap = readJsonFile(filename, typeRef);
        List<T> dataList = dataMap.get(key);
        
        if (dataList == null) {
            return false;
        }
        
        boolean removed = dataList.removeIf(item -> idGetter.apply(item).equals(id));
        
        if (removed) {
            writeJsonFile(filename, dataMap);
        }
        
        return removed;
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        dataCache.clear();
    }

    /**
     * 清除指定文件缓存
     */
    public void clearCache(String filename) {
        dataCache.remove(filename);
    }
}
