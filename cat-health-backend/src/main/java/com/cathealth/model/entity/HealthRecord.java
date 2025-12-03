package com.cathealth.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康记录实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecord {
    
    private Long id;
    
    /** 档案ID */
    private Long profileId;
    
    /** 记录类型 */
    private String recordType;
    
    /** 记录日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;
    
    /** 详细内容 */
    private String content;
    
    /** 医院 */
    private String hospital;
    
    /** 医生 */
    private String doctor;
    
    /** 费用 */
    private BigDecimal cost;
    
    /** 附件URL列表 */
    private List<String> attachments;
    
    /** 下次提醒日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextReminder;
    
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "GMT+8")
    private LocalDateTime createdAt;
}
