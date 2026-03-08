package com.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.entity.Student;
import com.competition.mapper.StudentMapper;
import com.competition.service.StudentService;
import org.springframework.stereotype.Service;

/**
 * 学生服务实现类
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {
    
    @Override
    public boolean register(Student student) {
        // 检查用户名是否已存在
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("username", student.getUsername());
        if (this.count(wrapper) > 0) {
            return false;
        }
        
        // 检查学号是否已存在
        wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", student.getStudentNo());
        if (this.count(wrapper) > 0) {
            return false;
        }
        
        student.setStatus(1);
        return this.save(student);
    }
    
    @Override
    public Student login(String username, String password) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username)
               .eq("password", password)
               .eq("status", 1);
        return this.getOne(wrapper);
    }
}
