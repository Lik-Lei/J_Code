package com.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 报名实体类
 */
@Data
@TableName("registrations")
public class Registration {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long competitionId;
    
    private Long studentId;
    
    private String teamName;
    
    private String teamMembers;
    
    private String registrationReason;
    
    private Integer status;
    
    private String auditOpinion;
    
    private LocalDateTime auditTime;
    
    private Long auditAdminId;
    
    private String result;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
