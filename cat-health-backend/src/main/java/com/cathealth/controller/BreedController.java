package com.cathealth.controller;

import com.cathealth.model.entity.Breed;
import com.cathealth.model.entity.Disease;
import com.cathealth.service.BreedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品种管理控制器
 */
@RestController
@RequestMapping("/api/breeds")
@RequiredArgsConstructor
@Tag(name = "品种管理", description = "猫咪品种相关API")
@CrossOrigin(origins = "*")
public class BreedController {

    private final BreedService breedService;

    @GetMapping
    @Operation(summary = "获取所有品种", description = "获取品种列表，支持关键词搜索")
    public ResponseEntity<List<Breed>> getAllBreeds(
            @RequestParam(required = false) String keyword) {
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(breedService.searchBreeds(keyword));
        }
        
        return ResponseEntity.ok(breedService.getAllBreeds());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取品种详情", description = "根据ID获取品种详细信息")
    public ResponseEntity<Breed> getBreedById(@PathVariable Long id) {
        return ResponseEntity.ok(breedService.getBreedById(id));
    }

    @GetMapping("/{id}/diseases")
    @Operation(summary = "获取品种关联疾病", description = "获取指定品种的先天性疾病列表")
    public ResponseEntity<List<Disease>> getBreedDiseases(@PathVariable Long id) {
        return ResponseEntity.ok(breedService.getBreedDiseases(id));
    }

    @PostMapping
    @Operation(summary = "创建品种", description = "创建新品种（管理员）")
    public ResponseEntity<Breed> createBreed(@RequestBody Breed breed) {
        return ResponseEntity.status(HttpStatus.CREATED)
                           .body(breedService.createBreed(breed));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新品种", description = "更新品种信息（管理员）")
    public ResponseEntity<Breed> updateBreed(
            @PathVariable Long id,
            @RequestBody Breed breed) {
        return ResponseEntity.ok(breedService.updateBreed(id, breed));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除品种", description = "删除指定品种（管理员）")
    public ResponseEntity<Void> deleteBreed(@PathVariable Long id) {
        breedService.deleteBreed(id);
        return ResponseEntity.noContent().build();
    }
}
