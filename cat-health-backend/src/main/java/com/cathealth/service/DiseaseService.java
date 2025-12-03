package com.cathealth.service;

import com.cathealth.exception.ResourceNotFoundException;
import com.cathealth.model.entity.Disease;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 疾病服务
 */
@Service
@RequiredArgsConstructor
public class DiseaseService {

    private final JsonDataService jsonDataService;
    
    private static final String DISEASES_FILE = "cat-diseases.json";
    private static final String DISEASES_KEY = "diseases";

    /**
     * 获取所有疾病
     */
    public List<Disease> getAllDiseases() {
        return jsonDataService.queryData(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            null
        );
    }

    /**
     * 根据ID获取疾病
     */
    public Disease getDiseaseById(Long id) {
        Disease disease = jsonDataService.findById(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            id,
            Disease::getId
        );
        
        if (disease == null) {
            throw new ResourceNotFoundException("疾病不存在，ID: " + id);
        }
        
        return disease;
    }

    /**
     * 按类型获取疾病
     */
    public List<Disease> getDiseasesByType(String type) {
        return jsonDataService.queryData(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            disease -> type.equals(disease.getType())
        );
    }

    /**
     * 搜索疾病
     */
    public List<Disease> searchDiseases(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllDiseases();
        }
        
        return jsonDataService.queryData(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            disease -> disease.getName().contains(keyword)
        );
    }

    /**
     * 创建疾病
     */
    public Disease createDisease(Disease disease) {
        List<Disease> allDiseases = getAllDiseases();
        Long newId = allDiseases.stream()
            .mapToLong(Disease::getId)
            .max()
            .orElse(0L) + 1;
        
        disease.setId(newId);
        disease.setCreatedAt(LocalDateTime.now());
        disease.setUpdatedAt(LocalDateTime.now());
        
        return jsonDataService.addData(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            disease
        );
    }

    /**
     * 更新疾病
     */
    public Disease updateDisease(Long id, Disease disease) {
        Disease existing = getDiseaseById(id);
        
        disease.setId(id);
        disease.setCreatedAt(existing.getCreatedAt());
        disease.setUpdatedAt(LocalDateTime.now());
        
        return jsonDataService.updateData(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            id,
            disease,
            Disease::getId
        );
    }

    /**
     * 删除疾病
     */
    public void deleteDisease(Long id) {
        boolean deleted = jsonDataService.deleteData(
            DISEASES_FILE,
            new TypeReference<Map<String, List<Disease>>>() {},
            DISEASES_KEY,
            id,
            Disease::getId
        );
        
        if (!deleted) {
            throw new ResourceNotFoundException("疾病不存在，ID: " + id);
        }
    }
}
