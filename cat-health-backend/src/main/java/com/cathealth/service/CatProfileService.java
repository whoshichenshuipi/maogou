package com.cathealth.service;

import com.cathealth.model.entity.CatProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 猫咪档案服务类
 */
@Slf4j
@Service
public class CatProfileService {
    
    private final List<CatProfile> profiles;
    private final ObjectMapper objectMapper;
    private Long nextId = 1L;
    
    public CatProfileService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.profiles = loadProfiles();
        
        // 设置下一个ID
        if (!profiles.isEmpty()) {
            nextId = profiles.stream()
                .mapToLong(CatProfile::getId)
                .max()
                .orElse(0L) + 1;
        }
    }
    
    /**
     * 从JSON文件加载档案数据
     */
    private List<CatProfile> loadProfiles() {
        try {
            ClassPathResource resource = new ClassPathResource("data/cat-profiles.json");
            if (resource.exists()) {
                ProfileData data = objectMapper.readValue(
                    resource.getInputStream(),
                    ProfileData.class
                );
                log.info("成功加载 {} 个猫咪档案", data.getProfiles().size());
                return new ArrayList<>(data.getProfiles());
            }
        } catch (IOException e) {
            log.warn("加载猫咪档案数据失败: {}", e.getMessage());
        }
        log.info("使用空档案列表");
        return new ArrayList<>();
    }
    
    /**
     * 获取所有档案
     */
    public List<CatProfile> getAllProfiles() {
        return new ArrayList<>(profiles);
    }
    
    /**
     * 根据用户ID获取档案列表
     */
    public List<CatProfile> getProfilesByUserId(Long userId) {
        return profiles.stream()
            .filter(p -> p.getUserId().equals(userId))
            .collect(Collectors.toList());
    }
    
    /**
     * 根据ID获取档案
     */
    public Optional<CatProfile> getProfileById(Long id) {
        return profiles.stream()
            .filter(p -> p.getId().equals(id))
            .findFirst();
    }
    
    /**
     * 创建档案
     */
    public CatProfile createProfile(CatProfile profile) {
        profile.setId(nextId++);
        profile.setCreatedAt(LocalDateTime.now());
        profile.setUpdatedAt(LocalDateTime.now());
        profiles.add(profile);
        log.info("创建猫咪档案: {}", profile.getName());
        return profile;
    }
    
    /**
     * 更新档案
     */
    public CatProfile updateProfile(Long id, CatProfile updatedProfile) {
        Optional<CatProfile> existing = getProfileById(id);
        if (existing.isPresent()) {
            CatProfile profile = existing.get();
            profile.setName(updatedProfile.getName());
            profile.setBreedId(updatedProfile.getBreedId());
            profile.setBirthDate(updatedProfile.getBirthDate());
            profile.setGender(updatedProfile.getGender());
            profile.setNeutered(updatedProfile.getNeutered());
            profile.setWeight(updatedProfile.getWeight());
            profile.setCoatColor(updatedProfile.getCoatColor());
            profile.setSpecialMarks(updatedProfile.getSpecialMarks());
            profile.setPhotos(updatedProfile.getPhotos());
            profile.setModel3dUrl(updatedProfile.getModel3dUrl());
            profile.setUpdatedAt(LocalDateTime.now());
            log.info("更新猫咪档案: {}", profile.getName());
            return profile;
        }
        throw new RuntimeException("猫咪档案不存在: " + id);
    }
    
    /**
     * 删除档案
     */
    public void deleteProfile(Long id) {
        boolean removed = profiles.removeIf(p -> p.getId().equals(id));
        if (!removed) {
            throw new RuntimeException("猫咪档案不存在: " + id);
        }
        log.info("删除猫咪档案: {}", id);
    }
    
    /**
     * 搜索档案
     */
    public List<CatProfile> searchProfiles(String keyword) {
        return profiles.stream()
            .filter(p -> p.getName().contains(keyword) ||
                        (p.getCoatColor() != null && p.getCoatColor().contains(keyword)) ||
                        (p.getSpecialMarks() != null && p.getSpecialMarks().contains(keyword)))
            .collect(Collectors.toList());
    }
    
    /**
     * 内部类：用于JSON反序列化
     */
    private static class ProfileData {
        private List<CatProfile> profiles;
        
        public List<CatProfile> getProfiles() {
            return profiles;
        }
        
        public void setProfiles(List<CatProfile> profiles) {
            this.profiles = profiles;
        }
    }
}
