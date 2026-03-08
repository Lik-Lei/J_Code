package com.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.competition.common.Result;
import com.competition.entity.Admin;
import com.competition.entity.Registration;
import com.competition.entity.Student;
import com.competition.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报名控制器
 */
@RestController
@RequestMapping("/api/registration")
public class RegistrationController {
    
    @Autowired
    private RegistrationService registrationService;
    
    /**
     * 学生报名竞赛
     */
    @PostMapping("/apply")
    public Result<String> apply(@RequestBody Registration registration, HttpSession session) {
        
        // 1. 检查用户是否登录
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return Result.error(401, "请先登录");
        }
        
        // 检查是否已报名
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        wrapper.eq("competition_id", registration.getCompetitionId())
               .eq("student_id", student.getId());
        if (registrationService.count(wrapper) > 0) {
            return Result.error("您已报名该竞赛");
        }
        
        registration.setStudentId(student.getId());
        registration.setStatus(1); // 待审核
        
        
        // 调用Service层方法，将报名实体插入数据库，接收插入结果
        boolean success = registrationService.save(registration);
        if (success) {
            return Result.success("报名成功，等待审核");
        } else {
            return Result.error("报名失败");
        }
    }
    
    /**
     * 学生查询自己的报名记录
     */
    @GetMapping("/my")
    public Result<IPage<Registration>> getMyRegistrations(@RequestParam(defaultValue = "1") Integer page,
                                                           @RequestParam(defaultValue = "10") Integer size,
                                                           HttpSession session) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return Result.error(401, "请先登录");
        }
        
        Page<Registration> registrationPage = new Page<>(page, size);
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", student.getId()).orderByDesc("create_time");
        
        IPage<Registration> result = registrationService.page(registrationPage, wrapper);
        return Result.success(result);
    }
    
    /**
     * 取消报名
     */
    @PutMapping("/cancel/{id}")
    public Result<String> cancel(@PathVariable Long id, HttpSession session) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return Result.error(401, "请先登录");
        }
        
        Registration registration = registrationService.getById(id);
        if (registration == null || !registration.getStudentId().equals(student.getId())) {
            return Result.error("无权操作");
        }
        
        registration.setStatus(4); // 已取消
        boolean success = registrationService.updateById(registration);
        
        if (success) {
            return Result.success("取消成功");
        } else {
            return Result.error("取消失败");
        }
    }
    
    /**
     * 管理员查询报名列表
     */
    @GetMapping("/list")
    public Result<IPage<Registration>> list(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size,
                                             @RequestParam(required = false) Long competitionId,
                                             @RequestParam(required = false) Integer status,
                                             HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        Page<Registration> registrationPage = new Page<>(page, size);
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        
        if (competitionId != null) {
            wrapper.eq("competition_id", competitionId);
        }
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("create_time");
        
        IPage<Registration> result = registrationService.page(registrationPage, wrapper);
        return Result.success(result);
    }
    
    /**
     * 管理员审核报名
     */
    @PutMapping("/audit/{id}")
    public Result<String> audit(@PathVariable Long id,
                                @RequestParam Integer status,
                                @RequestParam(required = false) String opinion,
                                HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        Registration registration = registrationService.getById(id);
        if (registration == null) {
            return Result.error("报名记录不存在");
        }
        
        registration.setStatus(status);
        registration.setAuditOpinion(opinion);
        registration.setAuditTime(LocalDateTime.now());
        registration.setAuditAdminId(admin.getId());
        
        boolean success = registrationService.updateById(registration);
        
        if (success) {
            return Result.success("审核成功");
        } else {
            return Result.error("审核失败");
        }
    }
    
    /**
     * 管理员更新竞赛结果
     */
    @PutMapping("/result/{id}")
    public Result<String> updateResult(@PathVariable Long id,
                                       @RequestBody Map<String, String> body,
                                       HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        Registration registration = registrationService.getById(id);
        if (registration == null) {
            return Result.error("报名记录不存在");
        }
        
        String result = body.get("result");
        registration.setResult(result);
        boolean success = registrationService.updateById(registration);
        
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 管理员更新报名信息
     */
    @PutMapping("/{id}")
    public Result<String> updateRegistration(@PathVariable Long id,
                                             @RequestBody Registration registration,
                                             HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        Registration existing = registrationService.getById(id);
        if (existing == null) {
            return Result.error("报名记录不存在");
        }
        
        // 只更新允许修改的字段
        existing.setTeamName(registration.getTeamName());
        existing.setStatus(registration.getStatus());
        existing.setAuditOpinion(registration.getAuditOpinion());
        existing.setResult(registration.getResult());
        
        // 如果状态变更为已通过或已拒绝，记录审核信息
        if (registration.getStatus() == 2 || registration.getStatus() == 3) {
            existing.setAuditTime(LocalDateTime.now());
            existing.setAuditAdminId(admin.getId());
        }
        
        boolean success = registrationService.updateById(existing);
        
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 获取单个报名信息
     */
    @GetMapping("/{id}")
    public Result<Registration> getById(@PathVariable Long id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        Registration registration = registrationService.getById(id);
        if (registration == null) {
            return Result.error("报名记录不存在");
        }
        
        return Result.success(registration);
    }
    
    /**
     * 审批通过
     */
    @PutMapping("/{id}/approve")
    public Result<String> approve(@PathVariable Long id, HttpSession session) {
        return audit(id, 2, "审批通过", session);
    }
    
    /**
     * 审批拒绝
     */
    @PutMapping("/{id}/reject")
    public Result<String> reject(@PathVariable Long id, HttpSession session) {
        return audit(id, 3, "审批拒绝", session);
    }
    
    /**
     * 管理员查询报名列表（带详细信息）
     */
    @GetMapping("/list-with-details")
    public Result<List<Map<String, Object>>> listWithDetails(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        List<Map<String, Object>> result = registrationService.getRegistrationListWithDetails();
        return Result.success(result);
    }
}
