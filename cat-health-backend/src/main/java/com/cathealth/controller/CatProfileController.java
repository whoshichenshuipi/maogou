package com.cathealth.controller;

import com.cathealth.model.entity.CatProfile;
import com.cathealth.service.CatProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 猫咪档案管理控制器
 */
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "猫咪档案管理", description = "猫咪档案CRUD操作")
@CrossOrigin(origins = "*")
public class CatProfileController {
    
    private final CatProfileService profileService;
    
    @GetMapping
    @Operation(summary = "获取所有档案", description = "获取档案列表，支持按用户ID和关键词搜索")
    public ResponseEntity<List<CatProfile>> getAllProfiles(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword) {
        
        if (userId != null) {
            return ResponseEntity.ok(profileService.getProfilesByUserId(userId));
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(profileService.searchProfiles(keyword));
        }
        
        return ResponseEntity.ok(profileService.getAllProfiles());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取档案详情", description = "根据ID获取猫咪档案详细信息")
    public ResponseEntity<CatProfile> getProfileById(@PathVariable Long id) {
        return profileService.getProfileById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    @Operation(summary = "创建档案", description = "创建新的猫咪档案")
    public ResponseEntity<CatProfile> createProfile(@RequestBody CatProfile profile) {
        CatProfile created = profileService.createProfile(profile);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新档案", description = "更新猫咪档案信息")
    public ResponseEntity<CatProfile> updateProfile(
            @PathVariable Long id,
            @RequestBody CatProfile profile) {
        try {
            CatProfile updated = profileService.updateProfile(id, profile);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除档案", description = "删除指定的猫咪档案")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        try {
            profileService.deleteProfile(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
