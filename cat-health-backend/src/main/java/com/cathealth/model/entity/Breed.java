package com.cathealth.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 猫咪品种实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Breed {
    
    private Long id;
    
    /** 中文名 */
    private String nameZh;
    
    /** 英文名 */
    private String nameEn;
    
    /** 起源 */
    private String origin;
    
    /** 外貌特征 */
    private String appearance;
    
    /** 性格特点 */
    private String personality;
    
    /** 饲养难度 1-5 */
    private Integer difficulty;
    
    /** 平均寿命 */
    private String avgLifespan;
    
    /** 图片URL */
    private String imageUrl;
    
    /** 关联疾病ID列表 */
    private List<Long> relatedDiseases;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime updatedAt;
}
