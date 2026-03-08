package com.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.competition.common.Result;
import com.competition.common.PermissionUtil;
import com.competition.entity.Admin;
import com.competition.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    /**
     * 管理员注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody Admin admin) {
        if (admin.getUsername() == null || admin.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        
        // 检查用户名是否已存在
        QueryWrapper<Admin> wrapper = new QueryWrapper<>();
        wrapper.eq("username", admin.getUsername());
        if (adminService.count(wrapper) > 0) {
            return Result.error("用户名已存在");
        }
        
        // 设置默认状态为正常
        admin.setStatus(1);
        // 如果没有设置角色，默认给予超级管理员权限（或者设为 null 以兼容）
        if (admin.getRole() == null || admin.getRole().isEmpty()) {
            admin.setRole(PermissionUtil.ROLE_SUPER_ADMIN);
        }
        
        boolean success = adminService.save(admin);
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("注册失败");
        }
    }
    
    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<Admin> login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        Admin admin = adminService.login(username, password);
        if (admin != null) {
            admin.setPassword(null); // 不返回密码
            session.setAttribute("admin", admin);
            session.setAttribute("userType", "admin");
            return Result.success("登录成功", admin);
        } else {
            return Result.error("用户名或密码错误");
        }
    }
    
    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.removeAttribute("admin");
        session.removeAttribute("userType");
        return Result.success("登出成功");
    }
    
    /**
     * 获取当前登录管理员信息
     */
    @GetMapping("/current")
    public Result<Admin> getCurrentAdmin(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error(401, "未登录");
        }
    }
    
    /**
     * 分页查询管理员列表
     */
    @GetMapping("/list")
    public Result<IPage<Admin>> list(@RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      @RequestParam(required = false) String keyword,
                                      HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        Page<Admin> adminPage = new Page<>(page, size);
        QueryWrapper<Admin> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("real_name", keyword)
                             .or().like("username", keyword)
                             .or().like("email", keyword));
        }
        
        IPage<Admin> result = adminService.page(adminPage, wrapper);
        // 隐藏密码
        result.getRecords().forEach(a -> a.setPassword(null));
        
        return Result.success(result);
    }
    
    /**
     * 更新管理员信息
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Admin admin, HttpSession session) {
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null) {
            return Result.error(401, "未登录");
        }
        
        // 只能修改自己的信息
        admin.setId(currentAdmin.getId());
        admin.setUsername(null); // 不允许修改用户名
        
        boolean success = adminService.updateById(admin);
        if (success) {
            // 更新session
            Admin updated = adminService.getById(currentAdmin.getId());
            updated.setPassword(null);
            session.setAttribute("admin", updated);
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 删除管理员（超级管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        // 检查是否为超级管理员，如果角色为空或不是 super_admin，则允许删除（兼容模式）
        String role = admin.getRole();
        // 如果设置了角色且不是 super_admin，则拒绝
        if (role != null && !role.isEmpty() && !PermissionUtil.isSuperAdmin(role)) {
            return Result.error(403, "只有超级管理员才能删除管理员");
        }
        
        // 不能删除自己
        if (admin.getId().equals(id)) {
            return Result.error("不能删除自己");
        }
        
        boolean success = adminService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
