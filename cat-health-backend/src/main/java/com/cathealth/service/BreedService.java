package com.cathealth.service;

import com.cathealth.exception.ResourceNotFoundException;
import com.cathealth.model.entity.Breed;
import com.cathealth.model.entity.Disease;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 品种服务
 */
@Service
@RequiredArgsConstructor
public class BreedService {

    private final JsonDataService jsonDataService;
    private final DiseaseService diseaseService;
    
    private static final String BREEDS_FILE = "cat-breeds.json";
    private static final String BREEDS_KEY = "breeds";

    /**
     * 获取所有品种
     */
    public List<Breed> getAllBreeds() {
        return jsonDataService.queryData(
            BREEDS_FILE,
            new TypeReference<Map<String, List<Breed>>>() {},
            BREEDS_KEY,
            null
        );
    }

    /**
     * 根据ID获取品种
     */
    public Breed getBreedById(Long id) {
        Breed breed = jsonDataService.findById(
            BREEDS_FILE,
            new TypeReference<Map<String, List<Breed>>>() {},
            BREEDS_KEY,
            id,
            Breed::getId
        );
        
        if (breed == null) {
            throw new ResourceNotFoundException("品种不存在，ID: " + id);
        }
        
        return breed;
    }

    /**
     * 搜索品种
     */
    public List<Breed> searchBreeds(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBreeds();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return jsonDataService.queryData(
            BREEDS_FILE,
            new TypeReference<Map<String, List<Breed>>>() {},
            BREEDS_KEY,
            breed -> breed.getNameZh().contains(keyword) || 
                     (breed.getNameEn() != null && breed.getNameEn().toLowerCase().contains(lowerKeyword))
        );
    }

    /**
     * 获取品种关联的疾病列表
     */
    public List<Disease> getBreedDiseases(Long breedId) {
        Breed breed = getBreedById(breedId);
        
        if (breed.getRelatedDiseases() == null || breed.getRelatedDiseases().isEmpty()) {
            return new ArrayList<>();
        }
        
        return breed.getRelatedDiseases().stream()
            .map(diseaseService::getDiseaseById)
            .collect(Collectors.toList());
    }

    /**
     * 创建品种
     */
    public Breed createBreed(Breed breed) {
        // 生成新ID
        List<Breed> allBreeds = getAllBreeds();
        Long newId = allBreeds.stream()
            .mapToLong(Breed::getId)
            .max()
            .orElse(0L) + 1;
        
        breed.setId(newId);
        breed.setCreatedAt(LocalDateTime.now());
        breed.setUpdatedAt(LocalDateTime.now());
        
        return jsonDataService.addData(
            BREEDS_FILE,
            new TypeReference<Map<String, List<Breed>>>() {},
            BREEDS_KEY,
            breed
        );
    }

    /**
     * 更新品种
     */
    public Breed updateBreed(Long id, Breed breed) {
        Breed existing = getBreedById(id);
        
        breed.setId(id);
        breed.setCreatedAt(existing.getCreatedAt());
        breed.setUpdatedAt(LocalDateTime.now());
        
        return jsonDataService.updateData(
            BREEDS_FILE,
            new TypeReference<Map<String, List<Breed>>>() {},
            BREEDS_KEY,
            id,
            breed,
            Breed::getId
        );
    }

    /**
     * 删除品种
     */
    public void deleteBreed(Long id) {
        boolean deleted = jsonDataService.deleteData(
            BREEDS_FILE,
            new TypeReference<Map<String, List<Breed>>>() {},
            BREEDS_KEY,
            id,
            Breed::getId
        );
        
        if (!deleted) {
            throw new ResourceNotFoundException("品种不存在，ID: " + id);
        }
    }
}
