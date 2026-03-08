package com.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.entity.Admin;

/**
 * 管理员服务接口
 */
public interface AdminService extends IService<Admin> {
    
    /**
     * 管理员登录
     */
    Admin login(String username, String password);
}
