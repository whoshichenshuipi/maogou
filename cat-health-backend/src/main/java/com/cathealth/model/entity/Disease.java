package com.cathealth.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 疾病实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Disease {
    
    private Long id;
    
    /** 疾病名称 */
    private String name;
    
    /** 类型：先天性/遗传性/传染性/其他 */
    private String type;
    
    /** 症状描述 */
    private String symptoms;
    
    /** 病因 */
    private String causes;
    
    /** 治疗方法 */
    private String treatment;
    
    /** 预防措施 */
    private String prevention;
    
    /** 高发品种ID列表 */
    private List<Long> highRiskBreeds;
    
    /** 严重程度 1-5 */
    private Integer severity;
    
    /** 参考资料 */
    private String reference;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime createdAt;
    
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime updatedAt;
}
