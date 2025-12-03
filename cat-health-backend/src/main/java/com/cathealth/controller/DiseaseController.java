package com.cathealth.controller;

import com.cathealth.model.entity.Disease;
import com.cathealth.service.DiseaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 疾病管理控制器
 */
@RestController
@RequestMapping("/api/diseases")
@RequiredArgsConstructor
@Tag(name = "疾病管理", description = "猫咪疾病相关API")
@CrossOrigin(origins = "*")
public class DiseaseController {

    private final DiseaseService diseaseService;

    @GetMapping
    @Operation(summary = "获取所有疾病", description = "获取疾病列表，支持类型筛选和搜索")
    public ResponseEntity<List<Disease>> getAllDiseases(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        
        if (type != null && !type.trim().isEmpty()) {
            return ResponseEntity.ok(diseaseService.getDiseasesByType(type));
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(diseaseService.searchDiseases(keyword));
        }
        
        return ResponseEntity.ok(diseaseService.getAllDiseases());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取疾病详情", description = "根据ID获取疾病详细信息")
    public ResponseEntity<Disease> getDiseaseById(@PathVariable Long id) {
        return ResponseEntity.ok(diseaseService.getDiseaseById(id));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "按类型获取疾病", description = "获取指定类型的所有疾病")
    public ResponseEntity<List<Disease>> getDiseasesByType(@PathVariable String type) {
        return ResponseEntity.ok(diseaseService.getDiseasesByType(type));
    }

    @PostMapping
    @Operation(summary = "创建疾病", description = "创建新疾病（管理员）")
    public ResponseEntity<Disease> createDisease(@RequestBody Disease disease) {
        return ResponseEntity.status(HttpStatus.CREATED)
                           .body(diseaseService.createDisease(disease));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新疾病", description = "更新疾病信息（管理员）")
    public ResponseEntity<Disease> updateDisease(
            @PathVariable Long id,
            @RequestBody Disease disease) {
        return ResponseEntity.ok(diseaseService.updateDisease(id, disease));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除疾病", description = "删除指定疾病（管理员）")
    public ResponseEntity<Void> deleteDisease(@PathVariable Long id) {
        diseaseService.deleteDisease(id);
        return ResponseEntity.noContent().build();
    }
}
