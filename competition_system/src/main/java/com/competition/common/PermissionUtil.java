package com.competition.common;

import org.springframework.stereotype.Component;

/**
 * 权限管理工具类
 */
@Component
public class PermissionUtil {
    
    // 角色常量
    public static final String ROLE_SUPER_ADMIN = "super_admin";
    public static final String ROLE_COMPETITION_ADMIN = "competition_admin";
    public static final String ROLE_NOTICE_ADMIN = "notice_admin";
    
    /**
     * 检查用户是否为超级管理员
     */
    public static boolean isSuperAdmin(String role) {
        return ROLE_SUPER_ADMIN.equals(role);
    }
    
    /**
     * 检查用户是否有竞赛管理权限
     */
    public static boolean hasCompetitionPermission(String role) {
        return ROLE_SUPER_ADMIN.equals(role) || ROLE_COMPETITION_ADMIN.equals(role);
    }
    
    /**
     * 检查用户是否有通知管理权限
     */
    public static boolean hasNoticePermission(String role) {
        return ROLE_SUPER_ADMIN.equals(role) || ROLE_NOTICE_ADMIN.equals(role);
    }
}