package com.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.entity.Student;

/**
 * 学生服务接口
 */
public interface StudentService extends IService<Student> {
    
    /**
     * 学生注册
     */
    boolean register(Student student);
    
    /**
     * 学生登录
     */
    Student login(String username, String password);
}
