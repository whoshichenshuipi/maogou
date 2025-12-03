package com.cathealth.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 3D身体部位实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BodyPart {
    
    private String id;
    
    /** 部位名称 */
    private String name;
    
    /** 3D坐标 */
    private Position position;
    
    /** 描述 */
    private String description;
    
    /** 常见疾病 */
    private List<String> commonDiseases;
    
    /** 护理建议 */
    private String careTips;
    
    /** 健康指标 */
    private List<String> healthIndicators;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Position {
        private Double x;
        private Double y;
        private Double z;
    }
}
