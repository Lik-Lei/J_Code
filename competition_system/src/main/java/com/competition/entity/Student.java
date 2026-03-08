package com.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学生实体类
 */
@Data
@TableName("students")
public class Student {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String studentNo;
    
    private String username;
    
    private String password;
    
    private String realName;
    
    private String gender;
    
    private String phone;
    
    private String email;
    
    private String college;
    
    private String major;
    
    private String grade;
    
    private String className;
    
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
