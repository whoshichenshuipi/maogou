package com.cathealth.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 猫咪档案实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatProfile {
    
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 猫咪姓名 */
    private String name;
    
    /** 品种ID */
    private Long breedId;
    
    /** 出生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
    
    /** 性别 */
    private String gender;
    
    /** 是否绝育 */
    private Boolean neutered;
    
    /** 体重（kg） */
    private Double weight;
    
    /** 毛色 */
    private String coatColor;
    
    /** 特殊标记 */
    private String specialMarks;
    
    /** 照片URL列表 */
    private List<String> photos;
    
    /** 3D模型文件URL */
    private String model3dUrl;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime updatedAt;
}
