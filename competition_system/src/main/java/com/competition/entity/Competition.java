package com.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 竞赛实体类
 */
@Data
@TableName("competitions")
public class Competition {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String description;
    
    private String level;
    
    private String type;
    
    private String organizer;
    
    private Integer maxParticipants;
    
    private Integer currentParticipants;
    
    private LocalDateTime registrationStartTime;
    
    private LocalDateTime registrationEndTime;
    
    private LocalDateTime competitionStartTime;
    
    private LocalDateTime competitionEndTime;
    
    private String location;
    
    private String requirements;
    
    private String prizes;
    
    private String contactPerson;
    
    private String contactPhone;
    
    private Integer status;
    
    private Long adminId;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
