package com.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.competition.common.Result;
import com.competition.entity.Admin;
import com.competition.entity.Student;
import com.competition.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 学生控制器
 */
@RestController
@RequestMapping("/api/student")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 学生注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody Student student) {
        if (student.getUsername() == null || student.getPassword() == null || student.getStudentNo() == null) {
            return Result.error("用户名、密码和学号不能为空");
        }
        
        boolean success = studentService.register(student);
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("注册失败，用户名或学号已存在");
        }
    }
    
    /**
     * 学生登录
     */
    @PostMapping("/login")
    public Result<Student> login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        Student student = studentService.login(username, password);
        if (student != null) {
            student.setPassword(null); // 不返回密码
            session.setAttribute("student", student);
            session.setAttribute("userType", "student");
            return Result.success("登录成功", student);
        } else {
            return Result.error("用户名或密码错误");
        }
    }
    
    /**
     * 学生登出
     */
    @PostMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.removeAttribute("student");
        session.removeAttribute("userType");
        return Result.success("登出成功");
    }
    
    /**
     * 获取当前登录学生信息
     */
    @GetMapping("/current")
    public Result<Student> getCurrentStudent(HttpSession session) {
        Student student = (Student) session.getAttribute("student");
        if (student != null) {
            return Result.success(student);
        } else {
            return Result.error(401, "未登录");
        }
    }
    
    /**
     * 更新学生信息
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Student student, HttpSession session) {
        Student currentStudent = (Student) session.getAttribute("student");
        if (currentStudent == null) {
            return Result.error(401, "未登录");
        }
        
        student.setId(currentStudent.getId());
        student.setUsername(null); // 不允许修改用户名
        student.setStudentNo(null); // 不允许修改学号
        
        boolean success = studentService.updateById(student);
        if (success) {
            // 更新session
            Student updated = studentService.getById(currentStudent.getId());
            updated.setPassword(null);
            session.setAttribute("student", updated);
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 分页查询学生列表（管理员用）
     */
    @GetMapping("/list")
    public Result<IPage<Student>> list(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String keyword) {
        Page<Student> studentPage = new Page<>(page, size);
        QueryWrapper<Student> wrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("real_name", keyword)
                             .or().like("student_no", keyword)
                             .or().like("username", keyword));
        }

        IPage<Student> result = studentService.page(studentPage, wrapper);
        // 隐藏密码
        result.getRecords().forEach(s -> s.setPassword(null));

        return Result.success(result);
    }

    /**
     * 根据ID获取学生信息（管理员用）
     */
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        if (student != null) {
            student.setPassword(null); // 不返回密码
            return Result.success(student);
        } else {
            return Result.error("学生不存在");
        }
    }

    /**
     * 管理员更新学生信息
     */
    @PutMapping("/{id}")
    public Result<String> updateById(@PathVariable Long id, @RequestBody Student student) {
        student.setId(id);
        student.setUsername(null); // 不允许修改用户名
        student.setStudentNo(null); // 不允许修改学号
        student.setPassword(null); // 不允许修改密码

        boolean success = studentService.updateById(student);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 管理员删除学生
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteById(@PathVariable Long id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        // 所有已登录的管理员都可以删除学生
        boolean success = studentService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
